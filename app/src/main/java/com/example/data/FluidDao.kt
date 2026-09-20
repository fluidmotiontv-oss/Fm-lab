package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FluidDao {
    // Ciphers
    @Query("SELECT * FROM ciphers ORDER BY timestamp DESC")
    fun getAllCiphers(): Flow<List<CipherEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCipher(cipher: CipherEntity)

    @Delete
    suspend fun deleteCipher(cipher: CipherEntity)

    // Beats
    @Query("SELECT * FROM beats ORDER BY createdAt DESC")
    fun getAllBeats(): Flow<List<BeatEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBeat(beat: BeatEntity)

    @Delete
    suspend fun deleteBeat(beat: BeatEntity)

    // Jewel Slots
    @Query("SELECT * FROM jewel_slots ORDER BY slotIndex ASC")
    fun getAllJewelSlots(): Flow<List<JewelSlotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJewelSlot(jewelSlot: JewelSlotEntity)

    @Query("DELETE FROM jewel_slots WHERE slotIndex = :slotIndex")
    suspend fun deleteJewelSlotByIndex(slotIndex: Int)

    // Broadcast Votes
    @Query("SELECT * FROM broadcast_votes ORDER BY voteCount DESC")
    fun getAllVotes(): Flow<List<BroadcastVoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVote(vote: BroadcastVoteEntity)

    @Update
    suspend fun updateVote(vote: BroadcastVoteEntity)
}
