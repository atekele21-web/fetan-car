package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.localization.AppStrings
import com.example.model.PaymentStatus
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.CobaltBlueDark
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.StatusConfirmedBg
import com.example.ui.theme.StatusConfirmedInk
import com.example.ui.theme.StatusRejectedBg
import com.example.ui.theme.StatusRejectedInk
import com.example.ui.theme.StatusReservedBg
import com.example.ui.theme.StatusReservedInk
import com.example.ui.theme.StatusReviewBg
import com.example.ui.theme.StatusReviewInk
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.StudioWhite
import com.example.ui.theme.SunOrange
import com.example.ui.theme.SunOrangeDark
import com.example.ui.theme.SunOrangeGlow

@Composable
fun FetanLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.linearGradient(colors = listOf(CobaltBlue, CobaltBlueDark))),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Rounded.DirectionsCar,
                contentDescription = "Fetan Car Equb Logo",
                tint = StudioWhite,
                modifier = Modifier.size(size * 0.56f),
            )
            Box(
                modifier = Modifier
                    .width(size * 0.44f)
                    .height(2.5.dp)
                    .clip(CircleShape)
                    .background(SunOrange),
            )
        }
    }
}

@Composable
fun CarPhoto(
    imageRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    aspectRatioValue: Float = 4f / 3f,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(imageRes) else null
    AsyncImage(
        model = imageRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(aspectRatioValue),
    )
}

@Composable
fun OrangePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    height: Dp = 52.dp,
    testTag: String = "orange_primary_button",
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "orange_btn_scale",
    )

    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (pressed) SunOrangeDark else SunOrange,
            contentColor = StudioWhite,
            disabledContainerColor = StudioOutline,
            disabledContentColor = InkPrimary.copy(alpha = 0.4f),
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 0.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
        modifier = modifier
            .scale(scale)
            .height(height)
            .then(
                if (enabled && !loading) {
                    Modifier.shadow(10.dp, RoundedCornerShape(16.dp), ambientColor = SunOrangeGlow, spotColor = SunOrangeGlow)
                } else {
                    Modifier
                }
            )
            .testTag(testTag),
    ) {
        if (loading) {
            CircularProgressIndicator(color = StudioWhite, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.4.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun CobaltSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = "cobalt_secondary_button",
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "cobalt_btn_scale",
    )
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = CobaltBlue, contentColor = StudioWhite),
        modifier = modifier
            .scale(scale)
            .height(48.dp)
            .testTag(testTag),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun PaymentStatusBadge(
    status: PaymentStatus,
    strings: AppStrings,
    modifier: Modifier = Modifier,
) {
    val (bg, fg, label, icon) = when (status) {
        PaymentStatus.WAITING_FOR_PAYMENT -> Quad(StatusReservedBg, StatusReservedInk, strings.statusWaiting, Icons.Rounded.Schedule)
        PaymentStatus.PAYMENT_PROCESSING -> Quad(StatusReviewBg, StatusReviewInk, strings.statusProcessing, Icons.Rounded.HourglassTop)
        PaymentStatus.CONFIRMED -> Quad(StatusConfirmedBg, StatusConfirmedInk, strings.statusConfirmed, Icons.Rounded.CheckCircle)
        PaymentStatus.FAILED -> Quad(StatusRejectedBg, StatusRejectedInk, strings.statusFailed, Icons.Rounded.ErrorOutline)
    }
    Surface(color = bg, shape = RoundedCornerShape(50), modifier = modifier) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(13.dp))
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun SubScreenHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Surface(color = StudioWhite, border = BorderStroke(1.dp, StudioOutline), modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
                Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = InkPrimary, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = title, style = MaterialTheme.typography.titleLarge, color = InkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            if (trailing != null) trailing()
        }
    }
}

fun formatCountdown(targetEpochMs: Long, nowEpochMs: Long, strings: AppStrings): String {
    val diffMs = (targetEpochMs - nowEpochMs).coerceAtLeast(0L)
    val totalSeconds = diffMs / 1000L
    val days = totalSeconds / 86_400L
    val hours = (totalSeconds % 86_400L) / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (days > 0) {
        "${days}${strings.daysShort} ${hours}${strings.hoursShort} ${minutes.toString().padStart(2, '0')}${strings.minsShort}"
    } else {
        "${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
    }
}

fun formatMinuteTimer(targetEpochMs: Long, nowEpochMs: Long): String {
    val diffMs = (targetEpochMs - nowEpochMs).coerceAtLeast(0L)
    val totalSeconds = diffMs / 1000L
    val mins = totalSeconds / 60L
    val secs = totalSeconds % 60L
    return "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
