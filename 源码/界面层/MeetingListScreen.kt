package com.stardazz.smeeting.feature.meeting

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.stardazz.smeeting.domain.model.Meeting
import com.stardazz.smeeting.domain.model.MeetingStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeetingListScreen(
    viewModel: MeetingListViewModel,
    onBack: () -> Unit,
    onMeetingClick: (Meeting) -> Unit,
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.onIntent(MeetingContract.MeetingListIntent.Refresh)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Meeting History") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onMeetingClick(Meeting("new", "New Meeting", System.currentTimeMillis())) },
            ) {
                Text("New Meeting")
            }
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (state.meetings.isEmpty()) {
                Text(
                    "No meetings yet",
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.bodyLarge,
                )
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(state.meetings, key = { it.id }) { meeting ->
                        MeetingListItem(
                            meeting = meeting,
                            onClick = { onMeetingClick(meeting) },
                            onDelete = { viewModel.onIntent(MeetingContract.MeetingListIntent.DeleteMeeting(meeting.id)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MeetingListItem(
    meeting: Meeting,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = meeting.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                val statusText = when (meeting.status) {
                    MeetingStatus.RECORDING -> "Recording..."
                    MeetingStatus.TRANSCRIBED -> "Transcribed"
                    MeetingStatus.SUMMARIZING -> "Summarizing..."
                    MeetingStatus.SUMMARIZED -> "Summarized"
                    MeetingStatus.ERROR -> "Error"
                }
                Text(
                    text = "$statusText | ${meeting.durationSeconds / 60}min | ${meeting.transcriptionText.take(50)}...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete")
            }
        }
    }
}
