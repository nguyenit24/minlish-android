package com.english.minlishapp.ui.progress

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.english.minlishapp.data.model.DashboardStats
import com.english.minlishapp.data.model.DailyActivity
import com.english.minlishapp.data.model.RetentionPoint
import com.english.minlishapp.ui.theme.MinLishAppTheme
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ProgressDashboardScreen(
    viewModel: ProgressViewModel,
    authToken: String,
    onBackToMain: () -> Unit
) {
    val progressState by viewModel.progressState.collectAsState()
    var weeksAgo by remember { mutableStateOf(0) }

    LaunchedEffect(authToken, weeksAgo) {
        viewModel.loadProgressData(authToken, weeksAgo)
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Báo Cáo Tiến Độ Học",
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (val state = progressState) {
                is ProgressState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is ProgressState.Error -> {
                    Text(
                        text = state.errorMsg,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                is ProgressState.Success -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        StatsGrid(state.stats)

                        Text(
                            text = "Hoạt động hàng ngày (Số từ đã ôn)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )

                        BarChartComponent(
                            currentWeekData = state.dailyActivity,
                            previousWeekData = state.previousWeekActivity,
                            weeksAgo = weeksAgo,
                            onWeeksAgoChange = { weeksAgo = it }
                        )

                        Text(
                            text = "Tỷ lệ giữ chân từ vựng",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        LineChartComponent(state.retentionRate)

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = onBackToMain,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Quay lại Màn hình chính")
                        }
                    }
                }
                else -> Unit
            }
        }
    }
}

@Composable
private fun StatsGrid(stats: DashboardStats) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MiniStatCard("Từ đã học", "${stats.wordsLearned} từ", Modifier.weight(1f))
            MiniStatCard("Chuỗi ngày (Streak)", "${stats.currentStreak} ngày", Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MiniStatCard("Độ chính xác", "${stats.accuracyPercentage}%", Modifier.weight(1f))
            MiniStatCard("Trình độ ước lượng", stats.estimatedLevel, Modifier.weight(1f))
        }
    }
}

@Composable
private fun MiniStatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun BarChartComponent(
    currentWeekData: List<DailyActivity>,
    previousWeekData: List<DailyActivity>,
    weeksAgo: Int,
    onWeeksAgoChange: (Int) -> Unit
) {
    val activeData = if (weeksAgo == 0) currentWeekData else previousWeekData
    val barColor = MaterialTheme.colorScheme.primary
    val textColor = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()

    val dateLabel = remember(weeksAgo) {
        val calendar = Calendar.getInstance()
        calendar.firstDayOfWeek = Calendar.MONDAY

        calendar.add(Calendar.WEEK_OF_YEAR, -weeksAgo)
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        val startOfWeek = calendar.time

        calendar.add(Calendar.DAY_OF_WEEK, 6)
        val endOfWeek = calendar.time

        val sdf = SimpleDateFormat("dd/MM", Locale.getDefault())
        if (weeksAgo == 0) {
            "Tuần này (${sdf.format(startOfWeek)} - ${sdf.format(endOfWeek)})"
        } else {
            "${weeksAgo} tuần trước (${sdf.format(startOfWeek)} - ${sdf.format(endOfWeek)})"
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { onWeeksAgoChange(weeksAgo + 1) }) {
                Icon(imageVector = Icons.Default.KeyboardArrowLeft, contentDescription = null)
            }

            Text(
                text = dateLabel,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                fontSize = 14.sp
            )

            IconButton(
                onClick = { if (weeksAgo > 0) onWeeksAgoChange(weeksAgo - 1) },
                enabled = weeksAgo > 0
            ) {
                Icon(imageVector = Icons.Default.KeyboardArrowRight, contentDescription = null)
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Box(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 20.dp, bottom = 20.dp)
                ) {
                    val maxWords = activeData.maxOfOrNull { it.wordsCount }?.toFloat()?.coerceAtLeast(1f) ?: 1f
                    val spacing = 20.dp.toPx()
                    val barWidth = (size.width - (spacing * (activeData.size - 1))) / activeData.size

                    activeData.forEachIndexed { index, item ->
                        val left = index * (barWidth + spacing)
                        val barHeight = (item.wordsCount / maxWords) * size.height
                        val top = size.height - barHeight

                        drawRect(
                            color = barColor,
                            topLeft = Offset(left, top),
                            size = Size(barWidth, barHeight)
                        )

                        drawContext.canvas.nativeCanvas.drawText(
                            item.wordsCount.toString(),
                            left + barWidth / 2,
                            top - 6.dp.toPx(),
                            Paint().apply {
                                color = textColor
                                textSize = 11.sp.toPx()
                                textAlign = Paint.Align.CENTER
                                isAntiAlias = true
                            }
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    activeData.forEach { Text(it.dayOfWeek, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
            }
        }
    }
}

@Composable
private fun LineChartComponent(data: List<RetentionPoint>) {
    val lineColor = MaterialTheme.colorScheme.secondary
    Card(
        modifier = Modifier.fillMaxWidth().height(160.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Canvas(modifier = Modifier.fillMaxSize().padding(bottom = 20.dp, start = 10.dp, end = 10.dp)) {
                val spacing = size.width / (data.size - 1)
                var previousOffset: Offset? = null

                data.forEachIndexed { index, item ->
                    val x = index * spacing
                    val y = size.height - (item.ratePercentage / 100f * size.height)
                    val currentOffset = Offset(x, y)

                    drawCircle(color = lineColor, radius = 4.dp.toPx(), center = currentOffset)
                    previousOffset?.let { drawLine(color = lineColor, start = it, end = currentOffset, strokeWidth = 2.dp.toPx()) }
                    previousOffset = currentOffset
                }
            }
            Row(modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter), horizontalArrangement = Arrangement.SpaceBetween) {
                data.forEach { Text(it.label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ProgressDashboardPreview() {
    MinLishAppTheme {
        Box(modifier = Modifier.fillMaxSize())
    }
}