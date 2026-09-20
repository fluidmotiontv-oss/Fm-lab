package com.example.util

import java.util.Locale

object EnigmaEngine {

    // Rotor Configurations
    private const val ROTOR_OCEAN = "EKMFLGDQVZNTOWYHXUSPAIBRCJ"
    private const val ROTOR_SUN   = "AJDKSIRUXBLHWTMCQGZNPYFVOE"
    private const val ROTOR_DRIFT = "BDFHJLCPRTXVZNYEIWGAKMUSQO"
    private const val ALPHABET    = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"

    data class EnigmaSettings(
        val rotor1Pos: Int = 1,
        val rotor2Pos: Int = 4,
        val rotor3Pos: Int = 9,
        val cipherMode: String = "Rotor Cipher" // "Rotor Cipher", "Ocean Wave", "Stego Vector"
    )

    fun encryptText(input: String, settings: EnigmaSettings): String {
        if (input.isBlank()) return ""

        return when (settings.cipherMode) {
            "Rotor Cipher" -> processRotorCipher(input, settings, isEncrypt = true)
            "Ocean Wave" -> processOceanWaveCipher(input, settings, isEncrypt = true)
            "Stego Vector" -> processStegoVectorEncode(input)
            else -> processRotorCipher(input, settings, isEncrypt = true)
        }
    }

    fun decryptText(input: String, settings: EnigmaSettings): String {
        if (input.isBlank()) return ""

        return when (settings.cipherMode) {
            "Rotor Cipher" -> processRotorCipher(input, settings, isEncrypt = false)
            "Ocean Wave" -> processOceanWaveCipher(input, settings, isEncrypt = false)
            "Stego Vector" -> processStegoVectorDecode(input)
            else -> processRotorCipher(input, settings, isEncrypt = false)
        }
    }

    private fun processRotorCipher(input: String, settings: EnigmaSettings, isEncrypt: Boolean): String {
        val uppercase = input.uppercase(Locale.ROOT)
        val sb = java.lang.StringBuilder()

        var r1 = settings.rotor1Pos % 26
        var r2 = settings.rotor2Pos % 26
        var r3 = settings.rotor3Pos % 26

        for (ch in uppercase) {
            if (ch in ALPHABET) {
                val idx = ch - 'A'

                val shiftedIndex = if (isEncrypt) {
                    val pass1 = (idx + r1) % 26
                    val ch1 = ROTOR_OCEAN[pass1] - 'A'
                    val pass2 = (ch1 + r2) % 26
                    val ch2 = ROTOR_SUN[pass2] - 'A'
                    val pass3 = (ch2 + r3) % 26
                    (ROTOR_DRIFT[pass3] - 'A' + 26) % 26
                } else {
                    // Decrypt reverse
                    val posInDrift = ROTOR_DRIFT.indexOf('A' + idx)
                    val unpass3 = (posInDrift - r3 + 26) % 26
                    val posInSun = ROTOR_SUN.indexOf('A' + unpass3)
                    val unpass2 = (posInSun - r2 + 26) % 26
                    val posInOcean = ROTOR_OCEAN.indexOf('A' + unpass2)
                    (posInOcean - r1 + 26) % 26
                }

                sb.append(('A' + shiftedIndex))

                // Rotate rotors
                r1 = (r1 + 1) % 26
                if (r1 == 0) {
                    r2 = (r2 + 1) % 26
                    if (r2 == 0) {
                        r3 = (r3 + 1) % 26
                    }
                }
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun processOceanWaveCipher(input: String, settings: EnigmaSettings, isEncrypt: Boolean): String {
        val shiftBase = (settings.rotor1Pos + settings.rotor2Pos * 2 + settings.rotor3Pos * 3) % 26
        val sb = StringBuilder()
        var charCount = 0

        for (ch in input.uppercase(Locale.ROOT)) {
            if (ch in ALPHABET) {
                val waveShift = (shiftBase + (charCount % 5) * 2) % 26
                val idx = ch - 'A'
                val newIdx = if (isEncrypt) (idx + waveShift) % 26 else (idx - waveShift + 26) % 26
                sb.append(('A' + newIdx))
                charCount++
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun processStegoVectorEncode(input: String): String {
        // Encodes string into a hex vector waveform representation
        val sb = StringBuilder("WV-[")
        for ((idx, ch) in input.withIndex()) {
            val hex = Integer.toHexString(ch.code).uppercase(Locale.ROOT)
            sb.append(hex)
            if (idx < input.length - 1) sb.append(":")
        }
        sb.append("]-SLOT")
        return sb.toString()
    }

    private fun processStegoVectorDecode(input: String): String {
        try {
            val clean = input.trim()
            if (!clean.startsWith("WV-[") || !clean.endsWith("]-SLOT")) {
                return "Invalid Stego Vector Format"
            }
            val content = clean.substring(4, clean.length - 6)
            val parts = content.split(":")
            val sb = StringBuilder()
            for (p in parts) {
                if (p.isNotBlank()) {
                    val code = p.toInt(16)
                    sb.append(code.toChar())
                }
            }
            return sb.toString()
        } catch (e: Exception) {
            return "Decryption Error: Check Vector Key"
        }
    }

    // Preset Campground & Surf Quests
    data class QuestClue(
        val code: String,
        val clueTitle: String,
        val location: String,
        val encryptedText: String,
        val rewardHarmony: Int
    )

    val PRESET_QUESTS = listOf(
        QuestClue(
            code = "CAMP_01",
            clueTitle = "Sunset Point Brick #9",
            location = "North Campground Lookout",
            encryptedText = "RIDE THE MIDDAY APEX WAVE WITH CREW",
            rewardHarmony = 100
        ),
        QuestClue(
            code = "SURF_02",
            clueTitle = "Ocean Wave Frequency 88.5",
            location = "South Beach Surf Hut",
            encryptedText = "SOVEREIGN BEAT 90 PERCENT CREATOR SPLIT",
            rewardHarmony = 150
        ),
        QuestClue(
            code = "VOID_03",
            clueTitle = "Void Relay Node Dragon 9",
            location = "Main Pier Screen",
            encryptedText = "CATCH YOU ON THE NEXT SET",
            rewardHarmony = 200
        )
    )
}
