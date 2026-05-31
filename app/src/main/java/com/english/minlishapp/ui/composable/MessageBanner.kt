package com.english.minlishapp.ui.composable

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class BannerType {
    SUCCESS,
    ERROR,
    INFO
}

data class BannerState(
    val id: Int,
    val message: String,
    val type: BannerType
)

@Composable
fun MessageBanner(
    message: String,
    type: BannerType,
    modifier: Modifier = Modifier
) {
    val containerColor = when (type) {
        BannerType.SUCCESS -> MaterialTheme.colorScheme.primaryContainer
        BannerType.ERROR -> MaterialTheme.colorScheme.errorContainer
        BannerType.INFO -> MaterialTheme.colorScheme.secondaryContainer
    }
    val contentColor = when (type) {
        BannerType.SUCCESS -> MaterialTheme.colorScheme.onPrimaryContainer
        BannerType.ERROR -> MaterialTheme.colorScheme.onErrorContainer
        BannerType.INFO -> MaterialTheme.colorScheme.onSecondaryContainer
    }
    val icon = when (type) {
        BannerType.SUCCESS -> Icons.Default.CheckCircle
        BannerType.ERROR -> Icons.Default.Error
        BannerType.INFO -> Icons.Default.Info
    }

    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = MaterialTheme.shapes.medium,
        shadowElevation = 8.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = message,
                textAlign = TextAlign.Start,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f, fill = false)
            )
        }
    }
}
