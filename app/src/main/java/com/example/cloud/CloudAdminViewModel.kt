package com.example.cloud

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.model.PrayerLocation
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CloudUiState<out T> {
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val message: String) : CloudUiState<Nothing>
}

@OptIn(ExperimentalCoroutinesApi::class)
class CloudUserSessionViewModel(
    private val uid: String,
    private val repo: CloudAdminRepository
) : ViewModel() {

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _adminChecked = MutableStateFlow(false)
    val adminChecked: StateFlow<Boolean> = _adminChecked.asStateFlow()

    private val _actionFeedback = MutableStateFlow<String?>(null)
    val actionFeedback: StateFlow<String?> = _actionFeedback.asStateFlow()

    init {
        refreshAdminStatus()
    }

    fun refreshAdminStatus() {
        viewModelScope.launch {
            _isAdmin.value = repo.checkIsAdmin(uid)
            _adminChecked.value = true
        }
    }

    private fun <T> Flow<T>.toUiState(errorFallback: String): StateFlow<CloudUiState<T>> =
        map<T, CloudUiState<T>> { CloudUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                emit(CloudUiState.Error(root.localizedMessage ?: errorFallback))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = CloudUiState.Loading
            )

    val ownProfileState: StateFlow<CloudUiState<CloudUserProfile?>> =
        repo.observeOwnProfile(uid).toUiState("Imeshindikana kupakia wasifu wa mtumiaji.")

    val appConfigState: StateFlow<CloudUiState<AppMonetizationConfig?>> =
        repo.observeAppConfig(uid).toUiState("Imeshindikana kupakia mipangilio ya mfumo.")

    val ownPaymentsState: StateFlow<CloudUiState<List<MonetizationPayment>>> =
        repo.observeOwnPayments(uid).toUiState("Imeshindikana kupakia historia ya malipo.")

    val allUsersState: StateFlow<CloudUiState<List<CloudUserProfile>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) repo.observeAllUsers(uid).map<List<CloudUserProfile>, CloudUiState<List<CloudUserProfile>>> {
                CloudUiState.Success(it)
            }.catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(CloudUiState.Error((firestoreError ?: error).localizedMessage ?: "Hitilafu ya kupakia watumiaji."))
            } else {
                flowOf(CloudUiState.Success(emptyList()))
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Loading)

    val allActivitiesState: StateFlow<CloudUiState<List<CloudUserActivity>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) repo.observeAllActivities(uid).map<List<CloudUserActivity>, CloudUiState<List<CloudUserActivity>>> {
                CloudUiState.Success(it)
            }.catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(CloudUiState.Error((firestoreError ?: error).localizedMessage ?: "Hitilafu ya kupakia shughuli."))
            } else {
                flowOf(CloudUiState.Success(emptyList()))
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Loading)

    val allPaymentsState: StateFlow<CloudUiState<List<MonetizationPayment>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) repo.observeAllPayments(uid).map<List<MonetizationPayment>, CloudUiState<List<MonetizationPayment>>> {
                CloudUiState.Success(it)
            }.catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(CloudUiState.Error((firestoreError ?: error).localizedMessage ?: "Hitilafu ya kupakia malipo."))
            } else {
                flowOf(CloudUiState.Success(emptyList()))
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Loading)

    val allAdminsState: StateFlow<CloudUiState<List<AdminRole>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) repo.observeAllAdmins(uid).map<List<AdminRole>, CloudUiState<List<AdminRole>>> {
                CloudUiState.Success(it)
            }.catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(CloudUiState.Error((firestoreError ?: error).localizedMessage ?: "Hitilafu ya kupakia ma-admin."))
            } else {
                flowOf(CloudUiState.Success(emptyList()))
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Loading)

    fun syncLocationAndProfile(
        location: PrayerLocation,
        source: LocationSource,
        gpsVerified: Boolean,
        languageCode: String,
        lastActivityTitle: String? = null
    ) {
        viewModelScope.launch {
            repo.upsertCurrentUserProfile(location, source, gpsVerified, languageCode, lastActivityTitle)
        }
    }

    fun logUserActivity(
        type: ActivityType,
        title: String,
        details: String,
        location: PrayerLocation
    ) {
        viewModelScope.launch {
            repo.logActivity(type, title, details, location)
        }
    }

    fun submitPayment(
        planType: PaymentPlanType,
        amountTzs: Long,
        channel: PaymentChannel,
        transactionRef: String,
        payerPhone: String?,
        note: String?,
        location: PrayerLocation
    ) {
        viewModelScope.launch {
            val res = repo.submitPaymentConfirmation(planType, amountTzs, channel, transactionRef, payerPhone, note)
            res.onSuccess {
                _actionFeedback.value = "Uthibitisho wa malipo umetumwa! Admin atathibitisha hivi karibuni."
                repo.logActivity(
                    type = ActivityType.SUPPORT_MONETIZATION,
                    title = "Aliwasilisha malipo ya ${planType.labelSw}",
                    details = "TZS $amountTzs kupitia ${channel.labelSw} (Ref: $transactionRef)",
                    location = location
                )
            }.onFailure { e ->
                _actionFeedback.value = e.localizedMessage ?: "Imeshindikana kutuma uthibitisho wa malipo."
            }
        }
    }

    fun recordSponsorClick() {
        viewModelScope.launch {
            repo.recordSponsorClick()
        }
    }

    fun toggleUserSuspended(user: CloudUserProfile) {
        viewModelScope.launch {
            val next = if (user.resolvedAccountStatus() == UserAccountStatus.ACTIVE) {
                UserAccountStatus.SUSPENDED
            } else {
                UserAccountStatus.ACTIVE
            }
            repo.updateUserStatus(user.userId, next)
                .onSuccess { _actionFeedback.value = "${user.displayName}: ${next.labelSw}" }
                .onFailure { _actionFeedback.value = it.localizedMessage ?: "Imeshindikana kubadili hali ya mtumiaji." }
        }
    }

    fun toggleUserPlusTier(user: CloudUserProfile) {
        viewModelScope.launch {
            val next = if (user.resolvedSupporterTier() == SupporterTier.PLUS) {
                SupporterTier.FREE
            } else {
                SupporterTier.PLUS
            }
            repo.updateUserSupporterTier(user.userId, next)
                .onSuccess { _actionFeedback.value = "${user.displayName}: ${next.labelSw}" }
                .onFailure { _actionFeedback.value = it.localizedMessage ?: "Imeshindikana kubadili kifurushi." }
        }
    }

    fun toggleAdminRole(user: CloudUserProfile, currentlyAdmin: Boolean) {
        viewModelScope.launch {
            repo.setAdminRole(user.userId, user.email, !currentlyAdmin)
                .onSuccess {
                    _actionFeedback.value = if (!currentlyAdmin) {
                        "${user.displayName} amepewa ruhusa ya Admin."
                    } else {
                        "Ruhusa ya Admin imeondolewa kwa ${user.displayName}."
                    }
                }
                .onFailure { _actionFeedback.value = it.localizedMessage ?: "Imeshindikana kubadili ruhusa ya Admin." }
        }
    }

    fun moderateActivity(activityId: String, status: ActivityStatus, note: String?) {
        viewModelScope.launch {
            repo.moderateActivity(activityId, status, note)
                .onSuccess { _actionFeedback.value = "Shughuli imesasishwa (${status.labelSw})." }
                .onFailure { _actionFeedback.value = it.localizedMessage ?: "Imeshindikana kusasisha shughuli." }
        }
    }

    fun deleteActivity(activityId: String) {
        viewModelScope.launch {
            repo.deleteActivity(activityId)
                .onSuccess { _actionFeedback.value = "Shughuli imefutwa." }
                .onFailure { _actionFeedback.value = it.localizedMessage ?: "Imeshindikana kufuta shughuli." }
        }
    }

    fun reviewPayment(payment: MonetizationPayment, approve: Boolean) {
        viewModelScope.launch {
            repo.reviewPayment(payment, approve)
                .onSuccess {
                    _actionFeedback.value = if (approve) {
                        "Malipo ya ${payment.userName} (TZS ${payment.amountTzs}) yameidhinishwa!"
                    } else {
                        "Malipo ya ${payment.userName} yamekataliwa."
                    }
                }
                .onFailure { _actionFeedback.value = it.localizedMessage ?: "Imeshindikana kuhakiki malipo." }
        }
    }

    fun saveAppConfig(config: AppMonetizationConfig) {
        viewModelScope.launch {
            repo.saveAppConfig(config)
                .onSuccess { _actionFeedback.value = "Mipangilio ya matangazo, mapato na taarifa imehifadhiwa!" }
                .onFailure { _actionFeedback.value = it.localizedMessage ?: "Imeshindikana kuhifadhi mipangilio." }
        }
    }

    fun clearFeedback() {
        _actionFeedback.value = null
    }

    companion object {
        fun factory(context: Context, uid: String): ViewModelProvider.Factory {
            val appContext = context.applicationContext
            return viewModelFactory {
                initializer {
                    CloudUserSessionViewModel(
                        uid = uid,
                        repo = CloudAdminRepository(appContext)
                    )
                }
            }
        }
    }
}
