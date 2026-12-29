package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.cloud.ActivityStatus
import com.example.cloud.ActivityType
import com.example.cloud.AdminAuthAccess
import com.example.cloud.AdminRole
import com.example.cloud.AppMonetizationConfig
import com.example.cloud.CloudUiState
import com.example.cloud.CloudUserActivity
import com.example.cloud.CloudUserProfile
import com.example.cloud.LocationSource
import com.example.cloud.MonetizationPayment
import com.example.cloud.PaymentStatus
import com.example.cloud.SupporterTier
import com.example.cloud.UserAccountStatus
import com.example.cloud.onGoogleSignInClicked
import com.example.cloud.signOutFromCloud
import com.example.data.model.AppLanguage
import com.example.ui.components.IslamicPillBadge
import com.example.ui.components.tr
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepIslamicGreen
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.IvoryText
import com.example.ui.theme.LuminousGold
import com.google.firebase.auth.FirebaseUser
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminPanelScreen(
    language: AppLanguage,
    currentUser: FirebaseUser?,
    isAdmin: Boolean,
    adminChecked: Boolean,
    usersState: CloudUiState<List<CloudUserProfile>>,
    activitiesState: CloudUiState<List<CloudUserActivity>>,
    paymentsState: CloudUiState<List<MonetizationPayment>>,
    adminsState: CloudUiState<List<AdminRole>>,
    appConfigState: CloudUiState<AppMonetizationConfig?>,
    actionFeedback: String?,
    onClearFeedback: () -> Unit,
    onToggleUserStatus: (CloudUserProfile) -> Unit,
    onToggleUserPlus: (CloudUserProfile) -> Unit,
    onToggleAdminRole: (CloudUserProfile, Boolean) -> Unit,
    onModerateActivity: (String, ActivityStatus, String?) -> Unit,
    onDeleteActivity: (String) -> Unit,
    onReviewPayment: (MonetizationPayment, Boolean) -> Unit,
    onSaveAppConfig: (AppMonetizationConfig) -> Unit,
    onAuthChanged: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LaunchedEffect(actionFeedback) {
        if (!actionFeedback.isNullOrBlank()) {
            Toast.makeText(context, actionFeedback, Toast.LENGTH_LONG).show()
            onClearFeedback()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("admin_panel_screen")
    ) {
        // Header
        Surface(color = DeepIslamicGreen, shadowElevation = 4.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, tr(language, "Back", "Rudi", "رجوع"), tint = ChampagneGold)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        tr(language, "Admin Control Panel", "Jopo la Usimamizi (Admin)", "لوحة الإدارة"),
                        style = MaterialTheme.typography.titleMedium,
                        color = IvoryText
                    )
                    Text(
                        tr(
                            language,
                            "Users, Real GPS Locations, Activities & Revenue",
                            "Watumiaji, Mahali Halisi, Shughuli & Mapato",
                            "المستخدمون والمواقع والأنشطة والأرباح"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (currentUser != null) {
                    IconButton(
                        onClick = {
                            signOutFromCloud(credentialManager, scope) {
                                onAuthChanged()
                            }
                        },
                        modifier = Modifier.testTag("admin_signout_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Logout,
                            tr(language, "Sign out", "Toka", "تسجيل الخروج"),
                            tint = LuminousGold
                        )
                    }
                }
            }
        }

        when {
            currentUser == null -> {
                AdminOptionalSignInPrompt(
                    language = language,
                    onSignInSuccess = onAuthChanged,
                    onBack = onBack
                )
            }

            !adminChecked -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = DeepIslamicGreen)
                        Spacer(Modifier.height(12.dp))
                        Text(tr(language, "Verifying admin permissions...", "Inahakiki ruhusa ya Admin...", "جاري التحقق..."))
                    }
                }
            }

            !isAdmin -> {
                AdminAccessDeniedView(
                    language = language,
                    currentUser = currentUser,
                    onSignOut = {
                        signOutFromCloud(credentialManager, scope) {
                            onAuthChanged()
                        }
                    },
                    onBack = onBack
                )
            }

            else -> {
                AdminDashboardContent(
                    language = language,
                    currentUser = currentUser,
                    usersState = usersState,
                    activitiesState = activitiesState,
                    paymentsState = paymentsState,
                    adminsState = adminsState,
                    appConfigState = appConfigState,
                    onToggleUserStatus = onToggleUserStatus,
                    onToggleUserPlus = onToggleUserPlus,
                    onToggleAdminRole = onToggleAdminRole,
                    onModerateActivity = onModerateActivity,
                    onDeleteActivity = onDeleteActivity,
                    onReviewPayment = onReviewPayment,
                    onSaveAppConfig = onSaveAppConfig
                )
            }
        }
    }
}

