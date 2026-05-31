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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.english.minlishapp.data.network.RetrofitClient
import com.english.minlishapp.data.model.DashboardStats
import com.english.minlishapp.data.model.DailyActivity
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

                        // Badges row: placed below stats and above the daily activity chart
                        BadgesRow(stats = state.stats)

                        Text(
                            text = "Hoạt động hàng ngày (Số từ đã ôn)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )

                        BarChartComponent(
                            weekData = state.dailyActivity,
                            weeksAgo = weeksAgo,
                            onWeeksAgoChange = { weeksAgo = it }
                        )

                        Text(
                            text = "Mức độ bao phủ bộ từ",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        CoverageChartComponent(state.stats)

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
    weekData: List<DailyActivity>,
    weeksAgo: Int,
    onWeeksAgoChange: (Int) -> Unit
) {
    val activeData = weekData
    val barColor = MaterialTheme.colorScheme.primary
    val textColor = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()

    val dateLabel = remember(weeksAgo) {
        val calendar = Calendar.getInstance()
        calendar.firstDayOfWeek = Calendar.SUNDAY

        calendar.add(Calendar.WEEK_OF_YEAR, -weeksAgo)
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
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
private fun CoverageChartComponent(stats: DashboardStats) {
    val learnedColor = MaterialTheme.colorScheme.primary
    val remainingColor = MaterialTheme.colorScheme.surfaceVariant
    val totalWords = stats.totalWords.coerceAtLeast(0)
    val learnedWords = stats.wordsLearned.coerceIn(0, totalWords.coerceAtLeast(stats.wordsLearned))
    val remainingWords = (totalWords - learnedWords).coerceAtLeast(0)
    val learnedRatio = if (totalWords > 0) learnedWords / totalWords.toFloat() else 0f

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(140.dp)) {
                    val strokeWidth = 18.dp.toPx()
                    val remainingSweep = 360f
                    val learnedSweep = learnedRatio * remainingSweep

                    drawArc(
                        color = remainingColor,
                        startAngle = -90f,
                        sweepAngle = remainingSweep,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    if (learnedSweep > 0f) {
                        drawArc(
                            color = learnedColor,
                            startAngle = -90f,
                            sweepAngle = learnedSweep,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (totalWords > 0) "${stats.wordsLearned}/${stats.totalWords}" else "0/0",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (totalWords > 0) "Đã học ${((learnedRatio * 100).toInt())}%" else "Chưa có từ nào",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                CoverageLegend(color = learnedColor, label = "Đã học", value = learnedWords)
                CoverageLegend(color = remainingColor, label = "Chưa học", value = remainingWords)
            }
        }
    }
}

@Composable
private fun CoverageLegend(color: Color, label: String, value: Int) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, shape = MaterialTheme.shapes.small)
        )
        Column {
            Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value.toString(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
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

@Composable
private fun BadgesRow(stats: com.english.minlishapp.data.model.DashboardStats) {
    val badges = stats.badges
    if (badges.isEmpty()) return

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Huy hiệu",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                badges.forEach { id ->
                val imageUrl = if (id.startsWith("http")) id else "${RetrofitClient.BASE_URL}badges/$id.png"
                Card(
                    modifier = Modifier.padding(end = 8.dp),
                    shape = MaterialTheme.shapes.small,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = id,
                        modifier = Modifier.size(48.dp).padding(6.dp)
                    )
                }
            }
        }
    }
}