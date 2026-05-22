package com.nammametro.sahaya.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nammametro.sahaya.R
import com.nammametro.sahaya.core.theme.*
import com.nammametro.sahaya.core.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings)) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MetroPrimary, titleContentColor = MetroOnPrimary, navigationIconContentColor = MetroOnPrimary)
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Language, null, tint = MetroPrimary)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.language), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = state.language == AppLanguage.KANNADA,
                            onClick = { viewModel.setLanguage(AppLanguage.KANNADA) },
                            label = { Text("ಕನ್ನಡ") },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = state.language == AppLanguage.ENGLISH,
                            onClick = { viewModel.setLanguage(AppLanguage.ENGLISH) },
                            label = { Text("English") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FormatSize, null, tint = MetroPrimary)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.font_size), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = state.fontSize == FontSize.NORMAL, onClick = { viewModel.setFontSize(FontSize.NORMAL) }, label = { Text(stringResource(R.string.font_normal)) }, modifier = Modifier.fillMaxWidth())
                        FilterChip(selected = state.fontSize == FontSize.LARGE, onClick = { viewModel.setFontSize(FontSize.LARGE) }, label = { Text(stringResource(R.string.font_large)) }, modifier = Modifier.fillMaxWidth())
                        FilterChip(selected = state.fontSize == FontSize.EXTRA_LARGE, onClick = { viewModel.setFontSize(FontSize.EXTRA_LARGE) }, label = { Text(stringResource(R.string.font_extra_large)) }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MetroBackground)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.version), style = MaterialTheme.typography.bodyMedium)
                    Text(stringResource(R.string.tagline), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            }
        }
    }
}
