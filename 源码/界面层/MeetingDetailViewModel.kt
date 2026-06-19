package com.stardazz.smeeting.feature.meeting

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stardazz.smeeting.domain.model.Meeting
import com.stardazz.smeeting.domain.model.MeetingStatus
import com.stardazz.smeeting.domain.usecase.GenerateMeetingMinutesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class MeetingDetailViewModel @Inject constructor(
    private val generateMeetingMinutesUseCase: GenerateMeetingMinutesUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(MeetingContract.MeetingDetailState())
    val state: StateFlow<MeetingContract.MeetingDetailState> = _state.asStateFlow()

    fun loadMeeting(meeting: Meeting) {
        _state.update { it.copy(meeting = meeting, isLoading = false) }
    }

    fun onIntent(intent: MeetingContract.MeetingDetailIntent) {
        when (intent) {
            is MeetingContract.MeetingDetailIntent.GenerateSummary -> generateSummary()
            is MeetingContract.MeetingDetailIntent.Back -> { /* handled by navigation */ }
        }
    }

    private fun generateSummary() {
        val meeting = _state.value.meeting ?: return
        _state.update { it.copy(isSummarizing = true, streamingSummary = "") }

        viewModelScope.launch {
            generateMeetingMinutesUseCase.markSummarizing(meeting.id)
            val fullText = StringBuilder()
            generateMeetingMinutesUseCase(meeting).collect { token ->
                fullText.append(token)
                _state.update { it.copy(streamingSummary = fullText.toString()) }
            }
            generateMeetingMinutesUseCase.saveStructuredSummary(meeting.id, fullText.toString())
            _state.update { it.copy(isSummarizing = false) }
        }
    }

    fun updateMeeting(meeting: Meeting) {
        _state.update { it.copy(meeting = meeting) }
    }
}
