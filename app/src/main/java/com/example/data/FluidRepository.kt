package com.example.data

import kotlinx.coroutines.flow.Flow

class FluidRepository(private val dao: FluidDao) {
    val allCiphers: Flow<List<CipherEntity>> = dao.getAllCiphers()
    val allBeats: Flow<List<BeatEntity>> = dao.getAllBeats()
    val allJewelSlots: Flow<List<JewelSlotEntity>> = dao.getAllJewelSlots()
    val allVotes: Flow<List<BroadcastVoteEntity>> = dao.getAllVotes()

    suspend fun addCipher(cipher: CipherEntity) = dao.insertCipher(cipher)
    suspend fun removeCipher(cipher: CipherEntity) = dao.deleteCipher(cipher)

    suspend fun addBeat(beat: BeatEntity) = dao.insertBeat(beat)
    suspend fun removeBeat(beat: BeatEntity) = dao.deleteBeat(beat)

    suspend fun saveJewelSlot(slot: JewelSlotEntity) = dao.insertJewelSlot(slot)
    suspend fun clearJewelSlot(index: Int) = dao.deleteJewelSlotByIndex(index)

    suspend fun addOrUpdateVote(vote: BroadcastVoteEntity) = dao.insertVote(vote)
    suspend fun toggleUserVote(vote: BroadcastVoteEntity) {
        val updated = if (vote.userVoted) {
            vote.copy(voteCount = maxOf(0, vote.voteCount - 1), userVoted = false)
        } else {
            vote.copy(voteCount = vote.voteCount + 1, userVoted = true)
        }
        dao.updateVote(updated)
    }
}
