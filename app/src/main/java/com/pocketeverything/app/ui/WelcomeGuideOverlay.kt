package com.pocketeverything.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

data class OnboardingTargets(
    val searchField: Rect? = null,
    val modePill: Rect? = null,
    val scopePills: Rect? = null,
    val helpButton: Rect? = null
)

private data class GuideStep(
    val title: String,
    val body: String,
    val target: Rect?
)

/**
 * Translucent spotlight onboarding overlay highlighting core search, mode, scope, and syntax controls.
 */
@Composable
fun WelcomeGuideOverlay(
    targets: OnboardingTargets,
    onFinish: () -> Unit
) {
    var stepIndex by remember { mutableIntStateOf(0) }
    val steps = listOf(
        GuideStep(
            title = "Welcome to Pinpoint",
            body = "Search file names, directories, and TXT / MD / DOCX / PDF contents offline in milliseconds, including partial matches in Chinese text.",
            target = targets.searchField
        ),
        GuideStep(
            title = "Choose an access mode once; incremental updates run automatically",
            body = "Normal mode scans shared storage only. Shizuku can access /Android/data and /obb without root. Root mode can scan the entire device (noisy /data paths are skipped by default and can be included selectively). After the initial index is built, user directories are incrementally updated on app launch and device startup.",
            target = targets.modePill
        ),
        GuideStep(
            title = "Scope filters & instant previews",
            body = "Use the horizontal tabs to filter folders, files, or document formats. Tap a file or folder for an in-app preview, or long-press it to view details.",
            target = targets.scopePills
        ),
        GuideStep(
            title = "Advanced query syntax & shortcuts",
            body = "Tap the question-mark icon to view the query syntax guide (Boolean operators, wildcards, strict regular expressions, and attribute filters), with one-tap example searches.",
            target = targets.helpButton
        )
    )

    val current = steps[stepIndex]
    val density = LocalDensity.current
    val padPx = with(density) { 6.dp.toPx() }
    val radiusPx = with(density) { 14.dp.toPx() }
    val strokePx = with(density) { 2.dp.toPx() }
    val primaryColor = MaterialTheme.colorScheme.primary

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { /* Intercept background taps during guide */ }
            }
    ) {
        val maxHeightPx = with(density) { maxHeight.toPx() }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        ) {
            drawRect(Color.Black.copy(alpha = 0.68f))
            current.target?.let { rect ->
                val left = (rect.left - padPx).coerceAtLeast(0f)
                val top = (rect.top - padPx).coerceAtLeast(0f)
                val w = (rect.width + padPx * 2f)
                val h = (rect.height + padPx * 2f)
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(left, top),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                    blendMode = BlendMode.Clear
                )
                drawRoundRect(
                    color = primaryColor,
                    topLeft = Offset(left, top),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                    style = Stroke(width = strokePx)
                )
            }
        }

        val target = current.target
        val minTopPx = with(density) { 96.dp.toPx() }.roundToInt()
        val maxBottomTopPx = (maxHeightPx - with(density) { 260.dp.toPx() }).roundToInt().coerceAtLeast(minTopPx)
        val placeBelow = target == null || target.bottom < maxHeightPx * 0.55f
        val topOffsetPx = if (target == null) {
            (maxHeightPx * 0.34f).roundToInt().coerceIn(minTopPx, maxBottomTopPx)
        } else if (placeBelow) {
            (target.bottom + with(density) { 16.dp.toPx() }).roundToInt().coerceIn(minTopPx, maxBottomTopPx)
        } else {
            (target.top - with(density) { 220.dp.toPx() }).roundToInt().coerceIn(minTopPx, maxBottomTopPx)
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .offset { IntOffset(0, topOffsetPx) }
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = current.title,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                        steps.indices.forEach { idx ->
                            val activeDot = idx == stepIndex
                            Box(
                                modifier = Modifier
                                    .size(width = if (activeDot) 14.dp else 6.dp, height = 6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (activeDot) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outlineVariant
                                    )
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = current.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onFinish) {
                        Text("Skip")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (stepIndex > 0) {
                            TextButton(onClick = { stepIndex-- }) {
                                Text("Previous")
                            }
                        }
                        Button(
                            onClick = {
                                if (stepIndex < steps.lastIndex) {
                                    stepIndex++
                                } else {
                                    onFinish()
                                }
                            }
                        ) {
                            Text(if (stepIndex < steps.lastIndex) "Next" else "Get started")
                        }
                    }
                }
            }
        }
    }
}
