package com.stardazz.smeeting.feature.meeting

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.stardazz.smeeting.domain.model.MeetingStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeetingDetailScreen(
    viewModel: MeetingDetailViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val meeting = state.meeting
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(meeting?.title ?: "Meeting Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (meeting != null && meeting.status == MeetingStatus.TRANSCRIBED) {
                        IconButton(
                            onClick = { viewModel.onIntent(MeetingContract.MeetingDetailIntent.GenerateSummary) },
                            enabled = !state.isSummarizing,
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = "Generate Summary")
                        }
                    }
                },
            )
        },
    ) { padding ->
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (meeting != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(scrollState),
            ) {
                Text("Duration: ${meeting.durationSeconds / 60}m ${meeting.durationSeconds % 60}s",
                    style = MaterialTheme.typography.bodyMedium)
                if (meeting.participants.isNotEmpty()) {
                    Text("Participants: ${meeting.participants.joinToString(", ")}",
                        style = MaterialTheme.typography.bodyMedium)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Transcription", style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = meeting.transcriptionText.ifEmpty { "No transcription" },
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Summary", style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                if (state.isSummarizing) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(state.streamingSummary.ifEmpty { "Generating summary..." },
                                style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                } else {
                    val summary = meeting.summary
                    if (summary != null) {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Brief Summary", fontWeight = FontWeight.SemiBold)
                                Text(summary.briefSummary, style = MaterialTheme.typography.bodyMedium)
                                Spacer(modifier = Modifier.height(8.dp))
                                if (summary.keyPoints.isNotEmpty()) {
                                    Text("Key Points", fontWeight = FontWeight.SemiBold)
                                    summary.keyPoints.forEach { Text("- $it", style = MaterialTheme.typography.bodySmall) }
                                    Spacer(modifier = Modifier.height(4.dp))
                                }
                                if (summary.actionItems.isNotEmpty()) {
                                    Text("Action Items", fontWeight = FontWeight.SemiBold)
                                    summary.actionItems.forEach { Text("- $it", style = MaterialTheme.typography.bodySmall) }
                                }
                            }
                        }
                    } else {
                        Text("No summary yet. Tap the sparkle icon to generate.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
