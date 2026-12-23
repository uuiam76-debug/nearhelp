package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.AppLanguage
import com.example.data.Booking
import com.example.data.BookingStatus
import com.example.data.LocalizedCopy
import com.example.data.UiState
import com.example.data.formatInr
import com.example.ui.components.BookingStatusBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandEmerald
import com.example.ui.theme.CardOutline
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StarAmber
import com.example.ui.theme.StatusError

@Composable
fun BookingsScreen(
    copy: LocalizedCopy,
    language: AppLanguage,
    bookingsState: UiState<List<Booking>>,
    isSubmitting: Boolean,
    onCancelBooking: (Booking) -> Unit,
    onSubmitReview: (booking: Booking, rating: Long, comment: String, onDone: () -> Unit) -> Unit,
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var reviewTarget by remember { mutableStateOf<Booking?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Column {
                Text(
                    text = copy.myBookings,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = copy.regionBadge,
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandEmerald,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        when (bookingsState) {
            UiState.Loading -> {
                item {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp)
                    ) {
                        CircularProgressIndicator(color = BrandBlue)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.CalendarMonth,
                        title = "Could not load bookings",
                        subtitle = bookingsState.message
                    )
                }
            }
            is UiState.Success -> {
                if (bookingsState.data.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.CalendarMonth,
                            title = copy.noBookingsTitle,
                            subtitle = copy.noBookingsSubtitle,
                            actionLabel = copy.navExplore,
                            onAction = onExploreClick,
                            actionTestTag = "bookings_explore_button"
                        )
                    }
                } else {
                    items(bookingsState.data, key = { it.id }) { booking ->
                        CustomerBookingCard(
                            booking = booking,
                            copy = copy,
                            language = language,
                            isSubmitting = isSubmitting,
                            onCancel = { onCancelBooking(booking) },
                            onReview = { reviewTarget = booking }
                        )
                    }
                }
            }
        }
    }

    val target = reviewTarget
    if (target != null) {
        ReviewDialog(
            booking = target,
            copy = copy,
            isSubmitting = isSubmitting,
            onDismiss = { reviewTarget = null },
            onSubmit = { rating, comment ->
                onSubmitReview(target, rating, comment) {
                    reviewTarget = null
                }
            }
        )
    }
}

@Composable
private fun CustomerBookingCard(
    booking: Booking,
    copy: LocalizedCopy,
    language: AppLanguage,
    isSubmitting: Boolean,
    onCancel: () -> Unit,
    onReview: () -> Unit
) {
    val status = booking.parsedStatus
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, CardOutline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("booking_card_${booking.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = booking.proName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = booking.parsedCategory.label(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = BrandBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                BookingStatusBadge(status = status, language = language)
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = CardOutline)
            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${booking.serviceDate} · ${booking.timeSlot} (${booking.hoursBooked} hr)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = BrandEmerald,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${booking.location} — ${booking.addressNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = formatInr(booking.baseAmountInr),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BrandBlue
                    )
                    Text(
                        text = "${copy.platformCommission} ${booking.commissionPct}% (${formatInr(booking.commissionInr)})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                when {
                    status == BookingStatus.PENDING || status == BookingStatus.CONFIRMED -> {
                        OutlinedButton(
                            onClick = onCancel,
                            enabled = !isSubmitting,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusError),
                            border = BorderStroke(1.dp, StatusError.copy(alpha = 0.4f)),
                            modifier = Modifier.testTag("cancel_booking_${booking.id}")
                        ) {
                            Text(copy.cancel)
                        }
                    }
                    status == BookingStatus.COMPLETED && !booking.reviewed -> {
                        Button(
                            onClick = onReview,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandEmerald),
                            modifier = Modifier.testTag("review_booking_${booking.id}")
                        ) {
                            Icon(Icons.Rounded.RateReview, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(copy.writeReview)
                        }
                    }
                    status == BookingStatus.COMPLETED && booking.reviewed -> {
                        Text(
                            text = copy.reviewedLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = BrandEmerald,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewDialog(
    booking: Booking,
    copy: LocalizedCopy,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (Long, String) -> Unit
) {
    var rating by remember { mutableLongStateOf(5L) }
    var comment by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "${copy.writeReview} · ${booking.proName}")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    (1L..5L).forEach { star ->
                        IconButton(
                            onClick = { rating = star },
                            modifier = Modifier.testTag("rating_star_$star")
                        ) {
                            Icon(
                                imageVector = if (star <= rating) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = "$star stars",
                                tint = StarAmber,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = comment,
                    onValueChange = {
                        comment = it
                        error = null
                    },
                    placeholder = { Text(copy.reviewPlaceholder) },
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("review_comment_input")
                )
                if (error != null) {
                    Text(
                        text = error.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusError
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (comment.trim().length < 3) {
                        error = "Please enter at least 3 characters."
                    } else {
                        onSubmit(rating, comment.trim())
                    }
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = BrandEmerald),
                modifier = Modifier.testTag("submit_review_button")
            ) {
                Text(copy.submitReview)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(copy.cancel)
            }
        }
    )
}
