package com.nammametro.sahaya.ui.interchange

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammametro.sahaya.R
import com.nammametro.sahaya.core.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InterchangeScreen(
    @Suppress("UNUSED_PARAMETER") stationId: String,
    onContinue: () -> Unit,
    onBack: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "arrow")
    val arrowOffset by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 12f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "arrow_offset"
    )

    val steps = listOf(
        stringResource(R.string.interchange_step1),
        stringResource(R.string.interchange_step2),
        stringResource(R.string.interchange_step3),
        stringResource(R.string.interchange_step4)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.interchange_title)) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GoldInterchange, titleContentColor = Color.Black, navigationIconContentColor = Color.Black)
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth().border(3.dp, GoldInterchange, RoundedCornerShape(16.dp)), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("⚡", fontSize = 32.sp)
                    Text(stringResource(R.string.majestic_station), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = GoldInterchange)
                    Text(stringResource(R.string.majestic_full_name), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                }
            }

            Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(4.dp)) {
                Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.platform_change), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    PlatformBox(color = PurpleLine, label = stringResource(R.string.purple_platform))
                    Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = GoldInterchange, modifier = Modifier.size(32.dp).offset(y = arrowOffset.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.MoveUp, null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        Text(stringResource(R.string.stairs), style = MaterialTheme.typography.bodySmall)
                    }
                    Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = GoldInterchange, modifier = Modifier.size(32.dp).offset(y = arrowOffset.dp))
                    PlatformBox(color = GreenLine, label = stringResource(R.string.green_platform))
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.step_by_step_guide), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    steps.forEachIndexed { index, step ->
                        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(Modifier.size(32.dp).clip(CircleShape).background(GoldInterchange), contentAlignment = Alignment.Center) {
                                Text("${index + 1}", fontWeight = FontWeight.Bold, color = Color.Black)
                            }
                            Text(step, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        }
                        if (index < steps.lastIndex) Divider(Modifier.padding(start = 44.dp))
                    }
                }
            }

            Button(
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenLine),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.DirectionsTransit, null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.continue_journey), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun PlatformBox(color: Color, label: String) {
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(color.copy(alpha = 0.15f)).border(2.dp, color, RoundedCornerShape(12.dp)).padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = color, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
    }
}