@Composable
private fun AdminOptionalSignInPrompt(
    language: AppLanguage,
    onSignInSuccess: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(DeepIslamicGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.AdminPanelSettings, null, tint = LuminousGold, modifier = Modifier.size(30.dp))
                    }
                    Text(
                        tr(
                            language,
                            "Admin Sign-In (Optional for Normal App Use)",
                            "Ingia kama Admin (Kuingia si lazima kwa watumiaji)",
                            "دخول الإدارة (اختياري للمستخدمين)"
                        ),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        tr(
                            language,
                            "Muumini works 100% without login for prayers, Quran, Adhan, and offline teacher. Sign in with your authorized Google account only to view all users' real locations, manage app activities, and manage revenue.",
                            "Programu ya Muumini inafanya kazi bila kuingia (login ni hiari). Ingia na akaunti yako ya Google iliyoidhinishwa ili kuona watumiaji wote, mahali pao halisi (GPS), kusimamia shughuli zote na mapato ya app.",
                            "يعمل التطبيق بدون تسجيل دخول. سجل الدخول بحساب الإدارة لعرض المستخدمين والمواقع والأرباح."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!errorMsg.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = errorMsg!!,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    Button(
                        onClick = {
                            isLoading = true
                            errorMsg = null
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isLoading = false
                                    onSignInSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMsg = msg
                                },
                                scope = scope,
                                onAuthCancelled = { isLoading = false }
                            )
                        },
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_google_signin_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = ChampagneGold,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(10.dp))
                        }
                        Text(
                            tr(language, "Sign in with Google", "Ingia na Google", "تسجيل الدخول عبر Google"),
                            color = ChampagneGold
                        )
                    }
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(tr(language, "Continue Without Login", "Endelea Bila Kuingia", "المتابعة كضيف"))
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminAccessDeniedView(
    language: AppLanguage,
    currentUser: FirebaseUser,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.Shield, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(36.dp))
                Text(
                    tr(language, "Admin Permission Required", "Ruhusa ya Admin Inahitajika", "مطلوب صلاحية الإدارة"),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    tr(
                        language,
                        "Signed in as ${currentUser.email ?: currentUser.uid}. Your profile and real location are syncing to cloud, but only authorized admins can view all users and manage revenue.",
                        "Umeingia kama ${currentUser.email ?: currentUser.uid}. Taarifa na mahali pako panahifadhiwa wingu, lakini ni Admin aliyeidhinishwa pekee ndiye anayeweza kuona watumiaji wote na kusimamia app.",
                        "تم تسجيل الدخول بحساب عادي. الوصول مقتصر على الإدارة."
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "UID: ${currentUser.uid}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) {
                        Text(tr(language, "Back", "Rudi", "رجوع"))
                    }
                    Button(
                        onClick = onSignOut,
                        colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(tr(language, "Switch Account", "Badili Akaunti", "تغيير الحساب"), color = ChampagneGold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminDashboardContent(
    language: AppLanguage,
    currentUser: FirebaseUser,
    usersState: CloudUiState<List<CloudUserProfile>>,
    activitiesState: CloudUiState<List<CloudUserActivity>>,
    paymentsState: CloudUiState<List<MonetizationPayment>>,
    adminsState: CloudUiState<List<AdminRole>>,
    appConfigState: CloudUiState<AppMonetizationConfig?>,
    onToggleUserStatus: (CloudUserProfile) -> Unit,
    onToggleUserPlus: (CloudUserProfile) -> Unit,
    onToggleAdminRole: (CloudUserProfile, Boolean) -> Unit,
    onModerateActivity: (String, ActivityStatus, String?) -> Unit,
    onDeleteActivity: (String) -> Unit,
    onReviewPayment: (MonetizationPayment, Boolean) -> Unit,
    onSaveAppConfig: (AppMonetizationConfig) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val users = (usersState as? CloudUiState.Success)?.data.orEmpty()
    val activities = (activitiesState as? CloudUiState.Success)?.data.orEmpty()
    val payments = (paymentsState as? CloudUiState.Success)?.data.orEmpty()
    val admins = (adminsState as? CloudUiState.Success)?.data.orEmpty()
    val appConfig = (appConfigState as? CloudUiState.Success)?.data ?: AppMonetizationConfig()

    val tabs = listOf(
        tr(language, "Users & GPS", "Watumiaji (${users.size})", "المستخدمون"),
        tr(language, "Activities", "Shughuli (${activities.size})", "الأنشطة"),
        tr(language, "Earn & Ads", "Mapato & Ads", "الأرباح"),
        tr(language, "Broadcast", "Matangazo", "التنبيهات")
    )

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = DeepIslamicGreen
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, maxLines = 1) },
                    modifier = Modifier.testTag("admin_tab_$idx")
                )
            }
        }

        when (selectedTab) {
            0 -> AdminUsersTab(
                language = language,
                currentUid = currentUser.uid,
                usersState = usersState,
                admins = admins,
                onToggleStatus = onToggleUserStatus,
                onTogglePlus = onToggleUserPlus,
                onToggleAdmin = onToggleAdminRole
            )
            1 -> AdminActivitiesTab(
                language = language,
                activitiesState = activitiesState,
                onModerate = onModerateActivity,
                onDelete = onDeleteActivity
            )
            2 -> AdminMonetizationTab(
                language = language,
                paymentsState = paymentsState,
                users = users,
                currentConfig = appConfig,
                onReviewPayment = onReviewPayment,
                onSaveConfig = onSaveAppConfig
            )
            3 -> AdminBroadcastTab(
                language = language,
                currentConfig = appConfig,
                onSaveConfig = onSaveAppConfig
            )
        }
    }
}

