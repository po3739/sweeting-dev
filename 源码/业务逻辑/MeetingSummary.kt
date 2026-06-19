package com.stardazz.smeeting.domain.model

data class MeetingSummary(
    val briefSummary: String,
    val keyPoints: List<String>,
    val actionItems: List<String>,
    val decisions: List<String>,
    val nextSteps: List<String>,
    val generatedAtMillis: Long,
)
