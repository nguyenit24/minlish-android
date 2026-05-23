package com.english.minlishapp.ui.progress

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.english.minlishapp.data.repository.ProgressRepository
import com.english.minlishapp.ui.theme.MinLishAppTheme

@Composable
fun ProgressDashboardScreen(
    viewModel: ProgressViewModel,
    onBackToMain: () -> Unit
) {
    val progressState by viewModel.progressState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadProgressData()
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
                        BarChartComponent(state.dailyActivity)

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
private fun BarChartComponent(currentWeekData: List<DailyActivity>) {
    val repository = remember { ProgressRepository() }
    var selectedTab by remember { mutableStateOf(0) }

    val activeData = if (selectedTab == 0) {
        currentWeekData
    } else {
        repository.getMockPreviousWeeklyActivity()
    }

    val barColor = MaterialTheme.colorScheme.primary
    val textColor = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TabRow(
            selectedTabIndex = selectedTab,
            modifier = Modifier.fillMaxWidth(),
            containerColor = Color.Transparent
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Tuần này", fontSize = 13.sp) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Tuần trước", fontSize = 13.sp) }
            )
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
                    val maxWords = activeData.maxOf { it.wordsCount }.toFloat().coerceAtLeast(1f)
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
    val mockRepo = remember { ProgressRepository() }
    val mockViewModel = remember {
        ProgressViewModel(mockRepo).apply {
            loadProgressData()
        }
    }
    MinLishAppTheme {
        ProgressDashboardScreen(
            viewModel = mockViewModel,
            onBackToMain = {}
        )
    }
}