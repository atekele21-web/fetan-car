package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.localization.AppStrings
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SunOrange
import com.example.viewmodel.BottomTab

private data class NavTabSpec(
    val tab: BottomTab,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector,
    val tag: String,
)

@Composable
fun LiquidGlassBottomBar(
    activeTab: BottomTab,
    strings: AppStrings,
    ticketBadgeCount: Int,
    onSelectTab: (BottomTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = listOf(
        NavTabSpec(BottomTab.HOME, strings.tabHome, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
        NavTabSpec(BottomTab.MY_TICKETS, strings.tabMyTickets, Icons.Rounded.ConfirmationNumber, Icons.Outlined.ConfirmationNumber, "nav_my_tickets"),
        NavTabSpec(BottomTab.DRAWS, strings.tabDraws, Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_draws"),
        NavTabSpec(BottomTab.PROFILE, strings.tabProfile, Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile"),
    )

    var barWidthPx by remember { mutableFloatStateOf(0f) }
    var dragSpotX by remember { mutableStateOf<Float?>(null) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .height(68.dp)
                .shadow(20.dp, RoundedCornerShape(34.dp), ambientColor = CobaltBlue.copy(alpha = 0.22f), spotColor = CobaltBlue.copy(alpha = 0.20f))
                .clip(RoundedCornerShape(34.dp))
                .background(Brush.verticalGradient(colors = listOf(Color(0xF6FFFFFF), GlassWhite, Color(0xE0F2F6FF))))
                .border(1.25.dp, Brush.verticalGradient(colors = listOf(GlassBorder, CobaltBlue.copy(alpha = 0.14f))), RoundedCornerShape(34.dp))
                .onSizeChanged { barWidthPx = it.width.toFloat() }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset -> dragSpotX = offset.x },
                        onDragEnd = {
                            val x = dragSpotX
                            if (x != null && barWidthPx > 0f) {
                                val index = ((x / barWidthPx) * tabs.size).toInt().coerceIn(0, tabs.lastIndex)
                                onSelectTab(tabs[index].tab)
                            }
                            dragSpotX = null
                        },
                        onDragCancel = { dragSpotX = null },
                        onHorizontalDrag = { change, _ ->
                            dragSpotX = change.position.x.coerceIn(0f, barWidthPx.coerceAtLeast(1f))
                        },
                    )
                },
        ) {
            val slotWidth = maxWidth / tabs.size
            val targetOffset = slotWidth * activeTab.index
            val animatedOffset by animateDpAsState(
                targetValue = targetOffset,
                animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow),
                label = "glass_lens_offset",
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                val activeCenterX = (activeTab.index + 0.5f) * (size.width / tabs.size)
                val glowCenterX = dragSpotX ?: activeCenterX
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(CobaltBlue.copy(alpha = if (dragSpotX != null) 0.22f else 0.14f), CobaltBlue.copy(alpha = 0.04f), Color.Transparent),
                        center = Offset(glowCenterX, size.height * 0.52f),
                        radius = size.height * 1.15f,
                    ),
                    center = Offset(glowCenterX, size.height * 0.52f),
                    radius = size.height * 1.15f,
                )
                drawLine(
                    brush = Brush.horizontalGradient(colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.92f), Color.Transparent)),
                    start = Offset(size.width * 0.12f, 2f),
                    end = Offset(size.width * 0.88f, 2f),
                    strokeWidth = 2.5f,
                )
            }

            Box(
                modifier = Modifier
                    .offset(x = animatedOffset)
                    .width(slotWidth)
                    .fillMaxHeight()
                    .padding(horizontal = 6.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Brush.verticalGradient(colors = listOf(CobaltBlue.copy(alpha = 0.14f), CobaltBlue.copy(alpha = 0.08f))))
                    .border(1.dp, CobaltBlue.copy(alpha = 0.18f), RoundedCornerShape(28.dp)),
            )

            Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                tabs.forEach { spec ->
                    val selected = spec.tab == activeTab
                    val bounceScale by animateFloatAsState(
                        targetValue = if (selected) 1.07f else 1f,
                        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
                        label = "tab_bounce_${spec.tag}",
                    )
                    val tint by animateColorAsState(
                        targetValue = if (selected) CobaltBlue else InkSecondary,
                        animationSpec = tween(180),
                        label = "tab_tint_${spec.tag}",
                    )
                    val interactionSource = remember { MutableInteractionSource() }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(28.dp))
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(bounded = true, color = CobaltBlue.copy(alpha = 0.18f)),
                                onClick = { onSelectTab(spec.tab) },
                            )
                            .testTag(spec.tag),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            modifier = Modifier.scale(bounceScale),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                Icon(imageVector = if (selected) spec.activeIcon else spec.inactiveIcon, contentDescription = spec.label, tint = tint, modifier = Modifier.size(23.dp))
                                if (spec.tab == BottomTab.MY_TICKETS && ticketBadgeCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .offset(x = 6.dp, y = (-2).dp)
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(SunOrange)
                                            .border(1.2.dp, Color.White, CircleShape),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = spec.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                                color = tint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}
