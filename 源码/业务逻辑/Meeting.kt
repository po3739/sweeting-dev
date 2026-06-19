package com.stardazz.smeeting.domain.model

data class Meeting(
    val id: String,
    val title: String,
    val createdAtMillis: Long,
    val durationSeconds: Long = 0L,
    val participants: List<String> = emptyList(),
    val transcriptionText: String = "",
    val audioFilePath: String? = null,
    val status: MeetingStatus = MeetingStatus.RECORDING,
    val summary: MeetingSummary? = null,
)

enum class MeetingStatus {
    RECORDING,
    TRANSCRIBED,
    SUMMARIZING,
    SUMMARIZED,
    ERROR,
}
