package com.stardazz.smeeting.domain.usecase

import com.stardazz.smeeting.domain.model.Meeting
import com.stardazz.smeeting.domain.model.MeetingStatus
import com.stardazz.smeeting.domain.repository.MeetingRepository
import javax.inject.Inject

class StopMeetingUseCase @Inject constructor(
    private val meetingRepository: MeetingRepository,
) {
    suspend operator fun invoke(
        meeting: Meeting,
        finalTranscription: String,
        audioFilePath: String?,
        durationSeconds: Long,
    ) {
        val updated = meeting.copy(
            transcriptionText = finalTranscription,
            audioFilePath = audioFilePath,
            durationSeconds = durationSeconds,
            status = MeetingStatus.TRANSCRIBED,
        )
        meetingRepository.update(updated)
    }
}
