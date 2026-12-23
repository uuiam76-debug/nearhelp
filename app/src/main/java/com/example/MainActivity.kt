package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.NearHelpRepository
import com.example.data.performSignOut
import com.example.data.stringsFor
import com.example.ui.NearHelpViewModel
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BookingsScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.ProDashboardScreen
import com.example.ui.screens.ProfessionalDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.NearHelpTheme
import com.example.ui.theme.PureWhite
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NearHelpTheme {
                NearHelpApp()
            }
        }
    }
}

private enum class MainTab(
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    EXPLORE("explore", Icons.Rounded.Explore, Icons.Outlined.Explore),
    BOOKINGS("bookings", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
    PRO("pro", Icons.Rounded.Work, Icons.Outlined.WorkOutline),
    ADMIN("admin", Icons.Rounded.AdminPanelSettings, Icons.Outlined.AdminPanelSettings),
    PROFILE("profile", Icons.Rounded.Person, Icons.Outlined.PersonOutline)
}

@Composable
private fun NearHelpApp() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedWorkspace(user = user)
        }
    }
}

@Composable
private fun AuthenticatedWorkspace(user: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: NearHelpViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                NearHelpViewModel(
                    repository = NearHelpRepository(db),
                    currentUserId = user.uid,
                    currentUserDisplayName = user.displayName ?: "NearHelp User",
                    currentUserEmail = user.email.orEmpty(),
                    currentUserPhotoUrl = user.photoUrl?.toString(),
                    isEmailVerified = user.isEmailVerified
                )
            }
        }
    )

    val language by vm.selectedLanguage.collectAsStateWithLifecycle()
    val copy = stringsFor(language)
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by vm.selectedCategory.collectAsStateWithLifecycle()
    val selectedCity by vm.selectedCity.collectAsStateWithLifecycle()
    val professionalsState by vm.professionals.collectAsStateWithLifecycle()
    val filteredProsState by vm.filteredProfessionals.collectAsStateWithLifecycle()
    val userProfileState by vm.userProfile.collectAsStateWithLifecycle()
    val myProListingState by vm.myProListing.collectAsStateWithLifecycle()
    val customerBookingsState by vm.customerBookings.collectAsStateWithLifecycle()
    val proBookingsState by vm.proBookings.collectAsStateWithLifecycle()
    val adminBookingsState by vm.adminBookings.collectAsStateWithLifecycle()
    val isAdmin by vm.isAdminUser.collectAsStateWithLifecycle()
    val config by vm.platformConfig.collectAsStateWithLifecycle()
    val selectedPro by vm.selectedProForDetail.collectAsStateWithLifecycle()
    val selectedProReviews by vm.selectedProReviews.collectAsStateWithLifecycle()
    val isSubmitting by vm.isSubmitting.collectAsStateWithLifecycle()
    val snackbarMsg by vm.snackbarMessage.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(MainTab.EXPLORE) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMsg) {
        val msg = snackbarMsg
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.consumeSnackbar()
        }
    }

    val tabs = remember(isAdmin) {
        if (isAdmin) MainTab.entries
        else listOf(MainTab.EXPLORE, MainTab.BOOKINGS, MainTab.PRO, MainTab.PROFILE)
    }

    fun tabLabel(tab: MainTab): String = when (tab) {
        MainTab.EXPLORE -> copy.navExplore
        MainTab.BOOKINGS -> copy.navBookings
        MainTab.PRO -> copy.navPro
        MainTab.ADMIN -> copy.navAdmin
        MainTab.PROFILE -> copy.navProfile
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
    ) {
        val isWide = maxWidth >= 600.dp

        val activePro = selectedPro
        if (activePro != null) {
            Scaffold(
                containerColor = PureWhite,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) }
            ) { innerPadding ->
                ProfessionalDetailScreen(
                    pro = activePro,
                    currentUserId = user.uid,
                    reviewsState = selectedProReviews,
                    config = config,
                    copy = copy,
                    language = language,
                    isSubmitting = isSubmitting,
                    onBack = { vm.closeProfessionalDetail() },
                    onBookSubmit = { address, date, slot, hours, notes ->
                        vm.createBooking(
                            professional = activePro,
                            addressNote = address,
                            serviceDate = date,
                            timeSlot = slot,
                            hoursBooked = hours,
                            notes = notes,
                            onBooked = {
                                vm.closeProfessionalDetail()
                                activeTab = MainTab.BOOKINGS
                            }
                        )
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        } else {
            Scaffold(
                containerColor = PureWhite,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!isWide) {
                        NavigationBar(
                            containerColor = PureWhite,
                            tonalElevation = 0.dp,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            tabs.forEach { tab ->
                                val selected = activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { activeTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tabLabel(tab)
                                        )
                                    },
                                    label = { Text(tabLabel(tab), maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = BrandBlue,
                                        selectedTextColor = BrandBlue,
                                        indicatorColor = BrandBlueSoft
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isWide) {
                        NavigationRail(containerColor = PureWhite) {
                            tabs.forEach { tab ->
                                val selected = activeTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { activeTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tabLabel(tab)
                                        )
                                    },
                                    label = { Text(tabLabel(tab)) },
                                    modifier = Modifier.testTag("rail_${tab.route}")
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (activeTab) {
                            MainTab.EXPLORE -> ExploreScreen(
                                copy = copy,
                                language = language,
                                searchQuery = searchQuery,
                                selectedCategory = selectedCategory,
                                selectedCity = selectedCity,
                                professionalsState = filteredProsState,
                                onSearchChange = vm::updateSearchQuery,
                                onCategorySelected = vm::selectCategory,
                                onCitySelected = vm::selectCity,
                                onLanguageToggle = vm::switchLanguage,
                                onProClick = vm::openProfessionalDetail,
                                onRegisterProClick = { activeTab = MainTab.PRO }
                            )
                            MainTab.BOOKINGS -> BookingsScreen(
                                copy = copy,
                                language = language,
                                bookingsState = customerBookingsState,
                                isSubmitting = isSubmitting,
                                onCancelBooking = { booking ->
                                    vm.updateBookingStatus(booking, com.example.data.BookingStatus.CANCELLED)
                                },
                                onSubmitReview = vm::submitReview,
                                onExploreClick = { activeTab = MainTab.EXPLORE }
                            )
                            MainTab.PRO -> ProDashboardScreen(
                                copy = copy,
                                language = language,
                                myListingState = myProListingState,
                                proBookingsState = proBookingsState,
                                isSubmitting = isSubmitting,
                                defaultPhotoUrl = user.photoUrl?.toString(),
                                onSaveListing = { existingId, name, cat, city, rate, exp, rad, bio, skills, avail, photo ->
                                    vm.saveProfessionalListing(
                                        existingProId = existingId,
                                        businessName = name,
                                        category = cat,
                                        location = city,
                                        hourlyRateInr = rate,
                                        experienceYears = exp,
                                        serviceRadiusKm = rad,
                                        bio = bio,
                                        skillsText = skills,
                                        available = avail,
                                        photoUrl = photo
                                    )
                                },
                                onUpdateBookingStatus = vm::updateBookingStatus
                            )
                            MainTab.ADMIN -> AdminDashboardScreen(
                                copy = copy,
                                language = language,
                                professionalsState = professionalsState,
                                bookingsState = adminBookingsState,
                                config = config,
                                isSubmitting = isSubmitting,
                                onToggleVerification = vm::toggleProfessionalVerification,
                                onSaveConfig = vm::saveCommissionConfig
                            )
                            MainTab.PROFILE -> ProfileScreen(
                                copy = copy,
                                language = language,
                                isAdmin = isAdmin,
                                fallbackName = user.displayName ?: "NearHelp User",
                                fallbackEmail = user.email.orEmpty(),
                                fallbackPhotoUrl = user.photoUrl?.toString(),
                                profileState = userProfileState,
                                isSubmitting = isSubmitting,
                                onSaveProfile = vm::saveProfile,
                                onLanguageChange = vm::switchLanguage,
                                onSignOut = {
                                    performSignOut(
                                        credentialManager = credentialManager,
                                        scope = scope
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
