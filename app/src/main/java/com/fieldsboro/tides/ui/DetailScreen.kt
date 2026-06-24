package com.fieldsboro.tides.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fieldsboro.tides.data.DayTides
import com.fieldsboro.tides.ui.theme.KayakTeal
import com.fieldsboro.tides.ui.theme.SandbarGold
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateTitleFormatter = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.US)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDetailScreen(
    day: DayTides?,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tide Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
        ) {
            if (day == null) {
                Text("No tide data available for this day.")
                return@Column
            }

            Text(
                text = day.date.format(dateTitleFormatter),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(16.dp))

            if (day.isYakDay) {
                YakCard(day)
                Spacer(Modifier.height(12.dp))
            }

            if (day.isSandbarDay) {
                SandbarCard(day)
            }

            if (!day.isYakDay && !day.isSandbarDay) {
                Text("This isn't a yak day or a sandbar day.")
            }
        }
    }
}

@Composable
private fun YakCard(day: DayTides) {
    DetailCard(accent = KayakTeal, title = "Yak day") {
        DetailRow(
            label = "High tide",
            value = day.yakHighTide?.toDisplayTime() ?: "—",
        )
    }
}

@Composable
private fun SandbarCard(day: DayTides) {
    DetailCard(accent = SandbarGold, title = "Sandbar day") {
        DetailRow(
            label = "Sandbar open",
            value = day.sandbarOpen?.toDisplayTime() ?: "—",
            caption = "2 hours before low tide",
        )
        Spacer(Modifier.height(10.dp))
        DetailRow(
            label = "Low tide",
            value = day.sandbarLowTide?.toDisplayTime() ?: "—",
        )
    }
}

@Composable
private fun DetailCard(
    accent: Color,
    title: String,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = accent,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    caption: String? = null,
) {
    Column(Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
        )
        if (caption != null) {
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
