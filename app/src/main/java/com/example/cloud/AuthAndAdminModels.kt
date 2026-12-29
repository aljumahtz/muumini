package com.example.cloud

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class LocationSource(val wire: String, val labelSw: String, val labelEn: String) {
    GPS("GPS", "GPS Halisi", "Real GPS"),
    CITY_PRESET("CITY_PRESET", "Mji Uliopo", "City Preset"),
    ONLINE_SEARCH("ONLINE_SEARCH", "Utafutaji Mtandaoni", "Online Search");

    companion object {
        fun fromWire(raw: String?): LocationSource =
            entries.firstOrNull { it.wire == raw } ?: CITY_PRESET
    }
}

enum class UserAccountStatus(val wire: String, val labelSw: String, val labelEn: String) {
    ACTIVE("active", "Hai", "Active"),
    SUSPENDED("suspended", "Imesimamishwa", "Suspended");

    companion object {
        fun fromWire(raw: String?): UserAccountStatus =
            entries.firstOrNull { it.wire == raw } ?: ACTIVE
    }
}

enum class SupporterTier(val wire: String, val labelSw: String, val labelEn: String) {
    FREE("free", "Bure (Standard)", "Free Tier"),
    PLUS("plus", "Muumini Plus", "Muumini Plus");

    companion object {
        fun fromWire(raw: String?): SupporterTier =
            entries.firstOrNull { it.wire == raw } ?: FREE
    }
}

enum class ActivityType(val wire: String, val labelSw: String, val labelEn: String) {
    PRAYER_TIME("PRAYER_TIME", "Nyakati za Swala", "Prayer Times"),
    QURAN_READ("QURAN_READ", "Kusoma Qur'ani", "Quran Reading"),
    QURAN_TEACHER("QURAN_TEACHER", "Mwalimu Qur'ani", "Quran Teacher"),
    PRAYER_GUIDE("PRAYER_GUIDE", "Mafunzo ya Swala", "Prayer Guide"),
    TASBIH("TASBIH", "Tasbihi & Dhikr", "Tasbih Session"),
    GREETING_CARD("GREETING_CARD", "Kadi ya Salamu", "Greeting Card"),
    ADHAN_ALERT("ADHAN_ALERT", "Arifa ya Adhana", "Adhan Alert"),
    LOCATION_UPDATE("LOCATION_UPDATE", "Sasisho la Mahali", "Location Update"),
    SUPPORT_MONETIZATION("SUPPORT_MONETIZATION", "Mchango & Plus", "Support & Plus"),
    GENERAL("GENERAL", "Shughuli Nyingine", "General Activity");

    companion object {
        fun fromWire(raw: String?): ActivityType =
            entries.firstOrNull { it.wire == raw } ?: GENERAL
    }
}

enum class ActivityStatus(val wire: String, val labelSw: String, val labelEn: String) {
    LOGGED("logged", "Imerekodiwa", "Logged"),
    REVIEWED("reviewed", "Imekaguliwa", "Reviewed"),
    FLAGGED("flagged", "Imewekwa Alama", "Flagged");

    companion object {
        fun fromWire(raw: String?): ActivityStatus =
            entries.firstOrNull { it.wire == raw } ?: LOGGED
    }
}

enum class PaymentPlanType(val wire: String, val labelSw: String, val labelEn: String) {
    PLUS_MONTHLY("PLUS_MONTHLY", "Muumini Plus (Mwezi)", "Muumini Plus (Monthly)"),
    PLUS_YEARLY("PLUS_YEARLY", "Muumini Plus (Mwaka)", "Muumini Plus (Yearly)"),
    SADAQAH_SUPPORT("SADAQAH_SUPPORT", "Sadaka & Sapoti", "Sadaqah Support"),
    HALAL_SPONSORSHIP("HALAL_SPONSORSHIP", "Udhamini wa Biashara (Halal Ad)", "Halal Business Sponsorship");

    companion object {
        fun fromWire(raw: String?): PaymentPlanType =
            entries.firstOrNull { it.wire == raw } ?: SADAQAH_SUPPORT
    }
}

