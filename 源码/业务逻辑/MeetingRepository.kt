package com.stardazz.smeeting.domain.repository

import com.stardazz.smeeting.domain.model.Meeting
import com.stardazz.smeeting.domain.model.MeetingSummary
import com.stardazz.smeeting.domain.model.MeetingStatus
import kotlinx.coroutines.flow.Flow

interface MeetingRepository {
    fun observeAll(): Flow<List<Meeting>>

    suspend fun getById(id: String): Meeting?

    suspend fun create(meeting: Meeting)

    suspend fun update(meeting: Meeting)

    suspend fun delete(id: String)

    suspend fun updateTranscription(id: String, text: String)

    suspend fun appendTranscription(id: String, delta: String)

    suspend fun updateStatus(id: String, status: MeetingStatus)

    suspend fun updateSummary(id: String, summary: MeetingSummary)

    suspend fun updateDuration(id: String, durationSeconds: Long)

    suspend fun updateAudioPath(id: String, path: String)
}
