package com.stardazz.smeeting.domain.usecase

import com.stardazz.smeeting.domain.model.Meeting
import com.stardazz.smeeting.domain.model.MeetingStatus
import com.stardazz.smeeting.domain.repository.MeetingRepository
import java.util.UUID
import javax.inject.Inject

class StartMeetingUseCase @Inject constructor(
    private val meetingRepository: MeetingRepository,
) {
    suspend operator fun invoke(title: String): Meeting {
        val meeting = Meeting(
            id = UUID.randomUUID().toString(),
            title = title,
            createdAtMillis = System.currentTimeMillis(),
            status = MeetingStatus.RECORDING,
        )
        meetingRepository.create(meeting)
        return meeting
    }
}
