package com.stardazz.smeeting.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MeetingDao {

    @Query("SELECT * FROM meetings ORDER BY created_at_millis DESC")
    fun observeAll(): Flow<List<MeetingEntity>>

    @Query("SELECT * FROM meetings WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): MeetingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(meeting: MeetingEntity)

    @Query("DELETE FROM meetings WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("UPDATE meetings SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)

    @Query("UPDATE meetings SET transcription_text = :text WHERE id = :id")
    suspend fun updateTranscription(id: String, text: String)

    @Query("UPDATE meetings SET transcription_text = transcription_text || :delta WHERE id = :id")
    suspend fun appendTranscription(id: String, delta: String)

    @Query("UPDATE meetings SET summary_json = :summaryJson WHERE id = :id")
    suspend fun updateSummary(id: String, summaryJson: String?)

    @Query("UPDATE meetings SET duration_seconds = :durationSeconds WHERE id = :id")
    suspend fun updateDuration(id: String, durationSeconds: Long)

    @Query("UPDATE meetings SET audio_file_path = :path WHERE id = :id")
    suspend fun updateAudioPath(id: String, path: String?)

    @Query("UPDATE meetings SET participants_json = :participantsJson WHERE id = :id")
    suspend fun updateParticipants(id: String, participantsJson: String)

    @Query("SELECT COUNT(*) FROM meetings")
    suspend fun count(): Int
}
