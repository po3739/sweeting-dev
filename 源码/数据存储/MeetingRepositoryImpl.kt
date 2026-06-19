package com.stardazz.smeeting.data.repository

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.stardazz.smeeting.data.db.MeetingDao
import com.stardazz.smeeting.data.db.toDomain
import com.stardazz.smeeting.data.db.toEntity
import com.stardazz.smeeting.domain.model.Meeting
import com.stardazz.smeeting.domain.model.MeetingStatus
import com.stardazz.smeeting.domain.model.MeetingSummary
import com.stardazz.smeeting.domain.repository.MeetingRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class MeetingRepositoryImpl @Inject constructor(
    private val dao: MeetingDao,
    private val gson: Gson,
) : MeetingRepository {

    override fun observeAll(): Flow<List<Meeting>> =
        dao.observeAll().map { entities ->
            entities.map { entity ->
                entity.toDomain(
                    participants = parseParticipants(entity.participantsJson),
                    summary = parseSummary(entity.summaryJson),
                )
            }
        }

    override suspend fun getById(id: String): Meeting? {
        val entity = dao.getById(id) ?: return null
        return entity.toDomain(
            participants = parseParticipants(entity.participantsJson),
            summary = parseSummary(entity.summaryJson),
        )
    }

    override suspend fun create(meeting: Meeting) {
        dao.insert(
            meeting.toEntity(
                participantsJson = toParticipantsJson(meeting.participants),
                summaryJson = toSummaryJson(meeting.summary),
            )
        )
    }

    override suspend fun update(meeting: Meeting) {
        dao.insert(
            meeting.toEntity(
                participantsJson = toParticipantsJson(meeting.participants),
                summaryJson = toSummaryJson(meeting.summary),
            )
        )
    }

    override suspend fun delete(id: String) {
        dao.deleteById(id)
    }

    override suspend fun updateTranscription(id: String, text: String) {
        dao.updateTranscription(id, text)
    }

    override suspend fun appendTranscription(id: String, delta: String) {
        dao.appendTranscription(id, delta)
    }

    override suspend fun updateStatus(id: String, status: MeetingStatus) {
        dao.updateStatus(id, status.name)
    }

    override suspend fun updateSummary(id: String, summary: MeetingSummary) {
        dao.updateSummary(id, gson.toJson(summary))
    }

    override suspend fun updateDuration(id: String, durationSeconds: Long) {
        dao.updateDuration(id, durationSeconds)
    }

    override suspend fun updateAudioPath(id: String, path: String) {
        dao.updateAudioPath(id, path)
    }

    private fun parseParticipants(json: String): List<String> {
        return try {
            val listType = object : TypeToken<List<String>>() {}.type
            gson.fromJson(json, listType) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseSummary(json: String?): MeetingSummary? {
        return try {
            json?.let { gson.fromJson(it, MeetingSummary::class.java) }
        } catch (_: Exception) {
            null
        }
    }

    private fun toParticipantsJson(participants: List<String>): String {
        return gson.toJson(participants)
    }

    private fun toSummaryJson(summary: MeetingSummary?): String? {
        return summary?.let { gson.toJson(it) }
    }
}
