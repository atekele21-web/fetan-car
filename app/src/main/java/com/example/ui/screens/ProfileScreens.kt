package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.localization.AppStrings
import com.example.model.AppLanguage
import com.example.model.UserProfile
import com.example.ui.components.OrangePrimaryButton
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.CobaltBlueSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.StatusRejectedInk
import com.example.ui.theme.StudioCanvas
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.StudioWhite

@Composable
fun ProfileScreen(
    user: UserProfile,
    language: AppLanguage,
    strings: AppStrings,
    onOpenMyDetails: () -> Unit,
    onOpenMyTickets: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenLanguage: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenTerms: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onLogoutConfirmed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize().background(StudioCanvas)) {
        Surface(color = StudioWhite, border = BorderStroke(1.dp, StudioOutline), modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth().widthIn(max = 840.dp).align(Alignment.CenterHorizontally).padding(horizontal = 18.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(text = strings.profileTitle, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = InkPrimary)
            }
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
            ) {
                item {
                    Surface(shape = RoundedCornerShape(22.dp), color = StudioWhite, border = BorderStroke(1.dp, StudioOutline)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(56.dp).clip(CircleShape).background(CobaltBlue), contentAlignment = Alignment.Center) {
                                Text(text = user.fullName.firstOrNull()?.uppercase() ?: "F", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = StudioWhite)
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = user.fullName, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = InkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(text = user.phoneNumber, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                            }
                        }
                    }
                }
                item {
                    Surface(shape = RoundedCornerShape(22.dp), color = StudioWhite, border = BorderStroke(1.dp, StudioOutline)) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            ProfileMenuRow(Icons.Rounded.Person, strings.myDetails, onClick = onOpenMyDetails, testTag = "profile_my_details")
                            HorizontalDivider(color = StudioOutline)
                            ProfileMenuRow(Icons.Rounded.ConfirmationNumber, strings.myTicketsItem, onClick = onOpenMyTickets, testTag = "profile_my_tickets")
                            HorizontalDivider(color = StudioOutline)
                            ProfileMenuRow(Icons.Rounded.Notifications, strings.notificationsItem, onClick = onOpenNotifications, testTag = "profile_notifications")
                            HorizontalDivider(color = StudioOutline)
                            ProfileMenuRow(Icons.Rounded.Language, strings.languageItem, trailingText = language.nativeLabel, onClick = onOpenLanguage, testTag = "profile_language")
                        }
                    }
                }
                item {
                    Surface(shape = RoundedCornerShape(22.dp), color = StudioWhite, border = BorderStroke(1.dp, StudioOutline)) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            ProfileMenuRow(Icons.AutoMirrored.Rounded.HelpOutline, strings.helpItem, onClick = onOpenHelp, testTag = "profile_help")
                            HorizontalDivider(color = StudioOutline)
                            ProfileMenuRow(Icons.Rounded.Description, strings.termsItem, onClick = onOpenTerms, testTag = "profile_terms")
                            HorizontalDivider(color = StudioOutline)
                            ProfileMenuRow(Icons.Rounded.PrivacyTip, strings.privacyItem, onClick = onOpenPrivacy, testTag = "profile_privacy")
                            HorizontalDivider(color = StudioOutline)
                            ProfileMenuRow(Icons.AutoMirrored.Rounded.Logout, strings.logoutItem, tint = StatusRejectedInk, onClick = { showLogoutDialog = true }, testTag = "profile_logout")
                        }
                    }
                }
                item {
                    Text(text = strings.backendReadyNote, style = MaterialTheme.typography.labelSmall, color = InkSecondary, modifier = Modifier.padding(horizontal = 8.dp))
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(strings.logoutDialogTitle) },
            text = { Text(strings.logoutDialogBody) },
            confirmButton = {
                TextButton(onClick = { showLogoutDialog = false; onLogoutConfirmed() }) { Text(strings.confirmLabel, color = StatusRejectedInk) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text(strings.cancelLabel, color = CobaltBlue) }
            },
        )
    }
}

