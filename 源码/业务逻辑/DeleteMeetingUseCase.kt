package com.stardazz.smeeting.domain.usecase

import com.stardazz.smeeting.domain.repository.MeetingRepository
import javax.inject.Inject

class DeleteMeetingUseCase @Inject constructor(
    private val meetingRepository: MeetingRepository,
) {
    suspend operator fun invoke(id: String) {
        meetingRepository.delete(id)
    }
}
