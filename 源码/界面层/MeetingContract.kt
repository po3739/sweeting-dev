package com.stardazz.smeeting.feature.meeting

import com.stardazz.smeeting.domain.model.Meeting
import com.stardazz.smeeting.domain.model.MeetingSummary

object MeetingContract {
    data class MeetingListState(
        val meetings: List<Meeting> = emptyList(),
        val isLoading: Boolean = true,
    )

    data class MeetingDetailState(
        val meeting: Meeting? = null,
        val isLoading: Boolean = true,
        val isSummarizing: Boolean = false,
        val streamingSummary: String = "",
    )

    sealed interface MeetingListIntent {
        data object Refresh : MeetingListIntent
        data class DeleteMeeting(val id: String) : MeetingListIntent
        data class OpenDetail(val meeting: Meeting) : MeetingListIntent
    }

    sealed interface MeetingDetailIntent {
        data object GenerateSummary : MeetingDetailIntent
        data object Back : MeetingDetailIntent
    }
}
