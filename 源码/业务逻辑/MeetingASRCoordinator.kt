package com.stardazz.smeeting.domain.usecase

import com.stardazz.smeeting.domain.model.Meeting
import com.stardazz.smeeting.domain.model.MeetingStatus
import com.stardazz.smeeting.domain.model.Transcription
import com.stardazz.smeeting.domain.repository.MeetingRepository
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MeetingRecordingState(
    val meeting: Meeting? = null,
    val isRecording: Boolean = false,
    val elapsedSeconds: Long = 0L,
    val transcriptionText: String = "",
    val audioLevel: Float = 0f,
)

class MeetingASRCoordinator @Inject constructor(
    private val startMeetingUseCase: StartMeetingUseCase,
    private val stopMeetingUseCase: StopMeetingUseCase,
    private val startASRUseCase: StartASRUseCase,
    private val stopASRUseCase: StopASRUseCase,
    private val meetingRepository: MeetingRepository,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var timerJob: Job? = null
    private var asrCollectionJob: Job? = null

    private val _state = MutableStateFlow(MeetingRecordingState())
    val state: StateFlow<MeetingRecordingState> = _state.asStateFlow()

    fun startMeetingRecording(title: String) {
        scope.launch {
            val meeting = startMeetingUseCase(title)
            _state.value = _state.value.copy(meeting = meeting, isRecording = true)

            val asrFlow = startASRUseCase()
            asrCollectionJob = scope.launch(Dispatchers.Default) {
                var accumulated = StringBuilder()
                asrFlow.collect { transcription: Transcription ->
                    if (transcription.text.isNotEmpty()) {
                        accumulated = StringBuilder(transcription.text)
                        _state.value = _state.value.copy(
                            transcriptionText = transcription.text,
                        )
                        meetingRepository.appendTranscription(
                            meeting.id, transcription.text
                        )
                    }
                }
            }

            timerJob = scope.launch {
                var seconds = 0L
                while (true) {
                    kotlinx.coroutines.delay(1000)
                    seconds++
                    _state.value = _state.value.copy(elapsedSeconds = seconds)
                }
            }
        }
    }

    suspend fun stopMeetingRecording(audioFilePath: String?) {
        val meeting = _state.value.meeting ?: return
        val elapsed = _state.value.elapsedSeconds

        asrCollectionJob?.cancel()
        timerJob?.cancel()

        val finalText = stopASRUseCase() ?: _state.value.transcriptionText

        stopMeetingUseCase(meeting, finalText, audioFilePath, elapsed)

        _state.value = MeetingRecordingState()
    }

    fun cancelRecording() {
        asrCollectionJob?.cancel()
        timerJob?.cancel()
        scope.launch {
            stopASRUseCase()
            _state.value.meeting?.let {
                meetingRepository.delete(it.id)
            }
            _state.value = MeetingRecordingState()
        }
    }

    fun cleanup() {
        scope.cancel()
    }
}
