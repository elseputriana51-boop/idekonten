package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ContentStage
import com.example.data.model.CreatorProductionSteps
import com.example.data.model.PlatformCategory
import com.example.ui.theme.LocalCreatorColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun platformIcon(platform: PlatformCategory): ImageVector = when (platform) {
    PlatformCategory.INSTAGRAM -> Icons.Rounded.CameraAlt
    PlatformCategory.WHATSAPP -> Icons.Rounded.ChatBubbleOutline
    PlatformCategory.THREADS -> Icons.Rounded.AlternateEmail
}

fun stageIcon(stage: ContentStage): ImageVector = when (stage) {
    ContentStage.IDEA -> Icons.Rounded.Lightbulb
    ContentStage.DRAFTING -> Icons.Rounded.EditNote
    ContentStage.READY -> Icons.Rounded.CheckCircle
    ContentStage.PUBLISHED -> Icons.Rounded.RocketLaunch
}

@Composable
fun PlatformBadge(
    platform: PlatformCategory,
    format: String? = null,
    modifier: Modifier = Modifier
) {
    val creatorColors = LocalCreatorColors.current
    val accent = creatorColors.accentFor(platform)
    val container = creatorColors.containerFor(platform)

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = container,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = platformIcon(platform),
                contentDescription = platform.label,
                tint = accent,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = if (!format.isNullOrBlank()) "${platform.label} • $format" else platform.label,
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun StagePill(
    stage: ContentStage,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val creatorColors = LocalCreatorColors.current
    val color = creatorColors.colorFor(stage)

    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(50),
            color = color.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
        ) {
            StagePillContent(stage = stage, color = color)
        }
    } else {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(50),
            color = color.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
        ) {
            StagePillContent(stage = stage, color = color)
        }
    }
}

@Composable
private fun StagePillContent(stage: ContentStage, color: Color) {
    Row(
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = stageIcon(stage),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = stage.label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun ChecklistCounterPill(
    checklistMask: Int,
    modifier: Modifier = Modifier
) {
    val completed = CreatorProductionSteps.count { (checklistMask and it.bit) != 0 }
    val total = CreatorProductionSteps.size
    val allDone = completed == total
    val bgColor = if (allDone) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val textColor = if (allDone) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = bgColor
    ) {
        Box(modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)) {
            Text(
                text = "$completed/$total langkah",
                style = MaterialTheme.typography.labelSmall,
                color = textColor
            )
        }
    }
}

fun formatScheduleDateIndonesian(millis: Long, timeLabel: String = ""): String {
    val locale = Locale.forLanguageTag("id-ID")
    val targetCal = Calendar.getInstance().apply { timeInMillis = millis }
    val todayCal = Calendar.getInstance()
    val tomorrowCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }

    val datePart = when {
        isSameDay(targetCal, todayCal) -> "Hari ini"
        isSameDay(targetCal, tomorrowCal) -> "Besok"
        else -> SimpleDateFormat("EEE, d MMM", locale).format(Date(millis))
    }

    return if (timeLabel.isNotBlank()) "$datePart • $timeLabel" else datePart
}

fun isSameDay(a: Calendar, b: Calendar): Boolean {
    return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
        a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
}

fun startOfTodayMillis(): Long {
    return Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}
