package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AndhraLocations
import com.example.data.AppLanguage
import com.example.data.LocalizedCopy
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.UserRole
import com.example.ui.components.AvatarCircle
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.BrandEmerald
import com.example.ui.theme.BrandEmeraldSoft
import com.example.ui.theme.CardOutline
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StatusError

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    copy: LocalizedCopy,
    language: AppLanguage,
    isAdmin: Boolean,
    fallbackName: String,
    fallbackEmail: String,
    fallbackPhotoUrl: String?,
    profileState: UiState<UserProfile?>,
    isSubmitting: Boolean,
    onSaveProfile: (
        displayName: String,
        phone: String?,
        location: String,
        role: UserRole,
        language: AppLanguage,
        photoUri: String?
    ) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = (profileState as? UiState.Success)?.data
    var displayName by remember { mutableStateOf(fallbackName) }
    var phone by remember { mutableStateOf("") }
    var city by remember { mutableStateOf(AndhraLocations.DEFAULT_CITY) }
    var role by remember { mutableStateOf(if (isAdmin) UserRole.ADMIN else UserRole.CUSTOMER) }
    var selectedPhotoUri by remember { mutableStateOf(fallbackPhotoUrl) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedPhotoUri = uri.toString()
        }
    }

    LaunchedEffect(profile?.updatedAt, profile?.displayName) {
        if (profile != null) {
            displayName = profile.displayName
            phone = profile.phone.orEmpty()
            city = profile.location
            role = profile.parsedRole
            selectedPhotoUri = profile.photoUri ?: fallbackPhotoUrl
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = copy.profileTitle,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        // User Avatar Header
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, CardOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(16.dp)
                ) {
                    AvatarCircle(
                        name = displayName.ifBlank { fallbackName },
                        photoUrl = selectedPhotoUri,
                        size = 64.dp
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = displayName.ifBlank { fallbackName },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = profile?.email?.ifBlank { fallbackEmail } ?: fallbackEmail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.testTag("pick_profile_photo_button")
                        ) {
                            Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(copy.changePhoto)
                        }
                    }
                }
            }
        }

        // Edit Form
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, CardOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        label = { Text(copy.displayName) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input")
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it.take(20) },
                        label = { Text(copy.phoneOptional) },
                        placeholder = { Text("+91 98480 XXXXX") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(copy.languageLabel, style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = language == lang,
                                onClick = { onLanguageChange(lang) },
                                label = { Text(lang.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandBlueSoft,
                                    selectedLabelColor = BrandBlue
                                ),
                                modifier = Modifier.testTag("profile_lang_${lang.code}")
                            )
                        }
                    }

                    Text(copy.roleLabel, style = MaterialTheme.typography.labelLarge)
                    if (isAdmin) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = BrandBlueSoft
                        ) {
                            Text(
                                text = copy.roleAdmin,
                                style = MaterialTheme.typography.labelMedium,
                                color = BrandBlue,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(UserRole.CUSTOMER to copy.roleCustomer, UserRole.PROFESSIONAL to copy.roleProfessional).forEach { (r, label) ->
                                FilterChip(
                                    selected = role == r,
                                    onClick = { role = r },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BrandEmeraldSoft,
                                        selectedLabelColor = BrandEmerald
                                    )
                                )
                            }
                        }
                    }

                    Text(copy.cityLabel, style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AndhraLocations.cities.take(10).forEach { loc ->
                            FilterChip(
                                selected = city == loc.name,
                                onClick = { city = loc.name },
                                label = { Text(loc.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandEmeraldSoft,
                                    selectedLabelColor = BrandEmerald
                                )
                            )
                        }
                    }

                    Button(
                        onClick = {
                            onSaveProfile(
                                displayName.trim().ifBlank { fallbackName },
                                phone.trim().takeIf { it.isNotEmpty() },
                                city,
                                if (isAdmin) UserRole.ADMIN else role,
                                language,
                                selectedPhotoUri
                            )
                        },
                        enabled = !isSubmitting,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_profile_button")
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(color = PureWhite, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                        } else {
                            Text(copy.saveProfile)
                        }
                    }
                }
            }
        }

        // Sign Out
        item {
            OutlinedButton(
                onClick = onSignOut,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusError),
                border = BorderStroke(1.dp, StatusError.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(copy.signOut)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
