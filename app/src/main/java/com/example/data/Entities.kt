package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ciphers")
data class CipherEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val originalText: String,
    val cipherText: String,
    val cipherType: String, // "Rotor", "Wave", "Stego"
    val timestamp: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false
)

@Entity(tableName = "beats")
data class BeatEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val bpm: Int,
    val genreStyle: String, // "Dub/Reggae", "Trip-Hop", "Funky House"
    val patternJson: String, // Step sequence matrix representation
    val createdAt: Long = System.currentTimeMillis(),
    val harmonyEarned: Int = 50
)

@Entity(tableName = "jewel_slots")
data class JewelSlotEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val slotIndex: Int,
    val title: String,
    val itemType: String, // "Vector Sticker", "Beat Stem", "Encrypted Cipher", "AR Story"
    val content: String,
    val author: String = "Sovereign Creator",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "broadcast_votes")
data class BroadcastVoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val category: String, // "AR Overlay", "Campground Stream", "Big Screen Broadcast"
    val voteCount: Int = 0,
    val userVoted: Boolean = false,
    val author: String = "Beach Crew"
)
