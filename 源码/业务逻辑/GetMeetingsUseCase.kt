package com.stardazz.smeeting.domain.usecase

import com.stardazz.smeeting.domain.model.Meeting
import com.stardazz.smeeting.domain.repository.MeetingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMeetingsUseCase @Inject constructor(
    private val meetingRepository: MeetingRepository,
) {
    operator fun invoke(): Flow<List<Meeting>> =
        meetingRepository.observeAll()
}
