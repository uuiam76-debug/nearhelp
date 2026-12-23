package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AndhraLocations
import com.example.data.AppLanguage
import com.example.data.Booking
import com.example.data.BookingStatus
import com.example.data.NearHelpRepository
import com.example.data.PlatformConfig
import com.example.data.ProfessionalProfile
import com.example.data.Review
import com.example.data.ServiceCategory
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.UserRole
import com.example.data.friendlyErrorMessage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class NearHelpViewModel(
    private val repository: NearHelpRepository,
    val currentUserId: String,
    val currentUserDisplayName: String,
    val currentUserEmail: String,
    val currentUserPhotoUrl: String?,
    val isEmailVerified: Boolean
) : ViewModel() {

    val isAdminBootstrap: Boolean =
        currentUserEmail.equals(AndhraLocations.ADMIN_EMAIL, ignoreCase = true) && isEmailVerified

    private val _selectedLanguage = MutableStateFlow(AppLanguage.EN)
    val selectedLanguage: StateFlow<AppLanguage> = _selectedLanguage.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<ServiceCategory?>(null)
    val selectedCategory: StateFlow<ServiceCategory?> = _selectedCategory.asStateFlow()

    private val _selectedCity = MutableStateFlow<String?>(null)
    val selectedCity: StateFlow<String?> = _selectedCity.asStateFlow()

    private val _selectedProForDetail = MutableStateFlow<ProfessionalProfile?>(null)
    val selectedProForDetail: StateFlow<ProfessionalProfile?> = _selectedProForDetail.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    val userProfile: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .map<UserProfile?, UiState<UserProfile?>> { profile ->
                if (profile != null) {
                    _selectedLanguage.value = profile.parsedLanguage
                }
                UiState.Success(profile)
            }
            .catch { error ->
                handleFlowError(error)?.let { emit(UiState.Error(it)) }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val professionals: StateFlow<UiState<List<ProfessionalProfile>>> =
        repository.observeProfessionals(currentUserId)
            .map<List<ProfessionalProfile>, UiState<List<ProfessionalProfile>>> { UiState.Success(it) }
            .catch { error ->
                handleFlowError(error)?.let { emit(UiState.Error(it)) }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val filteredProfessionals: StateFlow<UiState<List<ProfessionalProfile>>> = combine(
        professionals,
        _searchQuery,
        _selectedCategory,
        _selectedCity
    ) { state, query, category, city ->
        when (state) {
            is UiState.Success -> {
                val q = query.trim().lowercase()
                val filtered = state.data.filter { pro ->
                    val matchesCategory = category == null || pro.parsedCategory == category
                    val matchesCity = city == null || pro.location.equals(city, ignoreCase = true)
                    val matchesQuery = q.isEmpty() ||
                        pro.businessName.lowercase().contains(q) ||
                        pro.location.lowercase().contains(q) ||
                        pro.bio.lowercase().contains(q) ||
                        pro.parsedCategory.displayEn.lowercase().contains(q) ||
                        pro.skills.any { it.lowercase().contains(q) }
                    matchesCategory && matchesCity && matchesQuery
                }
                UiState.Success(filtered)
            }
            is UiState.Error -> state
            UiState.Loading -> UiState.Loading
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val myProListing: StateFlow<UiState<ProfessionalProfile?>> =
        repository.observeMyProfessionalListing(currentUserId)
            .map<ProfessionalProfile?, UiState<ProfessionalProfile?>> { UiState.Success(it) }
            .catch { error ->
                handleFlowError(error)?.let { emit(UiState.Error(it)) }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val customerBookings: StateFlow<UiState<List<Booking>>> =
        repository.observeCustomerBookings(currentUserId)
            .map<List<Booking>, UiState<List<Booking>>> { UiState.Success(it) }
            .catch { error ->
                handleFlowError(error)?.let { emit(UiState.Error(it)) }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val proBookings: StateFlow<UiState<List<Booking>>> =
        repository.observeProBookings(currentUserId)
            .map<List<Booking>, UiState<List<Booking>>> { UiState.Success(it) }
            .catch { error ->
                handleFlowError(error)?.let { emit(UiState.Error(it)) }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val isAdminUser: StateFlow<Boolean> = userProfile.map { state ->
        isAdminBootstrap || (state is UiState.Success && state.data?.parsedRole == UserRole.ADMIN)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), isAdminBootstrap)

    val adminBookings: StateFlow<UiState<List<Booking>>> = isAdminUser
        .flatMapLatest { admin ->
            if (!admin) flowOf(UiState.Success(emptyList()))
            else repository.observeAllBookingsForAdmin(currentUserId)
                .map<List<Booking>, UiState<List<Booking>>> { UiState.Success(it) }
                .catch { error ->
                    handleFlowError(error)?.let { emit(UiState.Error(it)) }
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val platformConfig: StateFlow<PlatformConfig> =
        repository.observePlatformConfig(currentUserId)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(PlatformConfig())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), PlatformConfig())

    val selectedProReviews: StateFlow<UiState<List<Review>>> = _selectedProForDetail
        .flatMapLatest { pro ->
            if (pro == null || pro.id.isBlank()) flowOf(UiState.Success(emptyList()))
            else repository.observeReviewsForPro(pro.id, currentUserId)
                .map<List<Review>, UiState<List<Review>>> { UiState.Success(it) }
                .catch { error ->
                    handleFlowError(error)?.let { emit(UiState.Error(it)) }
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Success(emptyList()))

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(
                displayName = currentUserDisplayName,
                email = currentUserEmail,
                photoUrl = currentUserPhotoUrl,
                isAdminBootstrap = isAdminBootstrap
            ).onFailure { error ->
                _snackbarMessage.value = friendlyErrorMessage(error, "Could not sync user profile.")
            }
        }
    }

    fun updateSearchQuery(value: String) { _searchQuery.value = value }
    fun selectCategory(category: ServiceCategory?) { _selectedCategory.value = category }
    fun selectCity(city: String?) { _selectedCity.value = city }
    fun openProfessionalDetail(pro: ProfessionalProfile) { _selectedProForDetail.value = pro }
    fun closeProfessionalDetail() { _selectedProForDetail.value = null }
    fun consumeSnackbar() { _snackbarMessage.value = null }

    fun switchLanguage(language: AppLanguage) {
        _selectedLanguage.value = language
        viewModelScope.launch {
            repository.updateLanguage(currentUserId, language)
                .onFailure { error ->
                    _snackbarMessage.value = friendlyErrorMessage(error, "Failed to update language.")
                }
        }
    }

    fun saveProfile(
        displayName: String,
        phone: String?,
        location: String,
        role: UserRole,
        language: AppLanguage,
        photoUri: String?
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            repository.updateUserProfile(
                userId = currentUserId,
                displayName = displayName,
                phone = phone,
                location = location,
                role = role,
                language = language,
                photoUri = photoUri,
                isAdmin = isAdminUser.value
            ).onSuccess {
                _selectedLanguage.value = language
                _snackbarMessage.value = "Profile saved."
            }.onFailure { error ->
                _snackbarMessage.value = friendlyErrorMessage(error, "Could not save profile.")
            }
            _isSubmitting.value = false
        }
    }

    fun saveProfessionalListing(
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
        photoUrl: String?,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val skills = skillsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            repository.saveProfessionalListing(
                existingProId = existingProId,
                businessName = businessName,
                category = category,
                location = location,
                hourlyRateInr = hourlyRateInr,
                experienceYears = experienceYears,
                serviceRadiusKm = serviceRadiusKm,
                bio = bio,
                skills = skills,
                available = available,
                photoUrl = photoUrl
            ).onSuccess {
                _snackbarMessage.value = if (existingProId.isNullOrBlank()) {
                    "Service listing published live!"
                } else {
                    "Service listing updated."
                }
                onSaved()
            }.onFailure { error ->
                _snackbarMessage.value = friendlyErrorMessage(error, "Failed to save listing.")
            }
            _isSubmitting.value = false
        }
    }

    fun createBooking(
        professional: ProfessionalProfile,
        addressNote: String,
        serviceDate: String,
        timeSlot: String,
        hoursBooked: Long,
        notes: String?,
        onBooked: () -> Unit
    ) {
        val currentName = (userProfile.value as? UiState.Success)?.data?.displayName
            ?.takeIf { it.isNotBlank() } ?: currentUserDisplayName
        viewModelScope.launch {
            _isSubmitting.value = true
            repository.createBooking(
                customerName = currentName,
                professional = professional,
                addressNote = addressNote,
                serviceDate = serviceDate,
                timeSlot = timeSlot,
                hoursBooked = hoursBooked,
                notes = notes,
                config = platformConfig.value
            ).onSuccess {
                _snackbarMessage.value = "Booking request saved for ${professional.businessName}."
                onBooked()
            }.onFailure { error ->
                _snackbarMessage.value = friendlyErrorMessage(error, "Could not create booking.")
            }
            _isSubmitting.value = false
        }
    }

    fun updateBookingStatus(booking: Booking, status: BookingStatus) {
        viewModelScope.launch {
            _isSubmitting.value = true
            repository.updateBookingStatus(booking, status)
                .onSuccess {
                    _snackbarMessage.value = "Booking updated to ${status.displayEn}."
                }
                .onFailure { error ->
                    _snackbarMessage.value = friendlyErrorMessage(error, "Could not update booking status.")
                }
            _isSubmitting.value = false
        }
    }

    fun submitReview(booking: Booking, rating: Long, comment: String, onDone: () -> Unit) {
        val currentName = (userProfile.value as? UiState.Success)?.data?.displayName
            ?.takeIf { it.isNotBlank() } ?: currentUserDisplayName
        viewModelScope.launch {
            _isSubmitting.value = true
            repository.submitReview(
                booking = booking,
                customerName = currentName,
                rating = rating,
                comment = comment
            ).onSuccess {
                _snackbarMessage.value = "Thank you! Your review has been published."
                onDone()
            }.onFailure { error ->
                _snackbarMessage.value = friendlyErrorMessage(error, "Could not submit review.")
            }
            _isSubmitting.value = false
        }
    }

    fun toggleProfessionalVerification(pro: ProfessionalProfile) {
        viewModelScope.launch {
            repository.setProfessionalVerified(pro.id, !pro.verified)
                .onSuccess {
                    _snackbarMessage.value = if (!pro.verified) {
                        "${pro.businessName} verified."
                    } else {
                        "Verification revoked for ${pro.businessName}."
                    }
                }
                .onFailure { error ->
                    _snackbarMessage.value = friendlyErrorMessage(error, "Failed to update verification.")
                }
        }
    }

    fun saveCommissionConfig(
        defaultCommissionPct: Double,
        minimumBookingInr: Double,
        platformFeeInr: Double
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            repository.savePlatformConfig(
                defaultCommissionPct = defaultCommissionPct,
                minimumBookingInr = minimumBookingInr,
                platformFeeInr = platformFeeInr
            ).onSuccess {
                _snackbarMessage.value = "Commission settings saved."
            }.onFailure { error ->
                _snackbarMessage.value = friendlyErrorMessage(error, "Failed to save commission settings.")
            }
            _isSubmitting.value = false
        }
    }

    private fun handleFlowError(error: Throwable): String? {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        return friendlyErrorMessage(firestoreError ?: error, "Failed to load data.")
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5000L
    }
}
