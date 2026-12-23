package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AndhraLocations
import com.example.data.AppLanguage
import com.example.data.Booking
import com.example.data.BookingStatus
import com.example.data.LocalizedCopy
import com.example.data.ProfessionalProfile
import com.example.data.ServiceCategory
import com.example.data.UiState
import com.example.data.formatInr
import com.example.ui.components.BookingStatusBadge
import com.example.ui.components.MetricDashboardCard
import com.example.ui.components.VerifiedPill
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.BrandEmerald
import com.example.ui.theme.BrandEmeraldSoft
import com.example.ui.theme.CardOutline
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StarAmber
import com.example.ui.theme.StatusError
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProDashboardScreen(
    copy: LocalizedCopy,
    language: AppLanguage,
    myListingState: UiState<ProfessionalProfile?>,
    proBookingsState: UiState<List<Booking>>,
    isSubmitting: Boolean,
    defaultPhotoUrl: String?,
    onSaveListing: (
        existingProId: String?,
        businessName: String,
        category: ServiceCategory,
        location: String,
        hourlyRateInr: Long,
        experienceYears: Long,
        serviceRadiusKm: Long,
        bio: String,
        skillsText: String,
        available: Boolean,
        photoUrl: String?
    ) -> Unit,
    onUpdateBookingStatus: (Booking, BookingStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    val existingPro = (myListingState as? UiState.Success)?.data
    val proBookings = (proBookingsState as? UiState.Success)?.data.orEmpty()

    var businessName by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ServiceCategory.ELECTRICIAN) }
    var city by remember { mutableStateOf(AndhraLocations.DEFAULT_CITY) }
    var hourlyRate by remember { mutableStateOf("450") }
    var experienceYears by remember { mutableStateOf("3") }
    var serviceRadius by remember { mutableStateOf("15") }
    var bio by remember { mutableStateOf("") }
    var skillsText by remember { mutableStateOf("") }
    var available by remember { mutableStateOf(true) }
    var formError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(existingPro?.id, existingPro?.updatedAt) {
        if (existingPro != null) {
            businessName = existingPro.businessName
            category = existingPro.parsedCategory
            city = existingPro.location
            hourlyRate = existingPro.hourlyRateInr.toString()
            experienceYears = existingPro.experienceYears.toString()
            serviceRadius = existingPro.serviceRadiusKm.toString()
            bio = existingPro.bio
            skillsText = existingPro.skills.joinToString(", ")
            available = existingPro.available
        }
    }

    val netEarnings = proBookings
        .filter { it.parsedStatus == BookingStatus.COMPLETED }
        .sumOf { it.proPayoutInr }
    val activeCount = proBookings.count {
        it.parsedStatus in listOf(BookingStatus.PENDING, BookingStatus.CONFIRMED, BookingStatus.IN_PROGRESS)
    }
    val completedCount = proBookings.count { it.parsedStatus == BookingStatus.COMPLETED }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = copy.proDashboardTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = existingPro?.location?.let { "$it, Andhra Pradesh" } ?: copy.regionBadge,
                        style = MaterialTheme.typography.bodySmall,
                        color = BrandEmerald,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (existingPro?.verified == true) {
                    VerifiedPill(copy.verified)
                }
            }
        }

        // KPI Dashboard Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricDashboardCard(
                        title = copy.totalEarnings,
                        value = formatInr(netEarnings),
                        accent = BrandEmerald,
                        container = BrandEmeraldSoft,
                        icon = Icons.Rounded.AccountBalanceWallet,
                        modifier = Modifier.weight(1f)
                    )
                    MetricDashboardCard(
                        title = copy.activeJobs,
                        value = activeCount.toString(),
                        accent = BrandBlue,
                        container = BrandBlueSoft,
                        icon = Icons.Rounded.Assignment,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricDashboardCard(
                        title = copy.statusCompleted,
                        value = completedCount.toString(),
                        accent = BrandBlue,
                        container = BrandBlueSoft,
                        icon = Icons.Rounded.CheckCircle,
                        modifier = Modifier.weight(1f)
                    )
                    MetricDashboardCard(
                        title = "Rating",
                        value = if ((existingPro?.reviewCount ?: 0L) > 0L) {
                            String.format(Locale.US, "%.1f", existingPro?.ratingAvg ?: 0.0)
                        } else "New",
                        accent = StarAmber,
                        container = ColorAmberSoft,
                        icon = Icons.Rounded.Star,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Incoming Customer Jobs
        if (proBookings.isNotEmpty()) {
            item {
                Text(
                    text = copy.incomingJobs,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            items(proBookings, key = { it.id }) { booking ->
                ProJobCard(
                    booking = booking,
                    copy = copy,
                    language = language,
                    isSubmitting = isSubmitting,
                    onUpdateStatus = { newStatus -> onUpdateBookingStatus(booking, newStatus) }
                )
            }
        }

        // Listing Registration / Editor Card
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
                    Text(
                        text = if (existingPro == null) copy.proProfileSetup else copy.updateListing,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = businessName,
                        onValueChange = {
                            businessName = it
                            formError = null
                        },
                        label = { Text(copy.businessName) },
                        placeholder = { Text("e.g. Sri Sai Electricals Kadapa") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pro_business_name_input")
                    )

                    Text(copy.categoriesTitle, style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ServiceCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat.label(language)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandBlueSoft,
                                    selectedLabelColor = BrandBlue
                                )
                            )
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

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = hourlyRate,
                            onValueChange = { hourlyRate = it.filter(Char::isDigit) },
                            label = { Text(copy.hourlyRate) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pro_rate_input")
                        )
                        OutlinedTextField(
                            value = experienceYears,
                            onValueChange = { experienceYears = it.filter(Char::isDigit) },
                            label = { Text(copy.experienceYears) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = serviceRadius,
                        onValueChange = { serviceRadius = it.filter(Char::isDigit) },
                        label = { Text(copy.serviceRadius) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = bio,
                        onValueChange = { bio = it },
                        label = { Text(copy.bioLabel) },
                        minLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = skillsText,
                        onValueChange = { skillsText = it },
                        label = { Text(copy.skillsHint) },
                        placeholder = { Text("Wiring, Inverter, MCB Repair") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(copy.acceptingBookings, style = MaterialTheme.typography.titleSmall)
                        Switch(
                            checked = available,
                            onCheckedChange = { available = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = BrandEmerald)
                        )
                    }

                    if (formError != null) {
                        Text(
                            text = formError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusError
                        )
                    }

                    Button(
                        onClick = {
                            val rateVal = hourlyRate.toLongOrNull() ?: 0L
                            val expVal = experienceYears.toLongOrNull() ?: 0L
                            val radVal = serviceRadius.toLongOrNull() ?: 15L
                            when {
                                businessName.trim().length < 2 -> formError = "Enter a business name (2+ chars)."
                                rateVal !in 50L..25000L -> formError = "Hourly rate must be ₹50 to ₹25,000."
                                expVal !in 0L..60L -> formError = "Experience must be 0 to 60 years."
                                radVal !in 1L..100L -> formError = "Radius must be 1 to 100 km."
                                else -> onSaveListing(
                                    existingPro?.id,
                                    businessName.trim(),
                                    category,
                                    city,
                                    rateVal,
                                    expVal,
                                    radVal,
                                    bio.trim(),
                                    skillsText,
                                    available,
                                    existingPro?.photoUrl ?: defaultPhotoUrl
                                )
                            }
                        },
                        enabled = !isSubmitting,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_pro_listing_button")
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(color = PureWhite, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                        } else {
                            Text(if (existingPro == null) copy.saveListing else copy.updateListing)
                        }
                    }
                }
            }
        }
    }
}

private val ColorAmberSoft = androidx.compose.ui.graphics.Color(0xFFFEF3C7)

@Composable
private fun ProJobCard(
    booking: Booking,
    copy: LocalizedCopy,
    language: AppLanguage,
    isSubmitting: Boolean,
    onUpdateStatus: (BookingStatus) -> Unit
) {
    val status = booking.parsedStatus
    Surface(
        shape = RoundedCornerShape(18.dp),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(booking.customerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${booking.serviceDate} · ${booking.timeSlot}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                BookingStatusBadge(status, language)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text("${booking.location} — ${booking.addressNote}", style = MaterialTheme.typography.bodySmall)
            if (!booking.notes.isNullOrBlank()) {
                Text("Notes: ${booking.notes}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = CardOutline)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "${copy.proReceives}: ${formatInr(booking.proPayoutInr)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = BrandEmerald,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Gross ${formatInr(booking.baseAmountInr)} (${booking.commissionPct}% fee)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (status) {
                        BookingStatus.PENDING -> {
                            OutlinedButton(
                                onClick = { onUpdateStatus(BookingStatus.CANCELLED) },
                                enabled = !isSubmitting,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusError)
                            ) { Text(copy.cancel) }
                            Button(
                                onClick = { onUpdateStatus(BookingStatus.CONFIRMED) },
                                enabled = !isSubmitting,
                                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                            ) { Text(copy.confirm) }
                        }
                        BookingStatus.CONFIRMED -> {
                            Button(
                                onClick = { onUpdateStatus(BookingStatus.IN_PROGRESS) },
                                enabled = !isSubmitting,
                                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                            ) { Text(copy.startWork) }
                        }
                        BookingStatus.IN_PROGRESS -> {
                            Button(
                                onClick = { onUpdateStatus(BookingStatus.COMPLETED) },
                                enabled = !isSubmitting,
                                colors = ButtonDefaults.buttonColors(containerColor = BrandEmerald)
                            ) { Text(copy.markCompleted) }
                        }
                        else -> Unit
                    }
                }
            }
        }
    }
}
