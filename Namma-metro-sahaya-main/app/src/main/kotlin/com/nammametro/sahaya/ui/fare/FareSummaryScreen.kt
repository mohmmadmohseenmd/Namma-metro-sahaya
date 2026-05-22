package com.nammametro.sahaya.ui.fare

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nammametro.sahaya.R
import com.nammametro.sahaya.core.theme.*
import com.nammametro.sahaya.domain.model.MetroLine

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FareSummaryScreen(
    onStartJourney: (String, String) -> Unit,
    onBack: () -> Unit,
    viewModel: FareSummaryViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.fare_info)) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MetroPrimary, titleContentColor = MetroOnPrimary, navigationIconContentColor = MetroOnPrimary)
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                state.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                state.error != null -> ErrorState(state.error!!, onBack)
                state.pathResult != null -> {
                    val path = state.pathResult!!
                    val fromStation = path.stations.first()
                    val toStation = path.stations.last()
                    val minutes = path.totalTimeSeconds / 60

                    Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(4.dp)) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(stringResource(R.string.journey_summary), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    LineChip(fromStation.line)
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(fromStation.nameKannada, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                        Text(fromStation.nameEnglish, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = MetroPrimary, modifier = Modifier.padding(start = 8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    LineChip(toStation.line)
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(toStation.nameKannada, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                        Text(toStation.nameEnglish, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                Divider()
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(stringResource(R.string.stations_count, path.stations.size), style = MaterialTheme.typography.bodyMedium)
                                    if (path.hasInterchange) {
                                        AssistChip(
                                            onClick = {},
                                            label = { Text(stringResource(R.string.line_change), style = MaterialTheme.typography.bodySmall) },
                                            leadingIcon = { Icon(Icons.Default.SwapHoriz, null, Modifier.size(16.dp)) },
                                            colors = AssistChipDefaults.assistChipColors(containerColor = GoldInterchange.copy(alpha = 0.2f))
                                        )
                                    }
                                }
                            }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MetroPrimary),
                            elevation = CardDefaults.cardElevation(6.dp)
                        ) {
                            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(stringResource(R.string.ticket_fare), color = MetroOnPrimary.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyMedium)
                                Text("₹${path.totalFareRupees}", color = MetroOnPrimary, fontSize = 48.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Schedule, contentDescription = null, tint = MetroOnPrimary.copy(alpha = 0.8f), modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(stringResource(R.string.travel_time) + ": " + stringResource(R.string.time_minutes, minutes), color = MetroOnPrimary, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                        }

                        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = GreenLineLight.copy(alpha = 0.2f))) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(stringResource(R.string.token_card_info), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(stringResource(R.string.token_counter), style = MaterialTheme.typography.bodyMedium)
                                Text(stringResource(R.string.smart_card_tap), style = MaterialTheme.typography.bodyMedium)
                                Text(stringResource(R.string.token_slot), style = MaterialTheme.typography.bodyMedium)
                            }
                        }

                        Button(
                            onClick = { onStartJourney(fromStation.id, toStation.id) },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GreenLine),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.DirectionsTransit, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.start_journey), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LineChip(line: MetroLine) {
    Box(
        Modifier.size(width = 48.dp, height = 24.dp).clip(RoundedCornerShape(12.dp))
            .background(if (line == MetroLine.PURPLE) PurpleLine else GreenLine),
        contentAlignment = Alignment.Center
    ) {
        Text(
            stringResource(if (line == MetroLine.PURPLE) R.string.purple_line else R.string.green_line),
            color = MetroOnPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ErrorState(error: String, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(16.dp))
        Text(error, style = MaterialTheme.typography.bodyLarge, color = ErrorRed)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onBack) { Text(stringResource(R.string.go_back)) }
    }
}
