package com.example.cloud

import android.content.Context
import com.example.R
import com.example.data.model.PrayerLocation
import com.google.firebase.Firebase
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
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CloudAdminRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Ingia na Google kwanza ili kuunganisha huduma ya wingu.")

    private fun <T> unwrapSnapshotErrors(
        flow: Flow<T>,
        expectedUid: String,
        op: OperationType,
        path: String
    ): Flow<T> = flow.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
        throw error
    }

    suspend fun checkIsAdmin(uid: String): Boolean {
        val current = auth.currentUser
        if (current == null || uid.isBlank() || current.uid != uid) return false
        if (AdminAuthAccess.isBootstrappedAdminEmail(current.email, current.isEmailVerified)) {
            return true
        }
        val path = "admins/$uid"
        return try {
            db.collection("admins").document(uid).get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            false
        }
    }

    fun observeOwnProfile(uid: String): Flow<CloudUserProfile?> {
        if (uid.isBlank() || auth.currentUser?.uid != uid) return flowOf(null)
        val path = "users/$uid"
        return unwrapSnapshotErrors(
            db.collection("users").document(uid).snapshots().map { snap ->
                if (snap.exists()) {
                    snap.toObject(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else null
            },
            expectedUid = uid,
            op = OperationType.GET,
            path = path
        )
    }

    fun observeAppConfig(uid: String): Flow<AppMonetizationConfig?> {
        if (uid.isBlank() || auth.currentUser?.uid != uid) return flowOf(null)
        val path = "app_config/settings"
        return unwrapSnapshotErrors(
            db.collection("app_config").document("settings").snapshots().map { snap ->
                if (snap.exists()) {
                    snap.toObject(AppMonetizationConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else null
            },
            expectedUid = uid,
            op = OperationType.GET,
            path = path
        )
    }

    fun observeOwnPayments(uid: String): Flow<List<MonetizationPayment>> {
        if (uid.isBlank() || auth.currentUser?.uid != uid) return flowOf(emptyList())
        val path = "payments"
        return unwrapSnapshotErrors(
            db.collection("payments")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(MonetizationPayment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                },
            expectedUid = uid,
            op = OperationType.LIST,
            path = path
        )
    }

    fun observeAllUsers(adminUid: String): Flow<List<CloudUserProfile>> = flow {
        if (adminUid.isBlank() || auth.currentUser?.uid != adminUid) {
            emit(emptyList())
            return@flow
        }
        val path = "users"
        emitAll(
            unwrapSnapshotErrors(
                db.collection("users").snapshots().map { snap ->
                    snap.toObjects(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                },
                expectedUid = adminUid,
                op = OperationType.LIST,
                path = path
            )
        )
    }

    fun observeAllActivities(adminUid: String): Flow<List<CloudUserActivity>> = flow {
        if (adminUid.isBlank() || auth.currentUser?.uid != adminUid) {
            emit(emptyList())
            return@flow
        }
        val path = "activities"
        emitAll(
            unwrapSnapshotErrors(
                db.collection("activities").snapshots().map { snap ->
                    snap.toObjects(CloudUserActivity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                },
                expectedUid = adminUid,
                op = OperationType.LIST,
                path = path
            )
        )
    }

    fun observeAllPayments(adminUid: String): Flow<List<MonetizationPayment>> = flow {
        if (adminUid.isBlank() || auth.currentUser?.uid != adminUid) {
            emit(emptyList())
            return@flow
        }
        val path = "payments"
        emitAll(
            unwrapSnapshotErrors(
                db.collection("payments").snapshots().map { snap ->
                    snap.toObjects(MonetizationPayment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                },
                expectedUid = adminUid,
                op = OperationType.LIST,
                path = path
            )
        )
    }

    fun observeAllAdmins(adminUid: String): Flow<List<AdminRole>> = flow {
        if (adminUid.isBlank() || auth.currentUser?.uid != adminUid) {
            emit(emptyList())
            return@flow
        }
        val path = "admins"
        emitAll(
            unwrapSnapshotErrors(
                db.collection("admins").snapshots().map { snap ->
                    snap.toObjects(AdminRole::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                },
                expectedUid = adminUid,
                op = OperationType.LIST,
                path = path
            )
        )
    }

    suspend fun upsertCurrentUserProfile(
        location: PrayerLocation,
        locationSource: LocationSource,
        gpsVerified: Boolean,
        languageCode: String,
        lastActivityTitle: String? = null
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val user = auth.currentUser ?: throw IllegalStateException("User not signed in")
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()

            val displayName = user.displayName?.trim()?.takeIf { it.isNotEmpty() }?.take(80)
                ?: user.email?.substringBefore("@")?.take(80)
                ?: "Muumini User"
            val email = user.email.orEmpty().take(120)
            val photoUrl = user.photoUrl?.toString()?.take(500)
            val locId = location.id.ifBlank { "tz_loc" }.take(80)
            val locName = location.name.ifBlank { "Tanzania" }.take(100)
            val country = location.country.ifBlank { "Tanzania" }.take(80)
            val lat = location.latitude.coerceIn(-90.0, 90.0)
            val lon = location.longitude.coerceIn(-180.0, 180.0)
            val lang = languageCode.ifBlank { "sw" }.take(10)

            if (existing.exists()) {
                val updates = mutableMapOf<String, Any>(
                    "displayName" to displayName,
                    "email" to email,
                    "locationId" to locId,
                    "locationName" to locName,
                    "country" to country,
                    "latitude" to lat,
                    "longitude" to lon,
                    "locationSource" to locationSource.wire,
                    "gpsVerified" to gpsVerified,
                    "languageCode" to lang,
                    "appVersion" to "1.0",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (photoUrl != null) updates["photoUrl"] = photoUrl
                if (!lastActivityTitle.isNullOrBlank()) {
                    updates["lastActivityTitle"] = lastActivityTitle.take(160)
                }
                docRef.update(updates).await()
            } else {
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to displayName,
                    "email" to email,
                    "locationId" to locId,
                    "locationName" to locName,
                    "country" to country,
                    "latitude" to lat,
                    "longitude" to lon,
                    "locationSource" to locationSource.wire,
                    "gpsVerified" to gpsVerified,
                    "accountStatus" to UserAccountStatus.ACTIVE.wire,
                    "supporterTier" to SupporterTier.FREE.wire,
                    "languageCode" to lang,
                    "appVersion" to "1.0",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (photoUrl != null) payload["photoUrl"] = photoUrl
                if (!lastActivityTitle.isNullOrBlank()) {
                    payload["lastActivityTitle"] = lastActivityTitle.take(160)
                }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun logActivity(
        type: ActivityType,
        title: String,
        details: String,
        location: PrayerLocation
    ): Result<Unit> {
        var docPath = "activities"
        return try {
            val user = auth.currentUser ?: return Result.success(Unit)
            val uid = user.uid
            if (uid.isBlank()) return Result.success(Unit)
            val docRef = db.collection("activities").document()
            docPath = docRef.path

            val displayName = user.displayName?.trim()?.takeIf { it.isNotEmpty() }?.take(80)
                ?: user.email?.substringBefore("@")?.take(80)
                ?: "Muumini User"
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "userName" to displayName,
                "activityType" to type.wire,
                "title" to title.trim().ifBlank { "Shughuli ya Muumini" }.take(140),
                "details" to details.trim().take(500),
                "locationName" to location.name.ifBlank { "Tanzania" }.take(100),
                "latitude" to location.latitude.coerceIn(-90.0, 90.0),
                "longitude" to location.longitude.coerceIn(-180.0, 180.0),
                "status" to ActivityStatus.LOGGED.wire,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            user.email?.takeIf { it.isNotBlank() }?.let { payload["userEmail"] = it.take(120) }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitPaymentConfirmation(
        planType: PaymentPlanType,
        amountTzs: Long,
        channel: PaymentChannel,
        transactionRef: String,
        payerPhone: String?,
        note: String?
    ): Result<Unit> {
        var docPath = "payments"
        return try {
            val user = auth.currentUser ?: throw IllegalStateException("Ingia na Google kwanza.")
            val uid = requireUserId()
            val cleanRef = transactionRef.trim()
            require(cleanRef.length in 3..64) { "Weka kumbukumbu ya muamala yenye herufi 3 hadi 64." }
            require(amountTzs in 500L..100_000_000L) { "Kiasi kiwe kati ya TZS 500 na 100,000,000." }

            val docRef = db.collection("payments").document()
            docPath = docRef.path
            val displayName = user.displayName?.trim()?.takeIf { it.isNotEmpty() }?.take(80)
                ?: user.email?.substringBefore("@")?.take(80)
                ?: "Muumini User"
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "userName" to displayName,
                "userEmail" to user.email.orEmpty().take(120),
                "planType" to planType.wire,
                "amountTzs" to amountTzs,
                "paymentChannel" to channel.wire,
                "transactionRef" to cleanRef,
                "status" to PaymentStatus.PENDING.wire,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            payerPhone?.trim()?.takeIf { it.isNotEmpty() }?.let { payload["payerPhone"] = it.take(30) }
            note?.trim()?.takeIf { it.isNotEmpty() }?.let { payload["note"] = it.take(250) }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordSponsorClick(): Result<Unit> {
        val docPath = "app_config/settings"
        return try {
            requireUserId()
            db.collection("app_config").document("settings")
                .update("sponsorClicks", FieldValue.increment(1L))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- ADMIN ACTIONS ---

    suspend fun updateUserStatus(targetUid: String, newStatus: UserAccountStatus): Result<Unit> {
        val docPath = "users/$targetUid"
        return try {
            requireUserId()
            require(targetUid.isNotBlank()) { "Target UID haiwezi kuwa tupu." }
            db.collection("users").document(targetUid).update(
                mapOf(
                    "accountStatus" to newStatus.wire,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateUserSupporterTier(targetUid: String, newTier: SupporterTier): Result<Unit> {
        val docPath = "users/$targetUid"
        return try {
            requireUserId()
            require(targetUid.isNotBlank()) { "Target UID haiwezi kuwa tupu." }
            db.collection("users").document(targetUid).update(
                mapOf(
                    "supporterTier" to newTier.wire,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setAdminRole(targetUid: String, targetEmail: String, grant: Boolean): Result<Unit> {
        val docPath = "admins/$targetUid"
        return try {
            val adminUid = requireUserId()
            require(targetUid.isNotBlank()) { "Target UID haiwezi kuwa tupu." }
            val ref = db.collection("admins").document(targetUid)
            if (grant) {
                ref.set(
                    mapOf(
                        "uid" to targetUid,
                        "email" to targetEmail.ifBlank { "admin@muumini.tz" }.take(120),
                        "grantedBy" to adminUid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun moderateActivity(activityId: String, status: ActivityStatus, adminNote: String?): Result<Unit> {
        val docPath = "activities/$activityId"
        return try {
            requireUserId()
            require(activityId.isNotBlank()) { "Activity ID haiwezi kuwa tupu." }
            val updates = mutableMapOf<String, Any>(
                "status" to status.wire,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            adminNote?.trim()?.takeIf { it.isNotEmpty() }?.let { updates["adminNote"] = it.take(300) }
            db.collection("activities").document(activityId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteActivity(activityId: String): Result<Unit> {
        val docPath = "activities/$activityId"
        return try {
            requireUserId()
            require(activityId.isNotBlank()) { "Activity ID haiwezi kuwa tupu." }
            db.collection("activities").document(activityId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun reviewPayment(payment: MonetizationPayment, approve: Boolean): Result<Unit> {
        val docPath = "payments/${payment.id}"
        return try {
            val adminUid = requireUserId()
            require(payment.id.isNotBlank()) { "Payment ID haiwezi kuwa tupu." }
            val nextStatus = if (approve) PaymentStatus.APPROVED else PaymentStatus.REJECTED
            db.collection("payments").document(payment.id).update(
                mapOf(
                    "status" to nextStatus.wire,
                    "reviewedBy" to adminUid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (approve && (payment.resolvedPlanType() == PaymentPlanType.PLUS_MONTHLY ||
                    payment.resolvedPlanType() == PaymentPlanType.PLUS_YEARLY)
            ) {
                // Upgrade user's supporterTier if their user profile exists
                val userDoc = db.collection("users").document(payment.userId).get().await()
                if (userDoc.exists()) {
                    db.collection("users").document(payment.userId).update(
                        mapOf(
                            "supporterTier" to SupporterTier.PLUS.wire,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveAppConfig(config: AppMonetizationConfig): Result<Unit> {
        val docPath = "app_config/settings"
        return try {
            val adminUid = requireUserId()
            val payload = mapOf(
                "announcementActive" to config.announcementActive,
                "announcementTitle" to config.announcementTitle.trim().take(100),
                "announcementBody" to config.announcementBody.trim().take(400),
                "adsEnabled" to config.adsEnabled,
                "sponsorTitle" to config.sponsorTitle.trim().take(100),
                "sponsorSubtitle" to config.sponsorSubtitle.trim().take(220),
                "sponsorCtaLabel" to config.sponsorCtaLabel.trim().take(40),
                "sponsorTargetUrl" to config.sponsorTargetUrl.trim().take(300),
                "sponsorClicks" to config.sponsorClicks.coerceAtLeast(0L),
                "plusMonthlyTzs" to config.plusMonthlyTzs.coerceIn(500L, 1_000_000L),
                "plusYearlyTzs" to config.plusYearlyTzs.coerceIn(1_000L, 10_000_000L),
                "mpesaNumber" to config.mpesaNumber.trim().take(40),
                "mixxNumber" to config.mixxNumber.trim().take(40),
                "airtelNumber" to config.airtelNumber.trim().take(40),
                "paymentRecipientName" to config.paymentRecipientName.trim().take(80),
                "admobBannerUnitId" to config.admobBannerUnitId.trim().take(120),
                "admobInterstitialUnitId" to config.admobInterstitialUnitId.trim().take(120),
                "updatedBy" to adminUid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("app_config").document("settings").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