@Composable
private fun AdminUsersTab(
    language: AppLanguage,
    currentUid: String,
    usersState: CloudUiState<List<CloudUserProfile>>,
    admins: List<AdminRole>,
    onToggleStatus: (CloudUserProfile) -> Unit,
    onTogglePlus: (CloudUserProfile) -> Unit,
    onToggleAdmin: (CloudUserProfile, Boolean) -> Unit
) {
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("ALL") }

    val users = (usersState as? CloudUiState.Success)?.data.orEmpty()
    val adminUidSet = remember(admins) { admins.map { it.uid }.toSet() }
    val filtered = remember(users, search, filter) {
        val q = search.trim().lowercase()
        users.filter { u ->
            val filterOk = when (filter) {
                "GPS" -> u.gpsVerified
                "PLUS" -> u.resolvedSupporterTier() == SupporterTier.PLUS
                "SUSPENDED" -> u.resolvedAccountStatus() == UserAccountStatus.SUSPENDED
                else -> true
            }
            val qOk = q.isEmpty() ||
                u.displayName.lowercase().contains(q) ||
                u.email.lowercase().contains(q) ||
                u.locationName.lowercase().contains(q) ||
                u.country.lowercase().contains(q)
            filterOk && qOk
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = DeepIslamicGreen), shape = RoundedCornerShape(18.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AdminStatMini("${users.size}", tr(language, "Users", "Watumiaji", "المستخدمون"))
                    AdminStatMini("${users.count { it.gpsVerified }}", tr(language, "Real GPS", "GPS Halisi", "GPS"))
                    AdminStatMini("${users.count { it.resolvedSupporterTier() == SupporterTier.PLUS }}", "Plus")
                    AdminStatMini("${users.count { it.resolvedAccountStatus() == UserAccountStatus.SUSPENDED }}", tr(language, "Suspended", "Waliozuiwa", "موقوف"))
                }
            }
        }

        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text(tr(language, "Search user, email, or city...", "Tafuta jina, barua pepe au mji...", "ابحث...")) },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val options = listOf(
                    "ALL" to tr(language, "All", "Wote", "الكل"),
                    "GPS" to tr(language, "GPS Verified", "GPS Halisi", "GPS"),
                    "PLUS" to "Muumini Plus",
                    "SUSPENDED" to tr(language, "Suspended", "Waliozuiwa", "موقوف")
                )
                items(options) { (key, label) ->
                    FilterChip(selected = filter == key, onClick = { filter = key }, label = { Text(label) })
                }
            }
        }

        when (usersState) {
            is CloudUiState.Loading -> item {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = DeepIslamicGreen)
                }
            }
            is CloudUiState.Error -> item {
                ErrorBanner(usersState.message)
            }
            is CloudUiState.Success -> {
                if (filtered.isEmpty()) {
                    item {
                        EmptyStateCard(
                            tr(
                                language,
                                "No signed-in users match your filter yet.",
                                "Hakuna watumiaji walioingia wanaolingana na kichujio hiki bado.",
                                "لا يوجد مستخدمون."
                            )
                        )
                    }
                } else {
                    items(filtered, key = { it.userId }) { user ->
                        val isTargetAdmin = user.userId in adminUidSet ||
                            AdminAuthAccess.isBootstrappedAdminEmail(user.email, true)
                        val isSuspended = user.resolvedAccountStatus() == UserAccountStatus.SUSPENDED
                        val isPlus = user.resolvedSupporterTier() == SupporterTier.PLUS
                        val updatedStr = remember(user.updatedAt) {
                            user.updatedAt?.toDate()?.let {
                                SimpleDateFormat("d MMM, HH:mm", Locale.getDefault()).format(it)
                            } ?: "--"
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isSuspended) MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(if (isPlus) AntiqueGold else DeepIslamicGreen),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                if (isTargetAdmin) Icons.Rounded.AdminPanelSettings else Icons.Rounded.People,
                                                null,
                                                tint = IvoryText,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(user.displayName, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                user.email.ifBlank { user.userId },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        if (isPlus) {
                                            IslamicPillBadge("PLUS", containerColor = LuminousGold.copy(alpha = 0.25f), contentColor = DeepIslamicGreen)
                                        }
                                        if (isTargetAdmin) {
                                            IslamicPillBadge("ADMIN")
                                        }
                                    }
                                }

                                // Real Location card
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            if (user.gpsVerified) Icons.Rounded.GpsFixed else Icons.Rounded.LocationOn,
                                            null,
                                            tint = DeepIslamicGreen,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                "${user.locationName}, ${user.country}",
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                            Text(
                                                "Lat ${String.format(Locale.US, "%.4f", user.latitude)}, Lon ${String.format(Locale.US, "%.4f", user.longitude)} • ${user.resolvedLocationSource().labelSw}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                val coords = "${String.format(Locale.US, "%.6f", user.latitude)}, ${String.format(Locale.US, "%.6f", user.longitude)}"
                                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                cm.setPrimaryClip(ClipData.newPlainText("GPS Coordinates", "${user.displayName}: ${user.locationName} ($coords)"))
                                                Toast.makeText(
                                                    context,
                                                    tr(language, "Copied: $coords", "Imenakiliwa: $coords", "تم النسخ"),
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        ) {
                                            Icon(
                                                Icons.Rounded.ContentCopy,
                                                tr(language, "Copy coordinates", "Nakili GPS", "نسخ"),
                                                tint = DeepIslamicGreen,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                val label = Uri.encode("${user.displayName} - ${user.locationName}")
                                                val geoUri = Uri.parse("geo:${user.latitude},${user.longitude}?q=${user.latitude},${user.longitude}($label)")
                                                val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=${user.latitude},${user.longitude}")
                                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, geoUri)) }
                                                    .recoverCatching { context.startActivity(Intent(Intent.ACTION_VIEW, webUri)) }
                                                    .onFailure {
                                                        Toast.makeText(context, "${user.latitude}, ${user.longitude}", Toast.LENGTH_SHORT).show()
                                                    }
                                            },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Icon(Icons.Rounded.Map, null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(tr(language, "Map", "Ramani", "خريطة"))
                                        }
                                    }
                                }

                                if (!user.lastActivityTitle.isNullOrBlank()) {
                                    Text(
                                        "${tr(language, "Latest", "Shughuli ya mwisho", "آخر نشاط")}: ${user.lastActivityTitle} • $updatedStr",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    Text(
                                        "${tr(language, "Last seen", "Alionekana", "آخر ظهور")}: $updatedStr",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onTogglePlus(user) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.Star, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (isPlus) "Plus ON" else "Set Plus", maxLines = 1)
                                    }
                                    if (user.userId != currentUid) {
                                        OutlinedButton(
                                            onClick = { onToggleStatus(user) },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.PersonOff, null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                if (isSuspended) tr(language, "Activate", "Fungua", "تفعيل")
                                                else tr(language, "Suspend", "Simamisha", "إيقاف"),
                                                maxLines = 1
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { onToggleAdmin(user, isTargetAdmin) },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                if (isTargetAdmin) "-Admin" else "+Admin",
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminActivitiesTab(
    language: AppLanguage,
    activitiesState: CloudUiState<List<CloudUserActivity>>,
    onModerate: (String, ActivityStatus, String?) -> Unit,
    onDelete: (String) -> Unit
) {
    var selectedType by remember { mutableStateOf("ALL") }
    var noteDialogActivity by remember { mutableStateOf<CloudUserActivity?>(null) }
    var noteText by remember { mutableStateOf("") }

    if (noteDialogActivity != null) {
        val target = noteDialogActivity!!
        AlertDialog(
            onDismissRequest = { noteDialogActivity = null },
            title = { Text(tr(language, "Moderate Activity", "Simamia Shughuli", "إدارة النشاط")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(target.title, style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text(tr(language, "Admin note (optional)", "Maelezo ya Admin (hiari)", "ملاحظة")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onModerate(target.id, ActivityStatus.REVIEWED, noteText.ifBlank { null })
                    noteDialogActivity = null
                    noteText = ""
                }) { Text(tr(language, "Mark Reviewed", "Imekaguliwa", "تمت المراجعة")) }
            },
            dismissButton = {
                TextButton(onClick = {
                    onModerate(target.id, ActivityStatus.FLAGGED, noteText.ifBlank { null })
                    noteDialogActivity = null
                    noteText = ""
                }) { Text(tr(language, "Flag", "Weka Alama", "إبلاغ"), color = MaterialTheme.colorScheme.error) }
            }
        )
    }

    val activities = (activitiesState as? CloudUiState.Success)?.data.orEmpty()
    val filtered = remember(activities, selectedType) {
        if (selectedType == "ALL") activities
        else activities.filter { it.activityType == selectedType }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedType == "ALL",
                        onClick = { selectedType = "ALL" },
                        label = { Text(tr(language, "All (${activities.size})", "Zote (${activities.size})", "الكل")) }
                    )
                }
                items(ActivityType.entries) { t ->
                    FilterChip(
                        selected = selectedType == t.wire,
                        onClick = { selectedType = t.wire },
                        label = { Text(if (language == AppLanguage.KISWAHILI) t.labelSw else t.labelEn) }
                    )
                }
            }
        }

        when (activitiesState) {
            is CloudUiState.Loading -> item {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = DeepIslamicGreen)
                }
            }
            is CloudUiState.Error -> item { ErrorBanner(activitiesState.message) }
            is CloudUiState.Success -> {
                if (filtered.isEmpty()) {
                    item {
                        EmptyStateCard(
                            tr(
                                language,
                                "No user activities recorded in this category yet.",
                                "Bado hakuna shughuli zilizorekodiwa kwenye kundi hili.",
                                "لا توجد أنشطة مسجلة."
                            )
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { act ->
                        val dateStr = remember(act.createdAt) {
                            act.createdAt?.toDate()?.let {
                                SimpleDateFormat("d MMM, HH:mm", Locale.getDefault()).format(it)
                            } ?: "--"
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IslamicPillBadge(
                                        text = if (language == AppLanguage.KISWAHILI) act.resolvedType().labelSw else act.resolvedType().labelEn
                                    )
                                    IslamicPillBadge(
                                        text = if (language == AppLanguage.KISWAHILI) act.resolvedStatus().labelSw else act.resolvedStatus().labelEn,
                                        containerColor = when (act.resolvedStatus()) {
                                            ActivityStatus.REVIEWED -> MaterialTheme.colorScheme.primaryContainer
                                            ActivityStatus.FLAGGED -> MaterialTheme.colorScheme.errorContainer
                                            ActivityStatus.LOGGED -> MaterialTheme.colorScheme.secondaryContainer
                                        },
                                        contentColor = when (act.resolvedStatus()) {
                                            ActivityStatus.FLAGGED -> MaterialTheme.colorScheme.onErrorContainer
                                            else -> DeepIslamicGreen
                                        }
                                    )
                                }
                                Text(act.title, style = MaterialTheme.typography.titleSmall)
                                if (act.details.isNotBlank()) {
                                    Text(act.details, style = MaterialTheme.typography.bodySmall)
                                }
                                Text(
                                    "${act.userName} • ${act.locationName} (${String.format(Locale.US, "%.3f", act.latitude)}, ${String.format(Locale.US, "%.3f", act.longitude)}) • $dateStr",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (!act.adminNote.isNullOrBlank()) {
                                    Text(
                                        "Admin: ${act.adminNote}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = {
                                        noteDialogActivity = act
                                        noteText = act.adminNote.orEmpty()
                                    }) {
                                        Icon(Icons.Rounded.Flag, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(tr(language, "Review / Flag", "Kagua", "مراجعة"))
                                    }
                                    IconButton(onClick = { onDelete(act.id) }) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            tr(language, "Delete activity", "Futa shughuli", "حذف"),
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMonetizationTab(
    language: AppLanguage,
    paymentsState: CloudUiState<List<MonetizationPayment>>,
    users: List<CloudUserProfile>,
    currentConfig: AppMonetizationConfig,
    onReviewPayment: (MonetizationPayment, Boolean) -> Unit,
    onSaveConfig: (AppMonetizationConfig) -> Unit
) {
    val payments = (paymentsState as? CloudUiState.Success)?.data.orEmpty()
    val approvedTzs = remember(payments) {
        payments.filter { it.resolvedStatus() == PaymentStatus.APPROVED }.sumOf { it.amountTzs }
    }
    val pendingCount = payments.count { it.resolvedStatus() == PaymentStatus.PENDING }
    val plusCount = users.count { it.resolvedSupporterTier() == SupporterTier.PLUS }

    var adsEnabled by remember(currentConfig) { mutableStateOf(currentConfig.adsEnabled) }
    var sponsorTitle by remember(currentConfig) { mutableStateOf(currentConfig.sponsorTitle) }
    var sponsorSubtitle by remember(currentConfig) { mutableStateOf(currentConfig.sponsorSubtitle) }
    var sponsorCta by remember(currentConfig) { mutableStateOf(currentConfig.sponsorCtaLabel) }
    var sponsorUrl by remember(currentConfig) { mutableStateOf(currentConfig.sponsorTargetUrl) }
    var monthlyTzs by remember(currentConfig) { mutableStateOf(currentConfig.plusMonthlyTzs.toString()) }
    var yearlyTzs by remember(currentConfig) { mutableStateOf(currentConfig.plusYearlyTzs.toString()) }
    var mpesaNum by remember(currentConfig) { mutableStateOf(currentConfig.mpesaNumber) }
    var mixxNum by remember(currentConfig) { mutableStateOf(currentConfig.mixxNumber) }
    var airtelNum by remember(currentConfig) { mutableStateOf(currentConfig.airtelNumber) }
    var recipientName by remember(currentConfig) { mutableStateOf(currentConfig.paymentRecipientName) }
    var admobBanner by remember(currentConfig) { mutableStateOf(currentConfig.admobBannerUnitId) }
    var admobInterstitial by remember(currentConfig) { mutableStateOf(currentConfig.admobInterstitialUnitId) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Revenue Dashboard Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DeepIslamicGreen),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.MonetizationOn, null, tint = LuminousGold)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            tr(language, "Muumini Revenue & Ads Hub", "Kituo cha Mapato & Matangazo", "إيرادات التطبيق"),
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryText
                        )
                    }
                    Text(
                        "TZS ${NumberFormat.getNumberInstance(Locale.US).format(approvedTzs)}",
                        style = MaterialTheme.typography.displaySmall,
                        color = LuminousGold,
                        fontWeight = FontWeight.Bold
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        AdminStatMini("$pendingCount", tr(language, "Pending", "Yanasubiri", "معلق"))
                        AdminStatMini("$plusCount", "Plus Users")
                        AdminStatMini("${currentConfig.sponsorClicks}", tr(language, "Ad Clicks", "Mibofyo Ads", "نقرات"))
                    }
                }
            }
        }

        // Payments verification queue
        item {
            Text(
                tr(language, "Payment Confirmations (${payments.size})", "Uthibitisho wa Malipo (${payments.size})", "المدفوعات"),
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (payments.isEmpty()) {
            item {
                EmptyStateCard(
                    tr(
                        language,
                        "No payments submitted yet. When users upgrade to Muumini Plus, send Sadaqah, or buy Halal sponsorships, their confirmations appear here for your approval.",
                        "Bado hakuna malipo yaliyotumwa. Watumiaji wakituma uthibitisho wa Muumini Plus, Sadaka au Udhamini, yataonekana hapa uyathibitishe.",
                        "لا توجد مدفوعات بعد."
                    )
                )
            }
        } else {
            items(payments, key = { it.id }) { pay ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            IslamicPillBadge(pay.resolvedPlanType().labelSw)
                            IslamicPillBadge(
                                text = pay.resolvedStatus().labelSw,
                                containerColor = when (pay.resolvedStatus()) {
                                    PaymentStatus.APPROVED -> MaterialTheme.colorScheme.primaryContainer
                                    PaymentStatus.REJECTED -> MaterialTheme.colorScheme.errorContainer
                                    PaymentStatus.PENDING -> LuminousGold.copy(alpha = 0.25f)
                                },
                                contentColor = DeepIslamicGreen
                            )
                        }
                        Text(
                            "${pay.userName} • TZS ${NumberFormat.getNumberInstance(Locale.US).format(pay.amountTzs)}",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            "${pay.resolvedChannel().labelSw} • Ref: ${pay.transactionRef}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (!pay.payerPhone.isNullOrBlank()) {
                            Text("Simu: ${pay.payerPhone}", style = MaterialTheme.typography.labelSmall)
                        }
                        if (!pay.note.isNullOrBlank()) {
                            Text(pay.note, style = MaterialTheme.typography.bodySmall)
                        }
                        if (pay.resolvedStatus() == PaymentStatus.PENDING) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onReviewPayment(pay, true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, null, tint = LuminousGold, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(tr(language, "Approve", "Idhinisha", "موافقة"), color = ChampagneGold)
                                }
                                OutlinedButton(
                                    onClick = { onReviewPayment(pay, false) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Close, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(tr(language, "Reject", "Kataa", "رفض"))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Monetization Settings & Halal Ads Config
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        tr(language, "Configure Income Channels & Halal Ads", "Sanidi Njia za Kipato & Matangazo", "إعدادات الأرباح والإعلانات"),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tr(language, "Show Sponsored Halal Banner", "Onyesha Tangazo la Udhamini (Halal)", "تفعيل الإعلانات الحلال"))
                            Text(
                                tr(language, "Hidden automatically for Muumini Plus members", "Hufichwa kiotomatiki kwa wanachama wa Plus", "مخفي لمشتركي Plus"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = adsEnabled, onCheckedChange = { adsEnabled = it })
                    }
                    OutlinedTextField(
                        value = sponsorTitle,
                        onValueChange = { sponsorTitle = it },
                        label = { Text(tr(language, "Sponsor Headline", "Kichwa cha Tangazo", "عنوان الإعلان")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = sponsorSubtitle,
                        onValueChange = { sponsorSubtitle = it },
                        label = { Text(tr(language, "Sponsor Details", "Maelezo ya Tangazo", "وصف الإعلان")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = sponsorCta,
                            onValueChange = { sponsorCta = it },
                            label = { Text("CTA") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = sponsorUrl,
                            onValueChange = { sponsorUrl = it },
                            label = { Text("Target URL / WhatsApp") },
                            singleLine = true,
                            modifier = Modifier.weight(2f)
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text(
                        tr(language, "Muumini Plus Pricing & Mobile Money (Tanzania)", "Bei ya Muumini Plus & Namba za Malipo", "الأسعار والدفع"),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = monthlyTzs,
                            onValueChange = { monthlyTzs = it },
                            label = { Text("Plus Monthly (TZS)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = yearlyTzs,
                            onValueChange = { yearlyTzs = it },
                            label = { Text("Plus Yearly (TZS)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = recipientName,
                        onValueChange = { recipientName = it },
                        label = { Text(tr(language, "Account / Business Name", "Jina la Mpokeaji / Biashara", "اسم المستلم")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = mpesaNum,
                        onValueChange = { mpesaNum = it },
                        label = { Text("M-Pesa / Lipa Namba") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = mixxNum,
                        onValueChange = { mixxNum = it },
                        label = { Text("Mixx by Yas (Tigo Pesa)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = airtelNum,
                        onValueChange = { airtelNum = it },
                        label = { Text("Airtel Money") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text(
                        tr(language, "Google AdMob Unit IDs (For Play Store Release)", "Google AdMob IDs (Kwa Play Store)", "معرفات AdMob"),
                        style = MaterialTheme.typography.titleSmall
                    )
                    OutlinedTextField(
                        value = admobBanner,
                        onValueChange = { admobBanner = it },
                        label = { Text("AdMob Banner Unit ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = admobInterstitial,
                        onValueChange = { admobInterstitial = it },
                        label = { Text("AdMob Interstitial Unit ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            onSaveConfig(
                                currentConfig.copy(
                                    adsEnabled = adsEnabled,
                                    sponsorTitle = sponsorTitle,
                                    sponsorSubtitle = sponsorSubtitle,
                                    sponsorCtaLabel = sponsorCta.ifBlank { "Wasiliana" },
                                    sponsorTargetUrl = sponsorUrl,
                                    plusMonthlyTzs = monthlyTzs.toLongOrNull()?.coerceIn(500L, 1_000_000L) ?: 3000L,
                                    plusYearlyTzs = yearlyTzs.toLongOrNull()?.coerceIn(1000L, 10_000_000L) ?: 25000L,
                                    paymentRecipientName = recipientName,
                                    mpesaNumber = mpesaNum,
                                    mixxNumber = mixxNum,
                                    airtelNumber = airtelNum,
                                    admobBannerUnitId = admobBanner,
                                    admobInterstitialUnitId = admobInterstitial
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_save_monetization_button")
                    ) {
                        Text(tr(language, "Save Monetization Settings", "Hifadhi Mipangilio ya Mapato", "حفظ الإعدادات"), color = ChampagneGold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminBroadcastTab(
    language: AppLanguage,
    currentConfig: AppMonetizationConfig,
    onSaveConfig: (AppMonetizationConfig) -> Unit
) {
    var active by remember(currentConfig) { mutableStateOf(currentConfig.announcementActive) }
    var title by remember(currentConfig) { mutableStateOf(currentConfig.announcementTitle) }
    var body by remember(currentConfig) { mutableStateOf(currentConfig.announcementBody) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Campaign, null, tint = DeepIslamicGreen)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            tr(language, "Global App Announcement", "Tangazo la Watumiaji Wote", "إعلان عام"),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(tr(language, "Show Announcement on Home", "Onyesha Tangazo Nyumbani", "إظهار الإعلان"))
                        Switch(checked = active, onCheckedChange = { active = it })
                    }
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(tr(language, "Announcement Title", "Kichwa cha Tangazo", "العنوان")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it },
                        label = { Text(tr(language, "Announcement Message", "Ujumbe wa Tangazo", "الرسالة")) },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onSaveConfig(
                                currentConfig.copy(
                                    announcementActive = active,
                                    announcementTitle = title,
                                    announcementBody = body
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(tr(language, "Publish Broadcast", "Chapisha Tangazo", "نشر الإعلان"), color = ChampagneGold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminStatMini(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = ChampagneGold, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = IvoryText.copy(alpha = 0.8f))
    }
}

@Composable
private fun ErrorBanner(message: String) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.onErrorContainer,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(14.dp)
        )
    }
}

@Composable
private fun EmptyStateCard(message: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.History, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(10.dp))
            Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
