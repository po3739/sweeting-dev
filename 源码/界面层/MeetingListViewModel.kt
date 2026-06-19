package com.stardazz.smeeting.feature.meeting

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stardazz.smeeting.domain.model.Meeting
import com.stardazz.smeeting.domain.usecase.DeleteMeetingUseCase
import com.stardazz.smeeting.domain.usecase.GetMeetingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class MeetingListViewModel @Inject constructor(
    private val getMeetingsUseCase: GetMeetingsUseCase,
    private val deleteMeetingUseCase: DeleteMeetingUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(MeetingContract.MeetingListState())
    val state: StateFlow<MeetingContract.MeetingListState> = _state.asStateFlow()


    init {
        viewModelScope.launch {
            getMeetingsUseCase().collect { meetings ->
                _state.update { it.copy(meetings = meetings, isLoading = false) }
            }
        }
    }

    fun onIntent(intent: MeetingContract.MeetingListIntent) {
        when (intent) {
            is MeetingContract.MeetingListIntent.Refresh -> refresh()
            is MeetingContract.MeetingListIntent.DeleteMeeting -> delete(intent.id)
            is MeetingContract.MeetingListIntent.OpenDetail -> {}

        }
    }

    private fun refresh() {
        _state.update { it.copy(isLoading = true) }
    }

    private fun delete(id: String) {
        viewModelScope.launch {
            deleteMeetingUseCase(id)
        }
    }

}
