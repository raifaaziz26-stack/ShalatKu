package com.example.shalatku

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    uiState: SalatKuUiState,
    onLoad: () -> Unit = {},
    onLoadWithError: () -> Unit = {},
    onCancel: () -> Unit = {},
    selectedDay: Int = 0,
    onSelectDay: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier.padding(16.dp)) {
        Text("Shalatku", style = MaterialTheme.typography.headlineMedium)
        Text("Today's prayer times", style = MaterialTheme.typography.bodyMedium)

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = onLoad) { Text("Load") }
            Button(onClick = onLoadWithError) { Text("Load (fail)") }
            Button(onClick = onCancel) { Text("Cancel") }
        }

        Spacer(Modifier.height(16.dp))

        if (uiState.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(16.dp))
        }

        uiState.errorMessage?.let { msg ->
            Text(
                "Error: $msg",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(8.dp))
        }

        uiState.reminder?.let { r ->
            Text(r, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(8.dp))
        }

        uiState.qiblaDirection?.let { qibla ->
            Text("Qibla Direction: $qibla°", style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(8.dp))
        }

        uiState.prayers.forEach { prayer -> PrayerCard(prayer) }
    }
}

@Composable
fun PrayerCard(prayer: Prayer) {
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(prayer.name, style = MaterialTheme.typography.titleMedium)
            Text(prayer.time, style = MaterialTheme.typography.titleMedium)
        }
    }
}
