package com.stardazz.smeeting.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.stardazz.smeeting.domain.model.Meeting
import com.stardazz.smeeting.domain.model.MeetingStatus
import com.stardazz.smeeting.domain.model.MeetingSummary

@Entity(tableName = "meetings")
data class MeetingEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "created_at_millis") val createdAtMillis: Long,
    @ColumnInfo(name = "duration_seconds") val durationSeconds: Long = 0L,
    @ColumnInfo(name = "participants_json") val participantsJson: String = "[]",
    @ColumnInfo(name = "transcription_text") val transcriptionText: String = "",
    @ColumnInfo(name = "audio_file_path") val audioFilePath: String? = null,
    @ColumnInfo(name = "status") val status: String = MeetingStatus.RECORDING.name,
    @ColumnInfo(name = "summary_json") val summaryJson: String? = null,
)

fun MeetingEntity.toDomain(participants: List<String>, summary: MeetingSummary?): Meeting {
    return Meeting(
        id = id,
        title = title,
        createdAtMillis = createdAtMillis,
        durationSeconds = durationSeconds,
        participants = participants,
        transcriptionText = transcriptionText,
        audioFilePath = audioFilePath,
        status = MeetingStatus.valueOf(status),
        summary = summary,
    )
}

fun Meeting.toEntity(
    participantsJson: String,
    summaryJson: String?, ): MeetingEntity {
    return MeetingEntity(
        id = id,
        title = title,
        createdAtMillis = createdAtMillis,
        durationSeconds = durationSeconds,
        participantsJson = participantsJson,
        transcriptionText = transcriptionText,
        audioFilePath = audioFilePath,
        status = status.name,
        summaryJson = summaryJson,
    )
}
