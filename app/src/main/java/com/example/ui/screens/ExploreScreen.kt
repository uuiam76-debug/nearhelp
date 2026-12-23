package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddBusiness
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AndhraLocations
import com.example.data.AppLanguage
import com.example.data.LocalizedCopy
import com.example.data.ProfessionalProfile
import com.example.data.ServiceCategory
import com.example.data.UiState
import com.example.data.formatInr
import com.example.ui.components.AvatarCircle
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LanguageToggleChip
import com.example.ui.components.VerifiedPill
import com.example.ui.components.accentColor
import com.example.ui.components.containerColor
import com.example.ui.components.icon
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.BrandEmerald
import com.example.ui.theme.BrandEmeraldSoft
import com.example.ui.theme.CardOutline
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StarAmber
import java.util.Locale

@Composable
fun ExploreScreen(
    copy: LocalizedCopy,
    language: AppLanguage,
    searchQuery: String,
    selectedCategory: ServiceCategory?,
    selectedCity: String?,
    professionalsState: UiState<List<ProfessionalProfile>>,
    onSearchChange: (String) -> Unit,
    onCategorySelected: (ServiceCategory?) -> Unit,
    onCitySelected: (String?) -> Unit,
    onLanguageToggle: (AppLanguage) -> Unit,
    onProClick: (ProfessionalProfile) -> Unit,
    onRegisterProClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // Brand Header
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.img_nearhelp_icon),
                        contentDescription = copy.appName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = copy.appName,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = BrandEmerald,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = selectedCity ?: copy.regionBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandEmerald,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                LanguageToggleChip(currentLanguage = language, onToggle = onLanguageToggle)
            }
        }

        // Hero Banner
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, CardOutline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_banner),
                        contentDescription = copy.heroTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color(0xD80A2540)
                                    ),
                                    startY = 80f
                                )
                            )
                    )
                    Column(
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = BrandEmerald
                        ) {
                            Text(
                                text = copy.regionBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = copy.heroTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = copy.heroSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text(copy.searchPlaceholder) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = copy.searchPlaceholder,
                        tint = BrandBlue
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandBlue,
                    unfocusedBorderColor = CardOutline,
                    focusedContainerColor = PureWhite,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("explore_search_input")
            )
        }

        // Location Filter Chips (Kadapa & Andhra Pradesh)
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCity == null,
                        onClick = { onCitySelected(null) },
                        label = { Text(copy.allCities) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandBlueSoft,
                            selectedLabelColor = BrandBlue
                        ),
                        modifier = Modifier.testTag("city_chip_all")
                    )
                }
                items(AndhraLocations.cities, key = { it.name }) { city ->
                    FilterChip(
                        selected = selectedCity == city.name,
                        onClick = {
                            onCitySelected(if (selectedCity == city.name) null else city.name)
                        },
                        label = { Text(city.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandEmeraldSoft,
                            selectedLabelColor = BrandEmerald
                        ),
                        modifier = Modifier.testTag("city_chip_${city.name.lowercase()}")
                    )
                }
            }
        }

        // Service Categories Row
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = copy.categoriesTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (selectedCategory != null) {
                        TextButton(onClick = { onCategorySelected(null) }) {
                            Text(copy.allCategories)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(ServiceCategory.entries, key = { it.name }) { category ->
                        val isSelected = selectedCategory == category
                        Surface(
                            onClick = {
                                onCategorySelected(if (isSelected) null else category)
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) category.containerColor() else PureWhite,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) category.accentColor() else CardOutline
                            ),
                            modifier = Modifier
                                .width(104.dp)
                                .testTag("category_card_${category.name.lowercase()}")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(category.containerColor())
                                ) {
                                    Icon(
                                        imageVector = category.icon(),
                                        contentDescription = category.label(language),
                                        tint = category.accentColor(),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = category.label(language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Professionals Section Title
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = copy.professionalsTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                TextButton(
                    onClick = onRegisterProClick,
                    modifier = Modifier.testTag("explore_register_pro_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddBusiness,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(copy.registerAsPro)
                }
            }
        }

        // Professionals Live List
        when (professionalsState) {
            UiState.Loading -> {
                item {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp)
                    ) {
                        CircularProgressIndicator(color = BrandBlue)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.WorkOutline,
                        title = "Unable to load professionals",
                        subtitle = professionalsState.message,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
            is UiState.Success -> {
                val list = professionalsState.data
                if (list.isEmpty()) {
                    item {
                        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, CardOutline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_cat_services),
                                    contentDescription = copy.categoriesTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            EmptyStateCard(
                                icon = Icons.Rounded.WorkOutline,
                                title = copy.noProsTitle,
                                subtitle = copy.noProsSubtitle,
                                actionLabel = copy.registerAsPro,
                                onAction = onRegisterProClick,
                                actionTestTag = "empty_register_pro_button"
                            )
                        }
                    }
                } else {
                    items(list, key = { it.id }) { pro ->
                        ProfessionalCard(
                            pro = pro,
                            copy = copy,
                            language = language,
                            onClick = { onProClick(pro) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfessionalCard(
    pro: ProfessionalProfile,
    copy: LocalizedCopy,
    language: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, CardOutline),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("pro_card_${pro.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                AvatarCircle(
                    name = pro.businessName,
                    photoUrl = pro.photoUrl,
                    size = 54.dp,
                    tintColor = pro.parsedCategory.accentColor(),
                    backgroundColor = pro.parsedCategory.containerColor()
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = pro.businessName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (pro.verified) {
                            Spacer(modifier = Modifier.width(6.dp))
                            VerifiedPill(copy.verified)
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${pro.parsedCategory.label(language)} · ${pro.location}, AP",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatInr(pro.hourlyRateInr),
                        style = MaterialTheme.typography.titleMedium,
                        color = BrandBlue,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = copy.perHour,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (pro.bio.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = pro.bio,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Rating",
                            tint = StarAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        val ratingText = if (pro.reviewCount > 0L) {
                            String.format(Locale.US, "%.1f (%d)", pro.ratingAvg, pro.reviewCount)
                        } else {
                            "New"
                        }
                        Text(
                            text = ratingText,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = "${pro.experienceYears} ${copy.yrsExp}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${pro.completedJobs} ${copy.jobsDone}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (pro.available) BrandEmeraldSoft else MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Text(
                        text = if (pro.available) copy.available else copy.unavailable,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (pro.available) BrandEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
