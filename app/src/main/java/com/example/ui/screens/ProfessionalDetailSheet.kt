package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import com.example.data.PlatformConfig
import com.example.data.ProfessionalProfile
import com.example.data.Review
import com.example.data.UiState
import com.example.data.formatInr
import com.example.ui.components.AvatarCircle
import com.example.ui.components.VerifiedPill
import com.example.ui.components.accentColor
import com.example.ui.components.containerColor
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.BrandEmerald
import com.example.ui.theme.CardOutline
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StarAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfessionalDetailScreen(
    pro: ProfessionalProfile,
    currentUserId: String,
    reviewsState: UiState<List<Review>>,
    config: PlatformConfig,
    copy: LocalizedCopy,
    language: AppLanguage,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onBookSubmit: (
        addressNote: String,
        serviceDate: String,
        timeSlot: String,
        hoursBooked: Long,
        notes: String?
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val defaultDate = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(System.currentTimeMillis() + 86_400_000L))
    }
    var serviceDate by remember { mutableStateOf(defaultDate) }
    var selectedSlot by remember { mutableStateOf(AndhraLocations.timeSlots[1]) }
    var hoursBooked by remember { mutableLongStateOf(2L) }
    var addressNote by remember { mutableStateOf("") }
    var jobNotes by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    val baseAmount = (pro.hourlyRateInr * hoursBooked).toDouble().coerceAtLeast(config.minimumBookingInr)
    val commissionPct = (pro.commissionOverridePct ?: config.defaultCommissionPct).coerceIn(0.0, 40.0)
    val commissionInr = ((baseAmount * commissionPct / 100.0) * 100.0).roundToLong() / 100.0
    val proPayoutInr = (baseAmount - commissionInr).coerceAtLeast(0.0)
    val isSelfListing = pro.ownerId == currentUserId

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
    ) {
        // Top App Bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("detail_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = copy.back
                )
            }
            Text(
                text = pro.businessName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
        }
        HorizontalDivider(color = CardOutline)

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Pro Profile Header Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, CardOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarCircle(
                            name = pro.businessName,
                            photoUrl = pro.photoUrl,
                            size = 64.dp,
                            tintColor = pro.parsedCategory.accentColor(),
                            backgroundColor = pro.parsedCategory.containerColor()
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = pro.businessName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                if (pro.verified) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    VerifiedPill(copy.verified)
                                }
                            }
                            Text(
                                text = pro.parsedCategory.label(language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = BrandBlue,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = BrandEmerald,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "${pro.location}, ${pro.district} · ${pro.serviceRadiusKm} km radius",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(
                                text = "${formatInr(pro.hourlyRateInr)}${copy.perHour}",
                                style = MaterialTheme.typography.titleMedium,
                                color = BrandBlue,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Standard Rate", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = StarAmber, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = if (pro.reviewCount > 0) String.format(Locale.US, "%.1f", pro.ratingAvg) else "New",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text("${pro.reviewCount} reviews", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${pro.experienceYears} yrs",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text("${pro.completedJobs} ${copy.jobsDone}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    if (pro.bio.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = pro.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (pro.skills.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            pro.skills.forEach { skill ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = PureWhite,
                                    border = BorderStroke(1.dp, CardOutline)
                                ) {
                                    Text(
                                        text = skill,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Booking Form Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, CardOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = copy.confirmBookingTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    if (isSelfListing) {
                        Text(
                            text = "This is your own listing. Switch to another professional to book a service.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else if (!pro.available) {
                        Text(
                            text = "This professional is currently marked busy and not accepting new bookings.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        OutlinedTextField(
                            value = serviceDate,
                            onValueChange = { serviceDate = it },
                            label = { Text(copy.serviceDate) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("booking_date_input")
                        )

                        Text(
                            text = copy.timeSlot,
                            style = MaterialTheme.typography.labelLarge
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AndhraLocations.timeSlots.forEach { slot ->
                                FilterChip(
                                    selected = selectedSlot == slot,
                                    onClick = { selectedSlot = slot },
                                    label = { Text(slot) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BrandBlueSoft,
                                        selectedLabelColor = BrandBlue
                                    )
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(copy.hours, style = MaterialTheme.typography.labelLarge)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { if (hoursBooked > 1L) hoursBooked-- },
                                    modifier = Modifier.testTag("booking_hours_minus")
                                ) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease hours")
                                }
                                Text(
                                    text = "$hoursBooked hr",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                                IconButton(
                                    onClick = { if (hoursBooked < 12L) hoursBooked++ },
                                    modifier = Modifier.testTag("booking_hours_plus")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Increase hours")
                                }
                            }
                        }

                        OutlinedTextField(
                            value = addressNote,
                            onValueChange = {
                                addressNote = it
                                localError = null
                            },
                            label = { Text(copy.addressLandmark) },
                            placeholder = { Text("Door no, street, landmark in ${pro.location}") },
                            minLines = 2,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("booking_address_input")
                        )

                        OutlinedTextField(
                            value = jobNotes,
                            onValueChange = { jobNotes = it },
                            label = { Text(copy.jobNotesOptional) },
                            minLines = 2,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Transparent INR Breakdown
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(12.dp)
                            ) {
                                BreakdownRow(copy.subtotal, formatInr(baseAmount), bold = true)
                                BreakdownRow("${copy.platformCommission} (${commissionPct}%)", formatInr(commissionInr))
                                HorizontalDivider(color = CardOutline)
                                BreakdownRow(copy.proReceives, formatInr(proPayoutInr), valueColor = BrandEmerald)
                            }
                        }

                        if (localError != null) {
                            Text(
                                text = localError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Button(
                            onClick = {
                                if (addressNote.trim().length < 3) {
                                    localError = "Please enter your street address and landmark."
                                } else if (serviceDate.trim().length < 8) {
                                    localError = "Please enter a valid date (YYYY-MM-DD)."
                                } else {
                                    onBookSubmit(
                                        addressNote.trim(),
                                        serviceDate.trim(),
                                        selectedSlot,
                                        hoursBooked,
                                        jobNotes.trim().takeIf { it.isNotEmpty() }
                                    )
                                }
                            },
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("submit_booking_button")
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(color = PureWhite, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                            } else {
                                Text("${copy.submitBooking} · ${formatInr(baseAmount)}")
                            }
                        }
                    }
                }
            }

            // Verified Reviews Section
            Text(
                text = copy.reviewsTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            when (reviewsState) {
                UiState.Loading -> CircularProgressIndicator(color = BrandBlue, modifier = Modifier.size(24.dp))
                is UiState.Error -> Text(reviewsState.message, color = MaterialTheme.colorScheme.error)
                is UiState.Success -> {
                    if (reviewsState.data.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = copy.noReviewsYet,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        reviewsState.data.forEach { review ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = PureWhite,
                                border = BorderStroke(1.dp, CardOutline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = review.customerName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            repeat(review.rating.toInt().coerceIn(1, 5)) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Star,
                                                    contentDescription = null,
                                                    tint = StarAmber,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = review.comment,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun BreakdownRow(
    label: String,
    value: String,
    bold: Boolean = false,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}