enum class PaymentChannel(val wire: String, val labelSw: String, val labelEn: String) {
    MPESA_TZ("MPESA_TZ", "M-Pesa Tanzania", "M-Pesa Tanzania"),
    MIXX_YAS("MIXX_YAS", "Mixx by Yas (Tigo Pesa)", "Mixx by Yas"),
    AIRTEL_MONEY("AIRTEL_MONEY", "Airtel Money", "Airtel Money"),
    BANK_NMB_CRDB("BANK_NMB_CRDB", "Benki (NMB / CRDB)", "Bank Transfer"),
    GOOGLE_PLAY("GOOGLE_PLAY", "Google Play", "Google Play");

    companion object {
        fun fromWire(raw: String?): PaymentChannel =
            entries.firstOrNull { it.wire == raw } ?: MPESA_TZ
    }
}

enum class PaymentStatus(val wire: String, val labelSw: String, val labelEn: String) {
    PENDING("pending", "Inasubiri Uhakiki", "Pending Review"),
    APPROVED("approved", "Imeidhinishwa", "Approved"),
    REJECTED("rejected", "Imekataliwa", "Rejected");

    companion object {
        fun fromWire(raw: String?): PaymentStatus =
            entries.firstOrNull { it.wire == raw } ?: PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class AdminRole(
    @DocumentId val id: String = "",
    val uid: String = "",
    val email: String = "",
    val grantedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val locationId: String = "kahama",
    val locationName: String = "Kahama (Shinyanga)",
    val country: String = "Tanzania",
    val latitude: Double = -3.8375,
    val longitude: Double = 32.6000,
    val locationSource: String = LocationSource.CITY_PRESET.wire,
    val gpsVerified: Boolean = false,
    val accountStatus: String = UserAccountStatus.ACTIVE.wire,
    val supporterTier: String = SupporterTier.FREE.wire,
    val languageCode: String = "sw",
    val appVersion: String? = null,
    val lastActivityTitle: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedLocationSource(): LocationSource = LocationSource.fromWire(locationSource)
    fun resolvedAccountStatus(): UserAccountStatus = UserAccountStatus.fromWire(accountStatus)
    fun resolvedSupporterTier(): SupporterTier = SupporterTier.fromWire(supporterTier)
}

@Keep
@IgnoreExtraProperties
data class CloudUserActivity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userEmail: String? = null,
    val activityType: String = ActivityType.GENERAL.wire,
    val title: String = "",
    val details: String = "",
    val locationName: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val status: String = ActivityStatus.LOGGED.wire,
    val adminNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedType(): ActivityType = ActivityType.fromWire(activityType)
    fun resolvedStatus(): ActivityStatus = ActivityStatus.fromWire(status)
}

@Keep
@IgnoreExtraProperties
data class MonetizationPayment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userEmail: String = "",
    val planType: String = PaymentPlanType.PLUS_MONTHLY.wire,
    val amountTzs: Long = 3000L,
    val paymentChannel: String = PaymentChannel.MPESA_TZ.wire,
    val transactionRef: String = "",
    val payerPhone: String? = null,
    val note: String? = null,
    val status: String = PaymentStatus.PENDING.wire,
    val reviewedBy: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedPlanType(): PaymentPlanType = PaymentPlanType.fromWire(planType)
    fun resolvedChannel(): PaymentChannel = PaymentChannel.fromWire(paymentChannel)
    fun resolvedStatus(): PaymentStatus = PaymentStatus.fromWire(status)
}

@Keep
@IgnoreExtraProperties
data class AppMonetizationConfig(
    @DocumentId val id: String = "",
    val announcementActive: Boolean = false,
    val announcementTitle: String = "Karibu Muumini",
    val announcementBody: String = "Nyakati sahihi za Swala, Qur'ani na Adhana Tanzania.",
    val adsEnabled: Boolean = true,
    val sponsorTitle: String = "Tangaza Biashara Yako ya Halal Hapa",
    val sponsorSubtitle: String = "Fikia Waislamu Tanzania kupitia Muumini • Wasiliana na aljumahtz (+255615194859).",
    val sponsorCtaLabel: String = "Wasiliana",
    val sponsorTargetUrl: String = "https://wa.me/255615194859",
    val sponsorClicks: Long = 0L,
    val plusMonthlyTzs: Long = 3000L,
    val plusYearlyTzs: Long = 25000L,
    val mpesaNumber: String = "+255615194859",
    val mixxNumber: String = "+255615194859",
    val airtelNumber: String = "+255615194859",
    val paymentRecipientName: String = "aljumahtz (Kahama, Shinyanga)",
    val admobBannerUnitId: String = "",
    val admobInterstitialUnitId: String = "",
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)
