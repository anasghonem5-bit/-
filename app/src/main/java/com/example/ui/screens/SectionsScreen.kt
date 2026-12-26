package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppDestination
import com.example.data.BottomTab
import com.example.ui.theme.GoldAccent

private data class SectionEntry(
    val id: String,
    val titleRes: Int,
    val descRes: Int,
    val icon: ImageVector,
    val tintGold: Boolean,
    val destination: AppDestination
)

@Composable
fun SectionsScreen(
    onNavigate: (AppDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val entries = listOf(
        SectionEntry(
            "quran",
            R.string.section_quran_title,
            R.string.section_quran_desc,
            Icons.AutoMirrored.Rounded.MenuBook,
            false,
            AppDestination.Quran
        ),
        SectionEntry(
            "adhkar",
            R.string.section_adhkar_title,
            R.string.section_adhkar_desc,
            Icons.Rounded.AutoAwesome,
            true,
            AppDestination.Adhkar
        ),
        SectionEntry(
            "tasbih",
            R.string.section_tasbih_title,
            R.string.section_tasbih_desc,
            Icons.Rounded.Fingerprint,
            false,
            AppDestination.Tab(BottomTab.TASBIH)
        ),
        SectionEntry(
            "prayers",
            R.string.section_prayer_title,
            R.string.section_prayer_desc,
            Icons.Rounded.Schedule,
            true,
            AppDestination.PrayerTimes
        ),
        SectionEntry(
            "duas",
            R.string.section_duas_title,
            R.string.section_duas_desc,
            Icons.Rounded.VolunteerActivism,
            false,
            AppDestination.Duas
        ),
        SectionEntry(
            "wird",
            R.string.section_wird_title,
            R.string.section_wird_desc,
            Icons.Rounded.BookmarkAdded,
            true,
            AppDestination.Wird
        ),
        SectionEntry(
            "tracker",
            R.string.section_tracker_title,
            R.string.section_tracker_desc,
            Icons.Rounded.TaskAlt,
            false,
            AppDestination.Tracker
        )
    )

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") {
                Column(modifier = Modifier.padding(bottom = 4.dp)) {
                    Text(
                        text = stringResource(R.string.sections_header),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.sections_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(entries, key = { it.id }) { entry ->
                val iconBg = if (entry.tintGold) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                }
                val iconColor: Color = if (entry.tintGold) GoldAccent else MaterialTheme.colorScheme.primary

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onNavigate(entry.destination) }
                        .testTag("section_card_${entry.id}"),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(iconBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = entry.icon,
                                contentDescription = stringResource(entry.titleRes),
                                tint = iconColor,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(entry.titleRes),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(entry.descRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item(key = "spacer") {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
