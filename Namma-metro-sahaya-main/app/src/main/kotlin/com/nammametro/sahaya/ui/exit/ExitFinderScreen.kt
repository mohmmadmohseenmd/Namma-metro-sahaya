package com.nammametro.sahaya.ui.exit

import androidx.compose.animation.core.*
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nammametro.sahaya.R
import com.nammametro.sahaya.core.theme.*
import com.nammametro.sahaya.domain.model.ExitGate
import com.nammametro.sahaya.domain.model.LandmarkCategory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExitFinderScreen(
    onBack: () -> Unit,
    viewModel: ExitFinderViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.exit_finder)) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MetroPrimary, titleContentColor = MetroOnPrimary, navigationIconContentColor = MetroOnPrimary)
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = viewModel::search,
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                placeholder = { Text(stringResource(R.string.search_destination)) },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.search("") }) { Icon(Icons.Default.Clear, null) }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            when {
                state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                state.filteredExits.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.ExitToApp, null, Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                        Spacer(Modifier.height(16.dp))
                        Text(stringResource(R.string.no_exits_found), style = MaterialTheme.typography.bodyLarge)
                    }
                }
                else -> LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(state.filteredExits) { index, exit ->
                        ExitGateCard(exit = exit, isRecommended = index == 0)
                    }
                }
            }
        }
    }
}

@Composable
private fun ExitGateCard(exit: ExitGate, isRecommended: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse),
        label = "glow_alpha"
    )
    val borderColor = if (isRecommended) GreenLine.copy(alpha = glowAlpha) else Color.Transparent

    Card(
        modifier = Modifier.fillMaxWidth().border(if (isRecommended) 2.dp else 0.dp, borderColor, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(if (isRecommended) 6.dp else 2.dp)
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.gate, exit.gateNumber), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MetroPrimary)
                Text(exit.category.toEmoji(), fontSize = 20.sp)
            }
            if (isRecommended) {
                Text(stringResource(R.string.recommended), color = GreenLine, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            }
            Text(exit.landmarkKannada, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(exit.landmarkEnglish, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DirectionsWalk, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                Spacer(Modifier.width(2.dp))
                Text(stringResource(R.string.walking_distance, exit.walkingDistanceMeters), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        }
    }
}

private fun LandmarkCategory.toEmoji() = when (this) {
    LandmarkCategory.BUS -> "🚌"
    LandmarkCategory.HOSPITAL -> "🏥"
    LandmarkCategory.MARKET -> "🛒"
    LandmarkCategory.RAILWAY -> "🚂"
    LandmarkCategory.TEMPLE -> "🛕"
    LandmarkCategory.GENERAL -> "📍"
}
