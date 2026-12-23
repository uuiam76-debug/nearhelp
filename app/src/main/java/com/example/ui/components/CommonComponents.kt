package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Carpenter
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.FormatPaint
import androidx.compose.material.icons.rounded.Plumbing
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AppLanguage
import com.example.data.BookingStatus
import com.example.data.ServiceCategory
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.BrandEmerald
import com.example.ui.theme.BrandEmeraldSoft
import com.example.ui.theme.CardOutline
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusErrorBg
import com.example.ui.theme.StatusInfoBg
import com.example.ui.theme.StatusInfoInk
import com.example.ui.theme.StatusWarningBg
import com.example.ui.theme.StatusWarningInk

fun ServiceCategory.icon(): ImageVector = when (this) {
    ServiceCategory.ELECTRICIAN -> Icons.Rounded.Bolt
    ServiceCategory.PLUMBER -> Icons.Rounded.Plumbing
    ServiceCategory.CLEANING -> Icons.Rounded.CleaningServices
    ServiceCategory.AC_REPAIR -> Icons.Rounded.AcUnit
    ServiceCategory.CARPENTRY -> Icons.Rounded.Carpenter
    ServiceCategory.PAINTING -> Icons.Rounded.FormatPaint
    ServiceCategory.APPLIANCE -> Icons.Rounded.Build
    ServiceCategory.PEST_CONTROL -> Icons.Rounded.BugReport
}

fun ServiceCategory.accentColor(): Color = when (this) {
    ServiceCategory.ELECTRICIAN, ServiceCategory.AC_REPAIR, ServiceCategory.APPLIANCE, ServiceCategory.PAINTING -> BrandBlue
    ServiceCategory.PLUMBER, ServiceCategory.CLEANING, ServiceCategory.CARPENTRY, ServiceCategory.PEST_CONTROL -> BrandEmerald
}

fun ServiceCategory.containerColor(): Color = when (this) {
    ServiceCategory.ELECTRICIAN, ServiceCategory.AC_REPAIR, ServiceCategory.APPLIANCE, ServiceCategory.PAINTING -> BrandBlueSoft
    ServiceCategory.PLUMBER, ServiceCategory.CLEANING, ServiceCategory.CARPENTRY, ServiceCategory.PEST_CONTROL -> BrandEmeraldSoft
}

@Composable
fun LanguageToggleChip(
    currentLanguage: AppLanguage,
    onToggle: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    val next = if (currentLanguage == AppLanguage.EN) AppLanguage.ML else AppLanguage.EN
    Surface(
        onClick = { onToggle(next) },
        shape = RoundedCornerShape(999.dp),
        color = BrandBlueSoft,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.testTag("language_toggle_button")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = if (currentLanguage == AppLanguage.EN) "EN · മലയാളം" else "മലയാളം · EN",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = BrandBlue
            )
        }
    }
}

@Composable
fun BookingStatusBadge(status: BookingStatus, language: AppLanguage) {
    val (bg, ink) = when (status) {
        BookingStatus.PENDING -> StatusWarningBg to StatusWarningInk
        BookingStatus.CONFIRMED -> StatusInfoBg to StatusInfoInk
        BookingStatus.IN_PROGRESS -> BrandBlueSoft to BrandBlue
        BookingStatus.COMPLETED -> BrandEmeraldSoft to BrandEmerald
        BookingStatus.CANCELLED -> StatusErrorBg to StatusError
    }
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bg
    ) {
        Text(
            text = status.label(language),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = ink,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun VerifiedPill(label: String) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = BrandEmeraldSoft
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Verified,
                contentDescription = label,
                tint = BrandEmerald,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = BrandEmerald,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun AvatarCircle(
    name: String,
    photoUrl: String?,
    size: Dp = 48.dp,
    tintColor: Color = BrandBlue,
    backgroundColor: Color = BrandBlueSoft
) {
    if (!photoUrl.isNullOrBlank()) {
        AsyncImage(
            model = photoUrl,
            contentDescription = "$name avatar",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(backgroundColor)
        )
    } else {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(backgroundColor)
        ) {
            val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "N"
            Text(
                text = initial,
                style = MaterialTheme.typography.titleMedium,
                color = tintColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun MetricDashboardCard(
    title: String,
    value: String,
    accent: Color,
    container: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, CardOutline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(container)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    actionTestTag: String = "empty_state_action",
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, CardOutline)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(BrandBlueSoft)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = BrandBlue,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onAction,
                    modifier = Modifier.testTag(actionTestTag)
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}
