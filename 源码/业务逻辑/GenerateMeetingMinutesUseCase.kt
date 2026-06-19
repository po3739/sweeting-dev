package com.stardazz.smeeting.domain.usecase

import com.stardazz.smeeting.domain.model.Meeting
import com.stardazz.smeeting.domain.model.MeetingStatus
import com.stardazz.smeeting.domain.model.MeetingSummary
import com.stardazz.smeeting.domain.repository.MeetingRepository
import com.stardazz.smeeting.domain.repository.LLMRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GenerateMeetingMinutesUseCase @Inject constructor(
    private val meetingRepository: MeetingRepository,
    private val llmRepository: LLMRepository,
) {
    operator fun invoke(meeting: Meeting): Flow<String> {
        return llmRepository.summarize(buildMinutesPrompt(meeting))
    }

    suspend fun saveStructuredSummary(meetingId: String, rawText: String) {
        val summary = parseStructuredSummary(rawText)
        meetingRepository.updateSummary(meetingId, summary)
        meetingRepository.updateStatus(meetingId, MeetingStatus.SUMMARIZED)
    }

    suspend fun markSummarizing(meetingId: String) {
        meetingRepository.updateStatus(meetingId, MeetingStatus.SUMMARIZING)
    }

    private fun buildMinutesPrompt(meeting: Meeting): String {
        val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA)
            .format(Date(meeting.createdAtMillis))
        val durationMin = meeting.durationSeconds / 60
        val participantsStr = meeting.participants.joinToString(", ")

        return buildString {
            appendLine("You are a professional meeting minutes assistant.")
            appendLine("Analyze the following meeting transcription")
            appendLine("and produce a structured summary in Chinese.")
            appendLine()
            appendLine("Meeting Title: ${meeting.title}")
            appendLine("Date: $dateStr")
            appendLine("Duration: ${durationMin}minutes")
            appendLine("Participants: $participantsStr")
            appendLine()
            appendLine("Transcription:")
            appendLine(meeting.transcriptionText)
            appendLine()
            appendLine("Please provide the following sections in Chinese:")
            appendLine("1. Brief Summary (2-3 sentences)")
            appendLine("2. Key Points")
            appendLine("3. Action Items")
            appendLine("4. Decisions Made")
            appendLine("5. Next Steps")
        }
    }

    private fun parseStructuredSummary(rawText: String): MeetingSummary {
        val lines = rawText.lines()
        var briefSummary = ""
        val keyPoints = mutableListOf<String>()
        val actionItems = mutableListOf<String>()
        val decisions = mutableListOf<String>()
        val nextSteps = mutableListOf<String>()

        var currentSection = ""
        for (line in lines) {
            val trimmed = line.trim()
            when {
                trimmed.contains("Brief Summary", ignoreCase = true) ||
                trimmed.contains("Summary", ignoreCase = true) -> currentSection = "summary"
                trimmed.contains("Key Points", ignoreCase = true) -> currentSection = "keypoints"
                trimmed.contains("Action Items", ignoreCase = true) -> currentSection = "actions"
                trimmed.contains("Decisions", ignoreCase = true) -> currentSection = "decisions"
                trimmed.contains("Next Steps", ignoreCase = true) -> currentSection = "next"
                trimmed.startsWith("-") || trimmed.startsWith("*") || trimmed.startsWith("\u2022") -> {
                    val item = trimmed.drop(1).trim()
                    when (currentSection) {
                        "keypoints" -> keyPoints.add(item)
                        "actions" -> actionItems.add(item)
                        "decisions" -> decisions.add(item)
                        "next" -> nextSteps.add(item)
                        else -> {}
                    }
                }
                currentSection == "summary" && trimmed.isNotEmpty() -> {
                    briefSummary = if (briefSummary.isEmpty()) trimmed else "$briefSummary $trimmed"
                }
            }
        }

        return MeetingSummary(
            briefSummary = briefSummary.ifEmpty { rawText.take(200) },
            keyPoints = keyPoints.ifEmpty { listOf("See full summary") },
            actionItems = actionItems.ifEmpty { listOf("See full summary") },
            decisions = decisions.ifEmpty { listOf("See full summary") },
            nextSteps = nextSteps.ifEmpty { listOf("See full summary") },
            generatedAtMillis = System.currentTimeMillis(),
        )
    }
}
