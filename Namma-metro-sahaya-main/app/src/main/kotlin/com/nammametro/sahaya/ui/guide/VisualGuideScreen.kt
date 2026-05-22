package com.nammametro.sahaya.ui.guide

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.nammametro.sahaya.R
import com.nammametro.sahaya.core.theme.*
import com.nammametro.sahaya.domain.model.JourneyStep
import com.nammametro.sahaya.domain.model.MetroLine
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisualGuideScreen(
    onInterchange: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: VisualGuideViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.currentStep) {
        if (state.steps.isNotEmpty()) listState.animateScrollToItem(state.currentStep)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.visual_guide)) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MetroPrimary, titleContentColor = MetroOnPrimary, navigationIconContentColor = MetroOnPrimary)
            )
        },
        bottomBar = {
            if (state.steps.isNotEmpty()) {
                Surface(shadowElevation = 8.dp) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(onClick = viewModel::prevStep, enabled = state.currentStep > 0) {
                            Icon(Icons.Default.ArrowBack, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.previous))
                        }
                        AssistChip(
                            onClick = { scope.launch { listState.animateScrollToItem(state.currentStep) } },
                            label = { Text(stringResource(R.string.my_stop), style = MaterialTheme.typography.bodySmall) },
                            leadingIcon = { Icon(Icons.Default.MyLocation, null, Modifier.size(16.dp)) }
                        )
                        Button(
                            onClick = {
                                val step = state.steps.getOrNull(state.currentStep)
                                if (step?.isInterchange == true) {
                                    onInterchange(state.pathResult?.interchangeStations?.firstOrNull()?.id ?: "MJC_P")
                                } else {
                                    viewModel.nextStep()
                                }
                            },
                            enabled = state.currentStep < state.steps.lastIndex,
                            colors = ButtonDefaults.buttonColors(containerColor = MetroPrimary)
                        ) {
                            Text(stringResource(R.string.next_step))
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Default.ArrowForward, null, Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                state.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                state.error != null -> Column(Modifier.align(Alignment.Center).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.ErrorOutline, null, Modifier.size(64.dp), tint = ErrorRed)
                    Spacer(Modifier.height(16.dp))
                    Text(state.error!!, color = ErrorRed, style = MaterialTheme.typography.bodyLarge)
                }
                state.steps.isNotEmpty() -> Column {
                    LinearProgressIndicator(
                        progress = (state.currentStep + 1).toFloat() / state.steps.size,
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        color = MetroPrimary
                    )
                    Text(
                        stringResource(R.string.step_of, state.currentStep + 1, state.steps.size),
                        Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    LazyColumn(state = listState, contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        itemsIndexed(state.steps) { index, step ->
                            StepCard(step = step, isCurrent = index == state.currentStep, isPast = index < state.currentStep)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepCard(step: JourneyStep, isCurrent: Boolean, isPast: Boolean) {
    val lineColor = if (step.lineColor == MetroLine.PURPLE) PurpleLine else GreenLine
    val borderColor by animateColorAsState(
        when { step.isInterchange -> GoldInterchange; isCurrent -> lineColor; else -> Color.Transparent }, label = "border"
    )
    val borderWidth = if (isCurrent || step.isInterchange) 2.dp else 0.dp

    Card(
        modifier = Modifier.fillMaxWidth().border(borderWidth, borderColor, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = when {
            step.isInterchange -> GoldInterchange.copy(alpha = 0.08f)
            isCurrent -> lineColor.copy(alpha = 0.06f)
            isPast -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            else -> MaterialTheme.colorScheme.surface
        }),
        elevation = CardDefaults.cardElevation(if (isCurrent) 6.dp else 2.dp)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(if (isPast) Color.Gray else lineColor), contentAlignment = Alignment.Center) {
                if (isPast) Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(20.dp))
                else Text("${step.stepNumber}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(step.stationNameKannada, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                    Box(Modifier.clip(RoundedCornerShape(8.dp)).background(lineColor).padding(horizontal = 6.dp, vertical = 2.dp)) {
                        Text(stringResource(if (step.lineColor == MetroLine.PURPLE) R.string.purple_line else R.string.green_line), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text(step.stationName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                if (step.isInterchange) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.SwapHoriz, null, tint = GoldInterchange, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.change_line_here), color = GoldInterchange, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    }
                    step.interchangeInstruction?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)) }
                } else {
                    Text(step.instructionKannada, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                }
                AsyncImage(
                    model = "file:///android_asset/stations/${step.photoAssetPath}.jpg",
                    contentDescription = step.stationName,
                    modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}
