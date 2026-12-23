package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.roundToLong

class NearHelpRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    // --- User Profile ---
    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamError(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(
        displayName: String,
        email: String,
        photoUrl: String?,
        isAdminBootstrap: Boolean
    ): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val safeName = displayName.trim().ifBlank { "NearHelp Member" }.take(80)
                val safeEmail = email.trim().ifBlank { "unknown@nearhelp.in" }.take(120)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "role" to if (isAdminBootstrap) UserRole.ADMIN.name else UserRole.CUSTOMER.name,
                    "location" to AndhraLocations.DEFAULT_CITY,
                    "state" to AndhraLocations.DEFAULT_STATE,
                    "language" to AppLanguage.EN.code,
                    "photoUri" to photoUrl?.take(500),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        userId: String,
        displayName: String,
        phone: String?,
        location: String,
        role: UserRole,
        language: AppLanguage,
        photoUri: String?,
        isAdmin: Boolean
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId || isAdmin) { "Cannot edit another user's profile." }
            val cleanName = displayName.trim()
            require(cleanName.length in 1..80) { "Name must be 1 to 80 characters." }
            require(location.trim().length in 2..80) { "Please select a valid city." }
            val cleanPhone = phone?.trim()?.takeIf { it.isNotEmpty() }
            if (cleanPhone != null) {
                require(cleanPhone.length <= 20) { "Phone number is too long." }
            }
            val safeRole = if (role == UserRole.ADMIN && !isAdmin) UserRole.CUSTOMER else role
            val updates = mutableMapOf<String, Any>(
                "displayName" to cleanName,
                "location" to location.trim(),
                "state" to AndhraLocations.DEFAULT_STATE,
                "role" to safeRole.name,
                "language" to language.code,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanPhone != null) updates["phone"] = cleanPhone
            val cleanPhoto = photoUri?.trim()?.takeIf { it.isNotEmpty() && it.length <= 500 }
            if (cleanPhoto != null) updates["photoUri"] = cleanPhoto

            db.collection("users").document(userId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateLanguage(userId: String, language: AppLanguage): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Unauthorized language update." }
            db.collection("users").document(userId).update(
                mapOf(
                    "language" to language.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Professionals Directory (No PII, Scoped to Andhra Pradesh) ---
    fun observeProfessionals(currentUserId: String): Flow<List<ProfessionalProfile>> = flow {
        val path = "professionals"
        emitAll(
            db.collection(path)
                .whereEqualTo("state", AndhraLocations.DEFAULT_STATE)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ProfessionalProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<ProfessionalProfile> { it.verified }
                            .thenByDescending { it.ratingAvg }
                            .thenByDescending { it.completedJobs }
                    )
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, currentUserId)
                    throw error
                }
        )
    }

    fun observeMyProfessionalListing(ownerId: String): Flow<ProfessionalProfile?> = flow {
        val path = "professionals"
        emitAll(
            db.collection(path)
                .whereEqualTo("ownerId", ownerId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ProfessionalProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).firstOrNull()
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, ownerId)
                    throw error
                }
        )
    }

    suspend fun saveProfessionalListing(
        existingProId: String?,
        businessName: String,
        category: ServiceCategory,
        location: String,
        hourlyRateInr: Long,
        experienceYears: Long,
        serviceRadiusKm: Long,
        bio: String,
        skills: List<String>,
        available: Boolean,
        photoUrl: String?
    ): Result<String> {
        var path = "professionals"
        return try {
            val uid = requireUserId()
            val cleanName = businessName.trim()
            require(cleanName.length in 2..80) { "Business name must be 2 to 80 characters." }
            require(hourlyRateInr in 50L..25000L) { "Hourly rate must be between ₹50 and ₹25,000." }
            require(experienceYears in 0L..60L) { "Experience must be 0 to 60 years." }
            require(serviceRadiusKm in 1L..100L) { "Service radius must be 1 to 100 km." }
            val cleanBio = bio.trim().take(600)
            val cleanSkills = skills.map { it.trim().take(40) }.filter { it.isNotEmpty() }.take(10)
            val district = AndhraLocations.districtFor(location)

            val docRef = if (!existingProId.isNullOrBlank()) {
                db.collection("professionals").document(existingProId)
            } else {
                db.collection("professionals").document(uid)
            }
            path = docRef.path

            val existing = docRef.get().await()
            if (existing.exists()) {
                val updates = mutableMapOf<String, Any>(
                    "businessName" to cleanName,
                    "category" to category.name,
                    "location" to location,
                    "district" to district,
                    "state" to AndhraLocations.DEFAULT_STATE,
                    "hourlyRateInr" to hourlyRateInr,
                    "experienceYears" to experienceYears,
                    "serviceRadiusKm" to serviceRadiusKm,
                    "bio" to cleanBio,
                    "skills" to cleanSkills,
                    "available" to available,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                val cleanPhoto = photoUrl?.trim()?.takeIf { it.isNotEmpty() && it.length <= 500 }
                if (cleanPhoto != null) updates["photoUrl"] = cleanPhoto
                docRef.update(updates).await()
            } else {
                val payload = mapOf(
                    "ownerId" to uid,
                    "businessName" to cleanName,
                    "category" to category.name,
                    "location" to location,
                    "district" to district,
                    "state" to AndhraLocations.DEFAULT_STATE,
                    "hourlyRateInr" to hourlyRateInr,
                    "experienceYears" to experienceYears,
                    "serviceRadiusKm" to serviceRadiusKm,
                    "bio" to cleanBio,
                    "skills" to cleanSkills,
                    "available" to available,
                    "verified" to false,
                    "ratingAvg" to 0.0,
                    "reviewCount" to 0L,
                    "completedJobs" to 0L,
                    "photoUrl" to photoUrl?.trim()?.takeIf { it.isNotEmpty() && it.length <= 500 },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
                // Also switch user role to PROFESSIONAL if they aren't admin
                val userDoc = db.collection("users").document(uid).get().await()
                val currentRole = userDoc.getString("role")
                if (currentRole == UserRole.CUSTOMER.name) {
                    db.collection("users").document(uid).update(
                        mapOf(
                            "role" to UserRole.PROFESSIONAL.name,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun setProfessionalVerified(proId: String, verified: Boolean): Result<Unit> {
        val path = "professionals/$proId"
        return try {
            requireUserId()
            db.collection("professionals").document(proId).update(
                mapOf(
                    "verified" to verified,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Bookings ---
    fun observeCustomerBookings(customerId: String): Flow<List<Booking>> = flow {
        val path = "bookings"
        emitAll(
            db.collection(path)
                .whereEqualTo("customerId", customerId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Booking::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, customerId)
                    throw error
                }
        )
    }

    fun observeProBookings(proOwnerId: String): Flow<List<Booking>> = flow {
        val path = "bookings"
        emitAll(
            db.collection(path)
                .whereEqualTo("proOwnerId", proOwnerId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Booking::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, proOwnerId)
                    throw error
                }
        )
    }

    fun observeAllBookingsForAdmin(adminUid: String): Flow<List<Booking>> = flow {
        val path = "bookings"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Booking::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, adminUid)
                    throw error
                }
        )
    }

    suspend fun createBooking(
        customerName: String,
        professional: ProfessionalProfile,
        addressNote: String,
        serviceDate: String,
        timeSlot: String,
        hoursBooked: Long,
        notes: String?,
        config: PlatformConfig
    ): Result<String> {
        var path = "bookings"
        return try {
            val uid = requireUserId()
            require(professional.id.isNotBlank()) { "Invalid professional listing." }
            require(professional.ownerId.isNotBlank()) { "Invalid professional owner." }
            require(professional.ownerId != uid) { "You cannot book your own listing." }
            val cleanAddress = addressNote.trim()
            require(cleanAddress.length in 3..300) { "Please enter your address and landmark (3–300 chars)." }
            val cleanDate = serviceDate.trim()
            require(cleanDate.length in 8..20) { "Please enter a valid date (YYYY-MM-DD)." }
            require(hoursBooked in 1L..24L) { "Estimated hours must be between 1 and 24." }

            val baseAmount = (professional.hourlyRateInr * hoursBooked).toDouble()
                .coerceAtLeast(config.minimumBookingInr)
            val commissionPct = (professional.commissionOverridePct ?: config.defaultCommissionPct)
                .coerceIn(0.0, 40.0)
            val commissionInr = ((baseAmount * commissionPct / 100.0) * 100.0).roundToLong() / 100.0
            val proPayoutInr = (baseAmount - commissionInr).coerceAtLeast(0.0)

            val docRef = db.collection("bookings").document()
            path = docRef.path
            val payload = mapOf(
                "customerId" to uid,
                "customerName" to customerName.trim().ifBlank { "Customer" }.take(80),
                "proId" to professional.id,
                "proOwnerId" to professional.ownerId,
                "proName" to professional.businessName.take(80),
                "category" to professional.category,
                "location" to professional.location.take(80),
                "addressNote" to cleanAddress,
                "serviceDate" to cleanDate,
                "timeSlot" to timeSlot.take(30),
                "hoursBooked" to hoursBooked,
                "baseAmountInr" to baseAmount,
                "commissionPct" to commissionPct,
                "commissionInr" to commissionInr,
                "proPayoutInr" to proPayoutInr,
                "notes" to notes?.trim()?.takeIf { it.isNotEmpty() }?.take(400),
                "status" to BookingStatus.PENDING.name,
                "reviewed" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateBookingStatus(
        booking: Booking,
        newStatus: BookingStatus
    ): Result<Unit> {
        val path = "bookings/${booking.id}"
        return try {
            val uid = requireUserId()
            require(booking.id.isNotBlank()) { "Invalid booking ID." }
            val bookingRef = db.collection("bookings").document(booking.id)
            if (newStatus == BookingStatus.COMPLETED && booking.proOwnerId == uid) {
                val proRef = db.collection("professionals").document(booking.proId)
                val batch = db.batch()
                batch.update(
                    bookingRef,
                    mapOf(
                        "status" to newStatus.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    proRef,
                    mapOf(
                        "completedJobs" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
            } else {
                bookingRef.update(
                    mapOf(
                        "status" to newStatus.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Reviews ---
    fun observeReviewsForPro(proId: String, currentUserId: String): Flow<List<Review>> = flow {
        val path = "reviews"
        emitAll(
            db.collection(path)
                .whereEqualTo("proId", proId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Review::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, currentUserId)
                    throw error
                }
        )
    }

    suspend fun submitReview(
        booking: Booking,
        customerName: String,
        rating: Long,
        comment: String
    ): Result<Unit> {
        var path = "reviews"
        return try {
            val uid = requireUserId()
            require(booking.status == BookingStatus.COMPLETED.name) { "You can only review completed bookings." }
            require(!booking.reviewed) { "This booking has already been reviewed." }
            require(rating in 1L..5L) { "Rating must be 1 to 5 stars." }
            val cleanComment = comment.trim()
            require(cleanComment.length in 3..500) { "Please write a brief review (3–500 chars)." }

            val proRef = db.collection("professionals").document(booking.proId)
            val proSnap = proRef.get().await()
            val oldCount = proSnap.getLong("reviewCount") ?: 0L
            val oldAvg = proSnap.getDouble("ratingAvg") ?: 0.0
            val newCount = oldCount + 1L
            val newAvg = (((oldAvg * oldCount) + rating) / newCount * 10.0).roundToLong() / 10.0

            val reviewRef = db.collection("reviews").document()
            path = reviewRef.path
            val bookingRef = db.collection("bookings").document(booking.id)

            val batch = db.batch()
            batch.set(
                reviewRef,
                mapOf(
                    "bookingId" to booking.id,
                    "proId" to booking.proId,
                    "customerId" to uid,
                    "customerName" to customerName.trim().ifBlank { "Verified Customer" }.take(80),
                    "rating" to rating,
                    "comment" to cleanComment,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                bookingRef,
                mapOf(
                    "reviewed" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                proRef,
                mapOf(
                    "ratingAvg" to newAvg,
                    "reviewCount" to newCount,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Platform Commission Configuration ---
    fun observePlatformConfig(currentUserId: String): Flow<PlatformConfig> = flow {
        val path = "config/platform"
        emitAll(
            db.collection("config").document("platform")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        PlatformConfig::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: PlatformConfig()
                }
                .catch { error ->
                    logStreamError(error, OperationType.GET, path, currentUserId)
                    throw error
                }
        )
    }

    suspend fun savePlatformConfig(
        defaultCommissionPct: Double,
        minimumBookingInr: Double,
        platformFeeInr: Double
    ): Result<Unit> {
        val path = "config/platform"
        return try {
            val uid = requireUserId()
            require(defaultCommissionPct in 0.0..40.0) { "Commission must be between 0% and 40%." }
            require(minimumBookingInr in 50.0..10000.0) { "Minimum booking must be ₹50–₹10,000." }
            require(platformFeeInr in 0.0..1000.0) { "Platform fee must be ₹0–₹1,000." }

            val payload = mapOf(
                "defaultCommissionPct" to defaultCommissionPct,
                "minimumBookingInr" to minimumBookingInr,
                "platformFeeInr" to platformFeeInr,
                "regionName" to AndhraLocations.REGION_LABEL,
                "currencyCode" to "INR",
                "supportEmail" to AndhraLocations.ADMIN_EMAIL,
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("config").document("platform").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun logStreamError(
        error: Throwable,
        operationType: OperationType,
        path: String,
        expectedUid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception) ?: return
        if (auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }
}
