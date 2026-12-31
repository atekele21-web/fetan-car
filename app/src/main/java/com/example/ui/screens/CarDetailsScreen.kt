package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.localization.AppStrings
import com.example.localization.formatBirr
import com.example.localization.formatCount
import com.example.model.AppLanguage
import com.example.model.CarCampaign
import com.example.ui.components.CarPhoto
import com.example.ui.components.OrangePrimaryButton
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.formatCountdown
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.CobaltBlueSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.StudioCanvas
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.StudioWhite

@Composable
fun CarDetailsScreen(
    campaign: CarCampaign,
    language: AppLanguage,
    nowEpochMs: Long,
    strings: AppStrings,
    onBack: () -> Unit,
    onChooseNumber: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    Column(modifier = modifier.fillMaxSize().background(StudioCanvas)) {
        SubScreenHeader(title = campaign.car.shortName, onBack = onBack)
        Column(modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
            Column(modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Surface(shape = RoundedCornerShape(24.dp), color = StudioWhite, border = BorderStroke(1.dp, StudioOutline)) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        CarPhoto(imageRes = campaign.car.imageRes, contentDescription = campaign.car.name, aspectRatioValue = 4f / 3f)
                        Surface(color = CobaltBlue, shape = RoundedCornerShape(50), modifier = Modifier.align(Alignment.TopStart).padding(12.dp)) {
                            Text(text = campaign.car.category, style = MaterialTheme.typography.labelMedium, color = StudioWhite, modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp))
                        }
                        Surface(color = InkPrimary.copy(alpha = 0.78f), shape = RoundedCornerShape(50), modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp)) {
                            Text(text = formatCountdown(campaign.drawDateEpochMs, nowEpochMs, strings), style = MaterialTheme.typography.labelMedium, color = StudioWhite, modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp))
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = campaign.car.name, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = InkPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    Surface(color = CobaltBlueSoft, shape = RoundedCornerShape(14.dp)) {
                        Text(text = formatBirr(campaign.ticketPriceBirr, strings.birrSuffix), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = CobaltBlue, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                    }
                }
                Surface(shape = RoundedCornerShape(20.dp), color = StudioWhite, border = BorderStroke(1.dp, StudioOutline)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            StatTile(strings.availableLabel, formatCount(campaign.availableTickets), Modifier.weight(1f), CobaltBlue)
                            StatTile(strings.totalTickets, formatCount(campaign.totalTickets), Modifier.weight(1f))
                            StatTile(strings.soldLabel, formatCount(campaign.soldTickets), Modifier.weight(1f))
                        }
                        LinearProgressIndicator(progress = { campaign.progressFraction.coerceIn(0f, 1f) }, color = CobaltBlue, trackColor = CobaltBlueSoft, strokeCap = StrokeCap.Round, modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.CalendarToday, contentDescription = null, tint = CobaltBlue, modifier = Modifier.size(16.dp))
                            Text(text = "${strings.drawDateLabel}: ${campaign.drawDateLabel}", style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                        }
                    }
                }
                Surface(shape = RoundedCornerShape(20.dp), color = StudioWhite, border = BorderStroke(1.dp, StudioOutline)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(text = strings.vehicleInfo, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = InkPrimary)
                        Text(text = if (language == AppLanguage.AMHARIC) campaign.car.summaryAm else campaign.car.summaryEn, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SpecPill(Icons.Rounded.DirectionsCar, campaign.car.modelYear, Modifier.weight(1f))
                            SpecPill(Icons.Rounded.LocalGasStation, campaign.car.fuelType, Modifier.weight(1f))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SpecPill(Icons.Rounded.Settings, campaign.car.transmission, Modifier.weight(1f))
                            SpecPill(Icons.Rounded.Palette, campaign.car.colorName, Modifier.weight(1f))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
        Surface(color = StudioWhite, border = BorderStroke(1.dp, StudioOutline), modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars).padding(horizontal = 16.dp, vertical = 12.dp), contentAlignment = Alignment.Center) {
                OrangePrimaryButton(text = strings.chooseNumber, onClick = onChooseNumber, height = 54.dp, modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp), testTag = "choose_number_button")
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier, valueColor: androidx.compose.ui.graphics.Color = InkPrimary) {
    Column(modifier = modifier, horizontalAlignment = Alignment.Start) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = valueColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun SpecPill(icon: ImageVector, value: String, modifier: Modifier = Modifier) {
    Surface(color = StudioCanvas, shape = RoundedCornerShape(12.dp), modifier = modifier) {
        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(imageVector = icon, contentDescription = null, tint = CobaltBlue, modifier = Modifier.size(16.dp))
            Text(text = value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), color = InkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
