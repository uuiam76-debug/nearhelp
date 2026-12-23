package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.Booking
import com.example.data.LocalizedCopy
import com.example.data.PlatformConfig
import com.example.data.ProfessionalProfile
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
import com.example.ui.theme.StatusError

@Composable
fun AdminDashboardScreen(
    copy: LocalizedCopy,
    language: AppLanguage,
    professionalsState: UiState<List<ProfessionalProfile>>,
    bookingsState: UiState<List<Booking>>,
    config: PlatformConfig,
    isSubmitting: Boolean,
    onToggleVerification: (ProfessionalProfile) -> Unit,
    onSaveConfig: (commissionPct: Double, minBookingInr: Double, platformFeeInr: Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val pros = (professionalsState as? UiState.Success)?.data.orEmpty()
    val bookings = (bookingsState as? UiState.Success)?.data.orEmpty()

    val grossVolume = bookings.sumOf { it.baseAmountInr }
    val totalCommission = bookings.sumOf { it.commissionInr }

    var commissionInput by remember { mutableStateOf(config.defaultCommissionPct.toString()) }
    var minBookingInput by remember { mutableStateOf(config.minimumBookingInr.toInt().toString()) }
    var platformFeeInput by remember { mutableStateOf(config.platformFeeInr.toInt().toString()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(config.updatedAt) {
        commissionInput = config.defaultCommissionPct.toString()
        minBookingInput = config.minimumBookingInr.toInt().toString()
        platformFeeInput = config.platformFeeInr.toInt().toString()
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Column {
                Text(
                    text = copy.adminTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${copy.regionBadge} · INR",
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandBlue,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // KPI Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricDashboardCard(
                        title = copy.totalBookings,
                        value = bookings.size.toString(),
                        accent = BrandBlue,
                        container = BrandBlueSoft,
                        icon = Icons.Rounded.ReceiptLong,
                        modifier = Modifier.weight(1f)
                    )
                    MetricDashboardCard(
                        title = copy.totalPros,
                        value = pros.size.toString(),
                        accent = BrandEmerald,
                        container = BrandEmeraldSoft,
                        icon = Icons.Rounded.Groups,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricDashboardCard(
                        title = copy.grossVolume,
                        value = formatInr(grossVolume),
                        accent = BrandBlue,
                        container = BrandBlueSoft,
                        icon = Icons.Rounded.AccountBalanceWallet,
                        modifier = Modifier.weight(1f)
                    )
                    MetricDashboardCard(
                        title = copy.totalCommission,
                        value = formatInr(totalCommission),
                        accent = BrandEmerald,
                        container = BrandEmeraldSoft,
                        icon = Icons.Rounded.Percent,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Commission Management Card
        item {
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
                        text = copy.commissionSettings,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = commissionInput,
                        onValueChange = {
                            commissionInput = it
                            errorMsg = null
                        },
                        label = { Text(copy.defaultCommissionPct) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_commission_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = minBookingInput,
                            onValueChange = { minBookingInput = it },
                            label = { Text(copy.minBookingAmount) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = platformFeeInput,
                            onValueChange = { platformFeeInput = it },
                            label = { Text(copy.platformFee) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (errorMsg != null) {
                        Text(errorMsg.orEmpty(), color = StatusError, style = MaterialTheme.typography.bodySmall)
                    }
                    Button(
                        onClick = {
                            val pct = commissionInput.toDoubleOrNull()
                            val min = minBookingInput.toDoubleOrNull()
                            val fee = platformFeeInput.toDoubleOrNull()
                            when {
                                pct == null || pct !in 0.0..40.0 -> errorMsg = "Commission must be 0 to 40%."
                                min == null || min !in 50.0..10000.0 -> errorMsg = "Minimum booking must be ₹50–₹10,000."
                                fee == null || fee !in 0.0..1000.0 -> errorMsg = "Platform fee must be ₹0–₹1,000."
                                else -> onSaveConfig(pct, min, fee)
                            }
                        },
                        enabled = !isSubmitting,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_save_config_button")
                    ) {
                        Text(copy.saveSettings)
                    }
                }
            }
        }

        // Professionals Verification List
        item {
            Text(
                text = "${copy.totalPros} (${pros.size})",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        items(pros, key = { it.id }) { pro ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, CardOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(14.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(pro.businessName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            if (pro.verified) {
                                Spacer(modifier = Modifier.width(6.dp))
                                VerifiedPill(copy.verified)
                            }
                        }
                        Text(
                            text = "${pro.parsedCategory.label(language)} · ${pro.location} · ${formatInr(pro.hourlyRateInr)}/hr",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (pro.verified) {
                        OutlinedButton(onClick = { onToggleVerification(pro) }) {
                            Text(copy.unverify)
                        }
                    } else {
                        Button(
                            onClick = { onToggleVerification(pro) },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandEmerald)
                        ) {
                            Text(copy.verify)
                        }
                    }
                }
            }
        }

        // Recent Bookings Feed
        if (bookings.isNotEmpty()) {
            item {
                Text(
                    text = "${copy.totalBookings} (${bookings.size})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            items(bookings.take(15), key = { it.id }) { booking ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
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
                            Text("${booking.customerName} → ${booking.proName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            BookingStatusBadge(booking.parsedStatus, language)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        HorizontalDivider(color = CardOutline)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("${booking.location} · ${booking.serviceDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "${formatInr(booking.baseAmountInr)} (Fee ${formatInr(booking.commissionInr)})",
                                style = MaterialTheme.typography.bodySmall,
                                color = BrandEmerald,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