@Composable
private fun ProfileMenuRow(icon: ImageVector, label: String, trailingText: String? = null, tint: Color = InkPrimary, onClick: () -> Unit, testTag: String) {
    Row(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp).testTag(testTag), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(if (tint == StatusRejectedInk) tint.copy(alpha = 0.08f) else CobaltBlueSoft), contentAlignment = Alignment.Center) {
            Icon(imageVector = icon, contentDescription = null, tint = if (tint == StatusRejectedInk) tint else CobaltBlue, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = label, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium), color = tint, modifier = Modifier.weight(1f))
        if (trailingText != null) {
            Text(text = trailingText, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = CobaltBlue, modifier = Modifier.padding(end = 6.dp))
        }
        Icon(imageVector = Icons.Rounded.ChevronRight, contentDescription = null, tint = InkSecondary.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
    }
}

@Composable
fun MyDetailsScreen(user: UserProfile, strings: AppStrings, onBack: () -> Unit, onSave: (String, String) -> Unit) {
    BackHandler(onBack = onBack)
    var name by remember(user.fullName) { mutableStateOf(user.fullName) }
    var phone by remember(user.phoneNumber) { mutableStateOf(user.phoneNumber) }
    Column(modifier = Modifier.fillMaxSize().background(StudioCanvas)) {
        SubScreenHeader(title = strings.myDetails, onBack = onBack)
        Column(modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp).align(Alignment.CenterHorizontally).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(strings.fullNameLabel) }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CobaltBlue, unfocusedBorderColor = StudioOutline), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text(strings.phoneNumberLabel) }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CobaltBlue, unfocusedBorderColor = StudioOutline), modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OrangePrimaryButton(text = strings.saveLabel, onClick = { onSave(name, phone) }, enabled = name.isNotBlank() && phone.isNotBlank(), modifier = Modifier.fillMaxWidth(), testTag = "save_profile_button")
        }
    }
}

@Composable
fun LanguageScreen(currentLanguage: AppLanguage, strings: AppStrings, onBack: () -> Unit, onSelectLanguage: (AppLanguage) -> Unit) {
    BackHandler(onBack = onBack)
    Column(modifier = Modifier.fillMaxSize().background(StudioCanvas)) {
        SubScreenHeader(title = strings.languageItem, onBack = onBack)
        Column(modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp).align(Alignment.CenterHorizontally).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AppLanguage.entries.forEach { lang ->
                val selected = lang == currentLanguage
                Surface(shape = RoundedCornerShape(18.dp), color = if (selected) CobaltBlueSoft else StudioWhite, border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) CobaltBlue else StudioOutline), modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable { onSelectLanguage(lang) }.testTag("lang_option_${lang.code}")) {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(text = lang.nativeLabel, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = if (selected) CobaltBlue else InkPrimary)
                            Text(text = if (lang == AppLanguage.ENGLISH) "English (Default)" else "Amharic (ኢትዮጵያ)", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        }
                        if (selected) Icon(imageVector = Icons.Rounded.CheckCircle, contentDescription = null, tint = CobaltBlue, modifier = Modifier.size(26.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun InfoTextScreen(title: String, bodyLines: List<String>, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    Column(modifier = Modifier.fillMaxSize().background(StudioCanvas)) {
        SubScreenHeader(title = title, onBack = onBack)
        Column(modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp).align(Alignment.CenterHorizontally).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            bodyLines.forEach { line ->
                Surface(shape = RoundedCornerShape(16.dp), color = StudioWhite, border = BorderStroke(1.dp, StudioOutline)) {
                    Text(text = line, style = MaterialTheme.typography.bodyMedium, color = InkPrimary, modifier = Modifier.fillMaxWidth().padding(16.dp))
                }
            }
        }
    }
}
