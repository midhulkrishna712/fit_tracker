package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityEntry
import com.example.ui.theme.CampusBorder
import com.example.ui.theme.CampusDeepGreen
import com.example.ui.theme.CampusGreenMuted
import com.example.ui.theme.CampusSurface
import com.example.ui.theme.CampusSurfaceMuted

@Composable
fun ActivityEntryRow(
    entry: ActivityEntry,
    onDelete: (ActivityEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val typeLabel = stringResource(entry.type.labelRes)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("entry_row_${entry.type.name.lowercase()}_${entry.minutes}"),
        shape = RoundedCornerShape(16.dp),
        color = CampusSurface,
        border = BorderStroke(1.dp, CampusBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CampusSurfaceMuted),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = entry.type.icon,
                    contentDescription = null,
                    tint = CampusDeepGreen,
                    modifier = Modifier.size(22.dp),
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = typeLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = CampusDeepGreen,
                )
                Text(
                    text = stringResource(R.string.today_active_minutes_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = CampusGreenMuted,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "${entry.minutes}",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = CampusDeepGreen,
                )
                Text(
                    text = " ${stringResource(R.string.today_minutes_unit)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = CampusGreenMuted,
                )
            }

            IconButton(
                onClick = { onDelete(entry) },
                modifier = Modifier.testTag("delete_entry_${entry.type.name.lowercase()}_${entry.minutes}"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_delete_entry, typeLabel, entry.minutes),
                    tint = CampusGreenMuted,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}
