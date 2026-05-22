package com.nammametro.sahaya.ui.home

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nammametro.sahaya.R
import com.nammametro.sahaya.core.theme.*
import com.nammametro.sahaya.domain.model.MetroLine
import com.nammametro.sahaya.domain.model.Station

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToFare: (String, String) -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var showAiSheet by remember { mutableStateOf(false) }
    var aiQuery by remember { mutableStateOf("") }
    var activeField by remember { mutableStateOf<Int?>(null) }

    val voicePrompt = stringResource(R.string.voice_prompt)
    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val text = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull() ?: return@rememberLauncherForActivityResult
            when (activeField) {
                1 -> viewModel.setFromQuery(text)
                2 -> viewModel.setToQuery(text)
            }
        }
    }

    fun launchSpeech(field: Int) {
        activeField = field
        speechLauncher.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "kn-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, voicePrompt)
        })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(R.drawable.logo), contentDescription = null, modifier = Modifier.size(28.dp).clip(RoundedCornerShape(6.dp)))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.app_name), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.settings))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MetroPrimary,
                    titleContentColor = MetroOnPrimary,
                    actionIconContentColor = MetroOnPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            // Metro header banner
            Box(
                modifier = Modifier.fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(MetroPrimary, Color(0xFF4A148C))))
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(R.drawable.logo), contentDescription = null, modifier = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)))
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text(stringResource(R.string.app_name), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text(stringResource(R.string.tagline), color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    // Line indicators
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        LineTag(color = PurpleLine, label = "Purple Line")
                        LineTag(color = GreenLine, label = "Green Line")
                        LineTag(color = GoldInterchange, label = "Interchange", textColor = Color.Black)
                    }
                }
            }

            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

                // Journey input card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(4.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(stringResource(R.string.show_route), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MetroPrimary)

                        // From field
                        StationField(
                            label = stringResource(R.string.where_are_you),
                            value = state.fromQuery,
                            onValueChange = viewModel::setFromQuery,
                            suggestions = state.fromSuggestions,
                            onSuggestionClick = viewModel::selectFromStation,
                            onMicClick = { launchSpeech(1) },
                            isSelected = state.fromStation != null,
                            icon = R.drawable.ic_metro_station,
                            iconTint = PurpleLine
                        )

                        // Route connector
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 8.dp)) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                repeat(4) {
                                    Box(Modifier.size(width = 2.dp, height = 4.dp).background(MetroPrimary.copy(alpha = 0.4f)))
                                    Spacer(Modifier.height(2.dp))
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Icon(Icons.Default.SwapVert, contentDescription = null, tint = MetroPrimary.copy(alpha = 0.5f), modifier = Modifier.size(20.dp))
                        }

                        // To field
                        StationField(
                            label = stringResource(R.string.where_to_go),
                            value = state.toQuery,
                            onValueChange = viewModel::setToQuery,
                            suggestions = state.toSuggestions,
                            onSuggestionClick = viewModel::selectToStation,
                            onMicClick = { launchSpeech(2) },
                            isSelected = state.toStation != null,
                            icon = R.drawable.ic_metro_station,
                            iconTint = GreenLine
                        )
                    }
                }

                // Error message
                state.error?.let { error ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ErrorRed.copy(alpha = 0.1f)),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(error, color = ErrorRed, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            IconButton(onClick = viewModel::clearError, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Close, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                // Show Route button
                Button(
                    onClick = {
                        if (viewModel.validateAndRoute()) {
                            onNavigateToFare(state.fromStation!!.id, state.toStation!!.id)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MetroPrimary),
                    shape = RoundedCornerShape(14.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Image(painterResource(R.drawable.ic_metro_train), contentDescription = null, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(stringResource(R.string.show_route), style = MaterialTheme.typography.labelLarge, fontSize = 16.sp)
                }

                // AI Help button
                OutlinedButton(
                    onClick = { showAiSheet = true },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.5.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MetroPrimary)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.ai_help), style = MaterialTheme.typography.labelLarge, fontSize = 15.sp)
                }

                // Quick info strip
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MetroPrimary.copy(alpha = 0.06f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        InfoChip(icon = Icons.Default.Train, label = "68 Stations")
                        InfoChip(icon = Icons.Default.SwapHoriz, label = "Majestic")
                        InfoChip(icon = Icons.Default.WifiOff, label = "Offline ✓")
                    }
                }
            }
        }
    }

    // AI Bottom Sheet
    if (showAiSheet) {
        ModalBottomSheet(onDismissRequest = { showAiSheet = false }) {
            Column(
                Modifier.padding(horizontal = 16.dp).padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MetroPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.ai_help_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text(stringResource(R.string.ai_help_subtitle), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                
                state.aiResponse?.let {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = GreenLine.copy(alpha = 0.08f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column {
                            Text(it, Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
                            TextButton(
                                onClick = viewModel::clearAiResponse,
                                modifier = Modifier.align(Alignment.End).padding(end = 4.dp, bottom = 4.dp)
                            ) {
                                Text("Clear Answer", fontSize = 12.sp)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = aiQuery,
                    onValueChange = { aiQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(stringResource(R.string.ai_placeholder)) },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    trailingIcon = {
                        if (aiQuery.isNotEmpty()) {
                            IconButton(onClick = { aiQuery = "" }) {
                                Icon(Icons.Default.Clear, null, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                )

                Button(
                    onClick = { 
                        viewModel.askAi(aiQuery)
                        aiQuery = "" // Clear input for next question
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    enabled = aiQuery.isNotBlank() && !state.isLoading,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(Modifier.size(20.dp), color = MetroOnPrimary, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.ai_ask))
                    }
                }
            }
        }
    }
}

@Composable
private fun StationField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    suggestions: List<Station>,
    onSuggestionClick: (Station) -> Unit,
    onMicClick: () -> Unit,
    isSelected: Boolean,
    icon: Int,
    iconTint: Color
) {
    Column {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = {
                Image(painterResource(icon), contentDescription = null, modifier = Modifier.size(24.dp))
            },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isSelected) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GreenLine, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(4.dp))
                    }
                    IconButton(onClick = onMicClick) {
                        Icon(Icons.Default.Mic, contentDescription = null, tint = MetroPrimary)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = iconTint,
                focusedLabelColor = iconTint
            )
        )
        AnimatedVisibility(visible = suggestions.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(8.dp),
                shape = RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp)
            ) {
                LazyColumn(modifier = Modifier.heightIn(max = 220.dp)) {
                    items(suggestions, key = { it.id }) { station ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { onSuggestionClick(station) }.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painterResource(if (station.line == MetroLine.PURPLE) R.drawable.ic_line_purple else R.drawable.ic_line_green),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(station.nameKannada, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text(station.nameEnglish, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            }
                            if (station.isInterchange) {
                                Spacer(Modifier.weight(1f))
                                Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = GoldInterchange, modifier = Modifier.size(16.dp))
                            }
                        }
                        Divider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun LineTag(color: Color, label: String, textColor: Color = Color.White) {
    Box(
        Modifier.clip(RoundedCornerShape(20.dp)).background(color).padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(label, color = textColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun InfoChip(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, contentDescription = null, tint = MetroPrimary, modifier = Modifier.size(16.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = MetroPrimary, fontWeight = FontWeight.Medium)
    }
}
