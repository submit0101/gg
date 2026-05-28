package com.example.project_512.presentation.report.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import kotlin.math.ceil

private val ChartColors = listOf(
    Color(0xFFEF5350),
    Color(0xFF42A5F5),
    Color(0xFF66BB6A),
    Color(0xFFFFA726),
    Color(0xFFAB47BC)
)

fun shareChartAsImage(context: Context, title: String, data: List<Pair<String, Float>>) {
    val bitmap = createPieChartBitmap(title, data)
    val uri = saveBitmapToCache(context, bitmap)
    if (uri != null) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Экспорт диаграммы"))
    }
}

private fun createPieChartBitmap(title: String, data: List<Pair<String, Float>>): Bitmap {
    val height = 800
    val legendPaint = Paint().apply {
        color = android.graphics.Color.BLACK
        textSize = 34f
        isAntiAlias = true
        textAlign = Paint.Align.LEFT
    }
    var maxTextWidth = 0f
    data.forEach { item ->
        val text = "${item.first} (${ceil(item.second).toInt()}%)"
        val w = legendPaint.measureText(text)
        if (w > maxTextWidth) maxTextWidth = w
    }

    val chartLeftArea = 650
    val totalWidth = (chartLeftArea + maxTextWidth + 100).toInt()

    val bitmap = Bitmap.createBitmap(totalWidth, height, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    canvas.drawColor(android.graphics.Color.WHITE)
    val textPaint = Paint().apply {
        color = android.graphics.Color.BLACK
        textSize = 46f
        isAntiAlias = true
        textAlign = Paint.Align.CENTER
    }

    val arcPaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 70f
        isAntiAlias = true
    }

    val fillPaint = Paint().apply {
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    canvas.drawText(title, totalWidth / 2f, 80f, textPaint)
    val centerX = 350f
    val centerY = 420f
    val radius = 180f
    val rect = RectF(centerX - radius, centerY - radius, centerX + radius, centerY + radius)

    var startAngle = -90f
    val total = data.sumOf { it.second.toDouble() }.toFloat()

    data.forEachIndexed { index, item ->
        val sweepAngle = if (total > 0) (item.second / total) * 360f else 0f
        val colorCompose = ChartColors.getOrElse(index) { Color.Gray }

        arcPaint.color = colorCompose.toArgb()

        canvas.drawArc(rect, startAngle, sweepAngle, false, arcPaint)
        startAngle += sweepAngle
    }

    val legendX = 650f
    var legendY = 320f
    val circleRadius = 18f

    data.forEachIndexed { index, item ->
        val colorCompose = ChartColors.getOrElse(index) { Color.Gray }
        fillPaint.color = colorCompose.toArgb()

        canvas.drawCircle(legendX, legendY - 12f, circleRadius, fillPaint)
        canvas.drawText("${item.first} (${ceil(item.second).toInt()}%)", legendX + 40f, legendY, legendPaint)

        legendY += 60f
    }
    textPaint.textSize = 24f
    textPaint.color = android.graphics.Color.GRAY
    canvas.drawText("Auditorium", totalWidth / 2f, height - 30f, textPaint)

    return bitmap
}

private fun saveBitmapToCache(context: Context, bitmap: Bitmap): Uri? {
    return try {
        val imagesFolder = File(context.cacheDir, "images")
        if (!imagesFolder.exists()) imagesFolder.mkdirs()
        val file = File(imagesFolder, "chart_export.png")

        val stream = FileOutputStream(file)
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        stream.flush()
        stream.close()
        FileProvider.getUriForFile(
            context,
            "com.example.project_512.provider",
            file
        )
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

@Composable
fun ExpandablePieChartCard(
    title: String,
    data: List<Pair<String, Float>>,
    onExport: () -> Unit
) {
    var expanded by remember { mutableStateOf(true) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {

        Column(
            modifier = Modifier
                .padding(16.dp)
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row {
                    IconButton(onClick = onExport) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Экспорт PNG",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { expanded = !expanded }) {
                        Icon(
                            imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = if (expanded) "Свернуть" else "Развернуть",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (expanded) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(modifier = Modifier.height(16.dp))
                    PieChartContent(data = data)
                }
            }
        }
    }
}

@Composable
fun PieChartContent(data: List<Pair<String, Float>>) {
    val total = data.sumOf { it.second.toDouble() }.toFloat()

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(150.dp)) {
                var startAngle = -90f
                val strokeWidth = 30.dp.toPx()
                val diameter = size.minDimension - strokeWidth
                val topLeftOffset = strokeWidth / 2

                data.forEachIndexed { index, item ->
                    val sweepAngle = if (total > 0) (item.second / total) * 360f else 0f
                    val color = ChartColors.getOrElse(index) { Color.Gray }

                    drawArc(
                        color = color,
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        style = Stroke(width = strokeWidth),
                        size = Size(diameter, diameter),
                        topLeft = Offset(topLeftOffset, topLeftOffset)
                    )
                    startAngle += sweepAngle
                }
            }
            Text(
                text = "Топ 5",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            data.forEachIndexed { index, item ->
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(12.dp)
                            .background(ChartColors.getOrElse(index) { Color.Gray }, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "${item.first} (${ceil(item.second).toInt()}%)",
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}