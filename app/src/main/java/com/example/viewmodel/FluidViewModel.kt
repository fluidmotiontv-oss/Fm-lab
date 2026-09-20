package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.util.AudioSynthEngine
import com.example.util.EnigmaEngine
import com.example.util.FluidTimeState
import com.example.util.FluidTimeUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class BeatGridState(
    val bpm: Int = 92,
    val genreStyle: String = "Trip-Hop / Chill", // "Dub / Reggae", "Trip-Hop / Chill", "Funky House"
    val tracks: List<BooleanArray> = List(4) { BooleanArray(16) },
    val isPlaying: Boolean = false,
    val currentStep: Int = 0,
    val titleInput: String = "Sunset Beach Beat"
)

class FluidViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FluidRepository

    val allCiphers: StateFlow<List<CipherEntity>>
    val allBeats: StateFlow<List<BeatEntity>>
    val allJewelSlots: StateFlow<List<JewelSlotEntity>>
    val allVotes: StateFlow<List<BroadcastVoteEntity>>

    // Clock State
    private val _selectedTimeZone = MutableStateFlow("DEFAULT") // "DEFAULT", "Pacific/Auckland", "America/Los_Angeles", "UTC"
    val selectedTimeZone: StateFlow<String> = _selectedTimeZone.asStateFlow()

    private val _clockState = MutableStateFlow(FluidTimeUtils.calculateFluidTime())
    val clockState: StateFlow<FluidTimeState> = _clockState.asStateFlow()

    private val _apexAlarmEnabled = MutableStateFlow(true)
    val apexAlarmEnabled: StateFlow<Boolean> = _apexAlarmEnabled.asStateFlow()

    // Harmony Notes & Shavings Ledger
    private val _harmonyBalance = MutableStateFlow(1250)
    val harmonyBalance: StateFlow<Int> = _harmonyBalance.asStateFlow()

    private val _shavingsBalance = MutableStateFlow(48)
    val shavingsBalance: StateFlow<Int> = _shavingsBalance.asStateFlow()

    // Enigma Cipher Workbench State
    private val _enigmaInput = MutableStateFlow("")
    val enigmaInput: StateFlow<String> = _enigmaInput.asStateFlow()

    private val _enigmaSettings = MutableStateFlow(EnigmaEngine.EnigmaSettings())
    val enigmaSettings: StateFlow<EnigmaEngine.EnigmaSettings> = _enigmaSettings.asStateFlow()

    private val _enigmaOutput = MutableStateFlow("")
    val enigmaOutput: StateFlow<String> = _enigmaOutput.asStateFlow()

    private val _questCodeInput = MutableStateFlow("")
    val questCodeInput: StateFlow<String> = _questCodeInput.asStateFlow()

    private val _questResult = MutableStateFlow<String?>(null)
    val questResult: StateFlow<String?> = _questResult.asStateFlow()

    // Sovereign Beat Studio (Dawn 2.0 Integration)
    private val _beatState = MutableStateFlow(BeatGridState())
    val beatState: StateFlow<BeatGridState> = _beatState.asStateFlow()

    private var sequencerJob: Job? = null

    init {
        val dao = FluidDatabase.getDatabase(application).fluidDao()
        repository = FluidRepository(dao)

        allCiphers = repository.allCiphers
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allBeats = repository.allBeats
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allJewelSlots = repository.allJewelSlots
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allVotes = repository.allVotes
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Preset an initial catchy beat in sequencer
        val defaultKick = BooleanArray(16) { i -> i == 0 || i == 4 || i == 8 || i == 12 }
        val defaultSnare = BooleanArray(16) { i -> i == 4 || i == 12 }
        val defaultHiHat = BooleanArray(16) { i -> i % 2 == 0 }
        val defaultPad = BooleanArray(16) { i -> i == 0 || i == 8 }

        _beatState.value = _beatState.value.copy(
            tracks = listOf(defaultKick, defaultSnare, defaultHiHat, defaultPad)
        )

        // Seed initial sample broadcast votes if empty
        viewModelScope.launch {
            repository.allVotes.firstOrNull()?.let { list ->
                if (list.isEmpty()) {
                    seedDefaultVotes()
                }
            }
        }

        // Start live clock ticker
        startClockTicker()
    }

    fun toggleApexAlarm() {
        _apexAlarmEnabled.value = !_apexAlarmEnabled.value
    }

    fun setTimeZone(tzId: String) {
        _selectedTimeZone.value = tzId
        _clockState.value = FluidTimeUtils.calculateFluidTime(timeZoneId = tzId)
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (true) {
                _clockState.value = FluidTimeUtils.calculateFluidTime(timeZoneId = _selectedTimeZone.value)
                delay(1000)
            }
        }
    }

    fun addHarmonyNotes(amount: Int) {
        _harmonyBalance.value += amount
        _shavingsBalance.value += (amount / 10)
    }

    fun updateEnigmaInput(text: String) {
        _enigmaInput.value = text
        recalculateCipher()
    }

    fun updateRotor(r1: Int, r2: Int, r3: Int) {
        _enigmaSettings.value = _enigmaSettings.value.copy(
            rotor1Pos = r1, rotor2Pos = r2, rotor3Pos = r3
        )
        recalculateCipher()
    }

    fun setCipherMode(mode: String) {
        _enigmaSettings.value = _enigmaSettings.value.copy(cipherMode = mode)
        recalculateCipher()
    }

    private fun recalculateCipher() {
        val input = _enigmaInput.value
        val settings = _enigmaSettings.value
        _enigmaOutput.value = EnigmaEngine.encryptText(input, settings)
    }

    fun saveCurrentCipher(title: String) {
        val input = _enigmaInput.value
        val output = _enigmaOutput.value
        if (input.isNotBlank() && output.isNotBlank()) {
            viewModelScope.launch {
                repository.addCipher(
                    CipherEntity(
                        title = if (title.isBlank()) "Ocean Cipher #${(10..99).random()}" else title,
                        originalText = input,
                        cipherText = output,
                        cipherType = _enigmaSettings.value.cipherMode
                    )
                )
                addHarmonyNotes(30)
            }
        }
    }

    fun deleteCipher(cipher: CipherEntity) {
        viewModelScope.launch {
            repository.removeCipher(cipher)
        }
    }

    fun solveBeachQuest(code: String) {
        _questCodeInput.value = code
        val found = EnigmaEngine.PRESET_QUESTS.find { it.code.equals(code.trim(), ignoreCase = true) }
        if (found != null) {
            _questResult.value = "Unlocked Quest: ${found.clueTitle} @ ${found.location}! Clue Deciphered: '${found.encryptedText}' (+${found.rewardHarmony} Harmony Notes)"
            addHarmonyNotes(found.rewardHarmony)
        } else {
            _questResult.value = "Code not found! Try CAMP_01, SURF_02, or VOID_03."
        }
    }

    fun setGenreStyle(style: String) {
        val bpm = when (style) {
            "Dub / Reggae" -> 80
            "Trip-Hop / Chill" -> 92
            "Funky House" -> 124
            else -> 92
        }
        _beatState.value = _beatState.value.copy(bpm = bpm, genreStyle = style)
        if (_beatState.value.isPlaying) {
            restartSequencer()
        }
    }

    fun setBpm(bpm: Int) {
        _beatState.value = _beatState.value.copy(bpm = bpm)
        if (_beatState.value.isPlaying) {
            restartSequencer()
        }
    }

    fun toggleBeatStep(trackIndex: Int, stepIndex: Int) {
        val currentTracks = _beatState.value.tracks.map { it.clone() }
        currentTracks[trackIndex][stepIndex] = !currentTracks[trackIndex][stepIndex]

        // Trigger live audio preview of step
        if (currentTracks[trackIndex][stepIndex]) {
            triggerTrackSound(trackIndex)
        }

        _beatState.value = _beatState.value.copy(tracks = currentTracks)
    }

    fun toggleSequencerPlay() {
        val nextPlay = !_beatState.value.isPlaying
        _beatState.value = _beatState.value.copy(isPlaying = nextPlay)
        if (nextPlay) {
            startSequencer()
        } else {
            sequencerJob?.cancel()
        }
    }

    private fun startSequencer() {
        sequencerJob?.cancel()
        sequencerJob = viewModelScope.launch {
            while (_beatState.value.isPlaying) {
                val currentStep = _beatState.value.currentStep
                val tracks = _beatState.value.tracks

                // Play active sounds at current step
                if (tracks[0][currentStep]) AudioSynthEngine.playKick()
                if (tracks[1][currentStep]) AudioSynthEngine.playSnare()
                if (tracks[2][currentStep]) AudioSynthEngine.playHiHat()
                if (tracks[3][currentStep]) {
                    val freqs = arrayOf(220.0, 277.18, 329.63, 440.0)
                    AudioSynthEngine.playSynthPad(freqs[currentStep % 4])
                }

                // Advance step
                val nextStep = (currentStep + 1) % 16
                _beatState.value = _beatState.value.copy(currentStep = nextStep)

                // Step delay based on BPM (16th notes: 60,000ms / BPM / 4)
                val delayMs = (60000L / _beatState.value.bpm) / 4
                delay(maxOf(40L, delayMs))
            }
        }
    }

    private fun restartSequencer() {
        if (_beatState.value.isPlaying) {
            startSequencer()
        }
    }

    fun triggerTrackSound(trackIndex: Int) {
        when (trackIndex) {
            0 -> AudioSynthEngine.playKick()
            1 -> AudioSynthEngine.playSnare()
            2 -> AudioSynthEngine.playHiHat()
            3 -> AudioSynthEngine.playSynthPad(329.63)
        }
    }

    fun saveCurrentBeat(title: String) {
        val grid = _beatState.value
        val titleText = if (title.isBlank()) grid.titleInput else title
        val patternJson = grid.tracks.joinToString("|") { track ->
            track.joinToString("") { if (it) "1" else "0" }
        }

        viewModelScope.launch {
            repository.addBeat(
                BeatEntity(
                    title = titleText,
                    bpm = grid.bpm,
                    genreStyle = grid.genreStyle,
                    patternJson = patternJson,
                    harmonyEarned = 75
                )
            )
            addHarmonyNotes(75)
        }
    }

    // Jewel Slot Storage
    fun dropItemToJewelSlot(slotIndex: Int, title: String, itemType: String, content: String) {
        viewModelScope.launch {
            repository.saveJewelSlot(
                JewelSlotEntity(
                    slotIndex = slotIndex,
                    title = title,
                    itemType = itemType,
                    content = content
                )
            )
            addHarmonyNotes(50)
        }
    }

    fun clearJewelSlot(slotIndex: Int) {
        viewModelScope.launch {
            repository.clearJewelSlot(slotIndex)
        }
    }

    // Void Voting
    fun toggleVote(vote: BroadcastVoteEntity) {
        viewModelScope.launch {
            repository.toggleUserVote(vote)
        }
    }

    private suspend fun seedDefaultVotes() {
        val defaultVotes = listOf(
            BroadcastVoteEntity(
                title = "Sunset Pier Live Synth Session",
                description = "90/9/1 Sovereign split broadcast with ocean wave audio visuals",
                category = "Campground Stream",
                voteCount = 42
            ),
            BroadcastVoteEntity(
                title = "Dragon 9 Vector Wave Overlay AR",
                description = "Void voted 20% opacity AR surf wave lines for beach display",
                category = "AR Overlay",
                voteCount = 89
            ),
            BroadcastVoteEntity(
                title = "Apex Midday Beat Showcase",
                description = "18-minute Apex broadcast highlighting local campground beat makers",
                category = "Big Screen Broadcast",
                voteCount = 115
            )
        )
        for (v in defaultVotes) {
            repository.addOrUpdateVote(v)
        }
    }

    override fun onCleared() {
        super.onCleared()
        AudioSynthEngine.release()
    }
}
