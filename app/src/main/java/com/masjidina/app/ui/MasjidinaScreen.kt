package com.masjidina.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.masjidina.app.data.MadhabOption
import com.masjidina.app.data.PrayerSettings
import com.masjidina.app.data.SoundMode
import com.masjidina.app.domain.PrayerRow

@Composable
fun MasjidinaScreen(
    settings: PrayerSettings,
    rows: List<PrayerRow>,
    statusText: String,
    isTv: Boolean,
    onRequestGps: () -> Unit,
    onToggleOnlineSync: (Boolean) -> Unit,
    onToggleMadhab: () -> Unit,
    onAdjustOffset: (String, Int) -> Unit,
    onToggleSound: (String, SoundMode) -> Unit
) {
    val outerPad = if (isTv) 32.dp else 16.dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(outerPad),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "مسجدنا — ${settings.cityName}",
            style = if (isTv) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.headlineSmall
        )
        Text(
            text = "المنطقة: ${settings.zoneId} | الوضع: $statusText",
            style = MaterialTheme.typography.bodyMedium
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = onRequestGps) { Text("تحديث GPS") }
            OutlinedButton(onClick = onToggleMadhab) {
                Text(if (settings.madhab == MadhabOption.SHAFI) "المذهب: شافعي/مالكي" else "المذهب: حنفي")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("نت", modifier = Modifier.padding(end = 4.dp))
                Switch(checked = settings.onlineSyncEnabled, onCheckedChange = onToggleOnlineSync)
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(rows, key = { it.key }) { row ->
                val offset = settings.offsets[row.key] ?: 0
                val sound = settings.soundModes[row.key]
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(if (isTv) 20.dp else 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(row.labelAr, style = MaterialTheme.typography.titleMedium)
                            Text("فرق: ${if (offset >= 0) "+$offset" else "$offset"} د", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(row.timeText, style = MaterialTheme.typography.headlineMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = { onAdjustOffset(row.key, -1) }) { Text("-") }
                            OutlinedButton(onClick = { onAdjustOffset(row.key, 1) }) { Text("+") }
                            if (sound != null) {
                                Button(onClick = { onToggleSound(row.key, sound) }) {
                                    Text(if (sound == SoundMode.ALOUD) "جهر" else "صمت")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
