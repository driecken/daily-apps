package com.rieckenlabs.dailyscripture.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.rieckenlabs.dailyscripture.domain.QuickstartGuide
import com.rieckenlabs.dailyscripture.domain.QuickstartIcon
import com.rieckenlabs.dailyscripture.domain.QuickstartStep
import com.rieckenlabs.dailyscripture.ui.theme.Muted
import kotlin.math.absoluteValue
import kotlinx.coroutines.launch

@Composable
fun QuickstartGuideScreen(
    reduceMotion: Boolean,
    onFinished: () -> Unit,
) {
    val steps = QuickstartGuide.steps
    val pagerState = rememberPagerState(pageCount = { steps.size })
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val page = pagerState.currentPage
    val last = QuickstartGuide.isLastStep(page)

    fun tick() {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun finish() {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        onFinished()
    }

    fun goTo(target: Int) {
        tick()
        scope.launch {
            if (reduceMotion) pagerState.scrollToPage(target) else pagerState.animateScrollToPage(target)
        }
    }

    BackHandler {
        if (page > 0) goTo(page - 1) else finish()
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Quickstart Guide", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Step ${page + 1} of ${steps.size}",
                    color = Muted,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            TextButton(onClick = { finish() }) {
                Text("Skip")
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            userScrollEnabled = true,
        ) { index ->
            val pageOffset = (
                (pagerState.currentPage - index) + pagerState.currentPageOffsetFraction
                ).absoluteValue
            QuickstartPage(
                step = steps[index],
                reduceMotion = reduceMotion,
                pageOffset = pageOffset,
            )
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            steps.indices.forEach { index ->
                val selected = index == page
                val width = animateDpAsState(
                    targetValue = if (selected) 22.dp else 8.dp,
                    animationSpec = tween(if (reduceMotion) 0 else 220),
                    label = "dot-$index",
                )
                Box(
                    Modifier
                        .padding(horizontal = 4.dp)
                        .height(8.dp)
                        .width(width.value)
                        .clip(CircleShape)
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                        )
                        .semantics { contentDescription = "Step ${index + 1}" },
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (page > 0) {
                TextButton(
                    onClick = { goTo(page - 1) },
                    modifier = Modifier.weight(1f),
                ) { Text("Back") }
            } else {
                Spacer(Modifier.weight(1f))
            }
            Button(
                onClick = {
                    if (last) finish() else goTo(page + 1)
                },
                modifier = Modifier.weight(1f),
            ) {
                Text(QuickstartGuide.primaryActionLabel(page))
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun QuickstartPage(
    step: QuickstartStep,
    reduceMotion: Boolean,
    pageOffset: Float,
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(vertical = 12.dp)
            .graphicsLayer {
                if (!reduceMotion) {
                    val clamped = pageOffset.coerceIn(0f, 1f)
                    alpha = lerp(1f, 0.55f, clamped)
                    val scale = lerp(1f, 0.96f, clamped)
                    scaleX = scale
                    scaleY = scale
                }
            },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = step.icon.imageVector(),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(44.dp),
                )
            }
            Spacer(Modifier.height(28.dp))
            Text(
                step.title,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                step.body,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(20.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    step.hint,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    color = Muted,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
            }
        }
}

private fun QuickstartIcon.imageVector(): ImageVector = when (this) {
    QuickstartIcon.TODAY -> Icons.Filled.WbSunny
    QuickstartIcon.SAVED -> Icons.Filled.Favorite
    QuickstartIcon.REMINDER -> Icons.Filled.Notifications
    QuickstartIcon.OFFLINE -> Icons.Filled.CloudOff
}
