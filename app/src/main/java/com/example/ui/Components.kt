package com.example.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

// Theme Specific Palette Custom Colors
val SpaceDarkBg = Color(0xFF070B14)
val SurfaceDarkCard = Color(0xFF101625)
val CyberTeal = Color(0xFF00F2FE)
val CobaltBlue = Color(0xFF004BFB)
val LaserViolet = Color(0xFF9D4EDD)
val GlowGreen = Color(0xFF2EC4B6)
val GrayMuted = Color(0xFF6B7280)

@Composable
fun KylrixBackgroundGradient(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SpaceDarkBg)
            .drawBehind {
                // Dual custom soft radial glow gradients representing a stellar digital reactor core
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(CobaltBlue.copy(alpha = 0.15f), Color.Transparent),
                        center = Offset(size.width * 0.1f, size.height * 0.2f),
                        radius = size.width * 0.8f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(LaserViolet.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(size.width * 0.9f, size.height * 0.8f),
                        radius = size.width * 0.9f
                    )
                )
            },
        content = content
    )
}

@Composable
fun RadarDiagnosticScanSpec(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "RadarSweep")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "angleProgress"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp)
            .padding(8.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceDarkCard.copy(alpha = 0.5f))
            .border(1.dp, CyberTeal.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            val center = Offset(size.width / 2, size.height / 2)
            val radius = size.height.coerceAtMost(size.width) / 2

            // Draw concentric background coordinate rings
            drawCircle(
                color = CyberTeal.copy(alpha = 0.1f),
                radius = radius,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = CyberTeal.copy(alpha = 0.07f),
                radius = radius * 0.66f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = CyberTeal.copy(alpha = 0.05f),
                radius = radius * 0.33f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )

            // Draw coordinate axis crosshairs
            drawLine(
                color = CyberTeal.copy(alpha = 0.15f),
                start = Offset(center.x - radius, center.y),
                end = Offset(center.x + radius, center.y),
                strokeWidth = 1f
            )
            drawLine(
                color = CyberTeal.copy(alpha = 0.15f),
                start = Offset(center.x, center.y - radius),
                end = Offset(center.x, center.y + radius),
                strokeWidth = 1f
            )

            // Draw rotating radar active sweep line
            val rads = Math.toRadians(angle.toDouble())
            val endX = center.x + radius * cos(rads).toFloat()
            val endY = center.y + radius * sin(rads).toFloat()

            // Sweep visual gradient tail
            drawArc(
                brush = Brush.sweepGradient(
                    center = center,
                    colors = listOf(CyberTeal.copy(alpha = 0.35f), Color.Transparent),
                ),
                startAngle = angle - 45f,
                sweepAngle = 45f,
                useCenter = true
            )

            drawLine(
                color = CyberTeal,
                start = center,
                end = Offset(endX, endY),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Draw glowing tech dots at coordinate points
            drawCircle(
                color = LaserViolet,
                radius = 3.dp.toPx(),
                center = Offset(center.x + radius * 0.5f, center.y + radius * 0.3f)
            )
            drawCircle(
                color = GlowGreen,
                radius = 4.dp.toPx(),
                center = Offset(center.x - radius * 0.4f, center.y - radius * 0.2f)
            )
        }
    }
}

@Composable
fun SystemHeapIndicator(
    utilizedMb: Long,
    totalMb: Long,
    modifier: Modifier = Modifier
) {
    val usagePercent = if (totalMb > 0) (utilizedMb.toFloat() / totalMb.toFloat()).coerceIn(0f, 1f) else 0f
    
    val animatedUsage by animateFloatAsState(
        targetValue = usagePercent,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "HeapProgress"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceDarkCard)
            .border(1.dp, CobaltBlue.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "HEARTBEAT PAYLOAD ENGINE",
                    color = CyberTeal,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.2.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Active JVM Sandbox Heap",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = "${(animatedUsage * 100).toInt()}%",
                color = CyberTeal,
                fontSize = 18.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Progress bar container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(SpaceDarkBg)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedUsage)
                    .clip(RoundedCornerShape(5.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(CobaltBlue, CyberTeal)
                        )
                    )
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Used: ${utilizedMb} MB",
                color = GrayMuted,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = "Max Limit: ${totalMb} MB",
                color = GrayMuted,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
fun DeveloperConsoleShell(
    outputLines: List<String>,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    // Automatically scrolls down when outputs update
    LaunchedEffect(outputLines.size) {
        if (outputLines.isNotEmpty()) {
            listState.animateScrollToItem(outputLines.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black)
            .border(1.dp, GrayMuted.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        // Output title bar
        Row(
            modifier = Modifier.padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.Red)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.Yellow)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.Green)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "dev-shell://com.example.kylrix",
                color = GrayMuted,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium
            )
        }

        Box(modifier = Modifier.weight(1f)) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(outputLines) { line ->
                    val color = when {
                        line.startsWith("[CMD]") -> CyberTeal
                        line.startsWith("[ERR]") -> Color.Red
                        line.startsWith("[RES]") -> GlowGreen
                        else -> Color.White.copy(alpha = 0.85f)
                    }
                    Text(
                        text = line,
                        color = color,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}
