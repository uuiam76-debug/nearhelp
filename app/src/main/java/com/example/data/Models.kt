package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.NumberFormat
import java.util.Locale

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class AppLanguage(val code: String, val label: String) {
    EN("en", "English"),
    ML("ml", "മലയാളം");

    companion object {
        fun fromCode(raw: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: EN
    }
}

enum class UserRole {
    CUSTOMER,
    PROFESSIONAL,
    ADMIN;

    companion object {
        fun fromRaw(raw: String?): UserRole =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: CUSTOMER
    }
}

enum class ServiceCategory(val displayEn: String, val displayMl: String) {
    ELECTRICIAN("Electrician", "ഇലക്ട്രീഷ്യൻ"),
    PLUMBER("Plumber", "പ്ലംബർ"),
    CLEANING("Home Cleaning", "വീട് ശുചീകരണം"),
    AC_REPAIR("AC & Cooling", "എസി & കൂളിംഗ്"),
    CARPENTRY("Carpentry", "ആശാരിപ്പണി"),
    PAINTING("Painting", "പെയിന്റിംഗ്"),
    APPLIANCE("Appliance Repair", "ഉപകരണ റിപ്പയർ"),
    PEST_CONTROL("Pest Control", "കീടനിയന്ത്രണം");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.ML) displayMl else displayEn

    companion object {
        fun fromRaw(raw: String?): ServiceCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ELECTRICIAN
    }
}

enum class BookingStatus(val displayEn: String, val displayMl: String) {
    PENDING("Pending", "തീർപ്പുകൽപ്പിച്ചിട്ടില്ല"),
    CONFIRMED("Confirmed", "സ്ഥിരീകരിച്ചു"),
    IN_PROGRESS("In Progress", "നടന്നുകൊണ്ടിരിക്കുന്നു"),
    COMPLETED("Completed", "പൂർത്തിയായി"),
    CANCELLED("Cancelled", "റദ്ദാക്കി");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.ML) displayMl else displayEn

    companion object {
        fun fromRaw(raw: String?): BookingStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

data class AndhraCity(
    val name: String,
    val district: String,
    val state: String = "Andhra Pradesh"
)

object AndhraLocations {
    const val DEFAULT_STATE = "Andhra Pradesh"
    const val DEFAULT_CITY = "Kadapa"
    const val REGION_LABEL = "Kadapa & Andhra Pradesh"
    const val ADMIN_EMAIL = "uuiam76@gmail.com"

    val cities = listOf(
        AndhraCity("Kadapa", "Kadapa"),
        AndhraCity("Proddatur", "Kadapa"),
        AndhraCity("Pulivendula", "Kadapa"),
        AndhraCity("Jammalamadugu", "Kadapa"),
        AndhraCity("Badvel", "Kadapa"),
        AndhraCity("Mydukur", "Kadapa"),
        AndhraCity("Kamalapuram", "Kadapa"),
        AndhraCity("Yerraguntla", "Kadapa"),
        AndhraCity("Rajampet", "Annamayya"),
        AndhraCity("Rayachoti", "Annamayya"),
        AndhraCity("Tirupati", "Tirupati"),
        AndhraCity("Kurnool", "Kurnool"),
        AndhraCity("Nellore", "Nellore"),
        AndhraCity("Anantapur", "Anantapur"),
        AndhraCity("Vijayawada", "NTR")
    )

    val timeSlots = listOf(
        "08:00 AM",
        "10:00 AM",
        "12:00 PM",
        "02:30 PM",
        "04:30 PM",
        "06:30 PM"
    )

    fun districtFor(cityName: String): String =
        cities.firstOrNull { it.name.equals(cityName, ignoreCase = true) }?.district ?: "Kadapa"
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String? = null,
    val role: String = UserRole.CUSTOMER.name,
    val location: String = AndhraLocations.DEFAULT_CITY,
    val state: String = AndhraLocations.DEFAULT_STATE,
    val language: String = AppLanguage.EN.code,
    val photoUri: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedRole: UserRole get() = UserRole.fromRaw(role)
    val parsedLanguage: AppLanguage get() = AppLanguage.fromCode(language)
}

@Keep
@IgnoreExtraProperties
data class ProfessionalProfile(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val businessName: String = "",
    val category: String = ServiceCategory.ELECTRICIAN.name,
    val location: String = AndhraLocations.DEFAULT_CITY,
    val district: String = "Kadapa",
    val state: String = AndhraLocations.DEFAULT_STATE,
    val hourlyRateInr: Long = 350L,
    val experienceYears: Long = 1L,
    val bio: String = "",
    val skills: List<String> = emptyList(),
    val available: Boolean = true,
    val verified: Boolean = false,
    val ratingAvg: Double = 0.0,
    val reviewCount: Long = 0L,
    val completedJobs: Long = 0L,
    val serviceRadiusKm: Long = 15L,
    val photoUrl: String? = null,
    val commissionOverridePct: Double? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedCategory: ServiceCategory get() = ServiceCategory.fromRaw(category)
}

@Keep
@IgnoreExtraProperties
data class Booking(
    @DocumentId val id: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val proId: String = "",
    val proOwnerId: String = "",
    val proName: String = "",
    val category: String = ServiceCategory.ELECTRICIAN.name,
    val location: String = AndhraLocations.DEFAULT_CITY,
    val addressNote: String = "",
    val serviceDate: String = "",
    val timeSlot: String = "",
    val hoursBooked: Long = 1L,
    val baseAmountInr: Double = 0.0,
    val commissionPct: Double = 10.0,
    val commissionInr: Double = 0.0,
    val proPayoutInr: Double = 0.0,
    val notes: String? = null,
    val status: String = BookingStatus.PENDING.name,
    val reviewed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedCategory: ServiceCategory get() = ServiceCategory.fromRaw(category)
    val parsedStatus: BookingStatus get() = BookingStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class Review(
    @DocumentId val id: String = "",
    val bookingId: String = "",
    val proId: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val rating: Long = 5L,
    val comment: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PlatformConfig(
    @DocumentId val id: String = "",
    val defaultCommissionPct: Double = 10.0,
    val minimumBookingInr: Double = 249.0,
    val platformFeeInr: Double = 0.0,
    val regionName: String = AndhraLocations.REGION_LABEL,
    val currencyCode: String = "INR",
    val supportEmail: String = AndhraLocations.ADMIN_EMAIL,
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

fun formatInr(amount: Double): String {
    val locale = Locale("en", "IN")
    val formatter = NumberFormat.getCurrencyInstance(locale).apply {
        maximumFractionDigits = if (amount % 1.0 == 0.0) 0 else 2
        minimumFractionDigits = 0
    }
    return formatter.format(amount)
}

fun formatInr(amount: Long): String = formatInr(amount.toDouble())
