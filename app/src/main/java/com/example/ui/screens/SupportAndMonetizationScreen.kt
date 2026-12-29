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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.cloud.AppMonetizationConfig
import com.example.cloud.CloudUiState
import com.example.cloud.CloudUserProfile
import com.example.cloud.MonetizationPayment
import com.example.cloud.PaymentChannel
import com.example.cloud.PaymentPlanType
import com.example.cloud.PaymentStatus
import com.example.cloud.SupporterTier
import com.example.cloud.onGoogleSignInClicked
import com.example.data.model.AppLanguage
import com.example.ui.components.IslamicPillBadge
import com.example.ui.components.tr
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepIslamicGreen
import com.example.ui.theme.IvoryText
import com.example.ui.theme.LuminousGold
import com.google.firebase.auth.FirebaseUser
import java.text.NumberFormat
import java.util.Locale

@Composable
fun SupportAndMonetizationScreen(
    language: AppLanguage,
    currentUser: FirebaseUser?,
    ownProfile: CloudUserProfile?,
    appConfig: AppMonetizationConfig,
    ownPaymentsState: CloudUiState<List<MonetizationPayment>>,
    actionFeedback: String?,
    onClearFeedback: () -> Unit,
    onSubmitPayment: (PaymentPlanType, Long, PaymentChannel, String, String?, String?) -> Unit,
    onAuthChanged: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var selectedPlan by remember { mutableStateOf(PaymentPlanType.PLUS_MONTHLY) }
    var selectedChannel by remember { mutableStateOf(PaymentChannel.MPESA_TZ) }
    var amountInput by remember(appConfig, selectedPlan) {
        mutableStateOf(
            when (selectedPlan) {
                PaymentPlanType.PLUS_MONTHLY -> appConfig.plusMonthlyTzs.toString()
                PaymentPlanType.PLUS_YEARLY -> appConfig.plusYearlyTzs.toString()
                PaymentPlanType.SADAQAH_SUPPORT -> "5000"
                PaymentPlanType.HALAL_SPONSORSHIP -> "30000"
            }
        )
    }
    var txRef by remember { mutableStateOf("") }
    var payerPhone by remember { mutableStateOf("") }
    var payerNote by remember { mutableStateOf("") }
    var isSigningIn by remember { mutableStateOf(false) }

    LaunchedEffect(actionFeedback) {
        if (!actionFeedback.isNullOrBlank()) {
            Toast.makeText(context, actionFeedback, Toast.LENGTH_LONG).show()
            onClearFeedback()
        }
    }

    val isPlusActive = ownProfile?.resolvedSupporterTier() == SupporterTier.PLUS
    val myPayments = (ownPaymentsState as? CloudUiState.Success)?.data.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("support_monetization_screen")
    ) {
        Surface(color = DeepIslamicGreen, shadowElevation = 4.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, tr(language, "Back", "Rudi", "رجوع"), tint = ChampagneGold)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        tr(language, "Muumini Plus & Support", "Muumini Plus & Sapoti", "الدعم والاشتراك"),
                        style = MaterialTheme.typography.titleMedium,
                        color = IvoryText
                    )
                    Text(
                        tr(language, "Support Islamic dawah & Halal sponsorship", "Changia Da'wah au Tangaza Biashara ya Halal", "ادعم التطبيق"),
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Plus Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepIslamicGreen),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Star, null, tint = LuminousGold)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (isPlusActive) {
                                    tr(language, "Muumini Plus Active!", "Muumini Plus Imewashwa!", "اشتراك Plus مفعل!")
                                } else {
                                    tr(language, "Upgrade to Muumini Plus", "Jiunge na Muumini Plus", "الترقية إلى Muumini Plus")
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = ChampagneGold
                            )
                        }
                        Text(
                            tr(
                                language,
                                "• Ad-free experience (no sponsored banners)\n• Supporter badge & priority cloud sync\n• Support free Islamic education across Tanzania (aljumahtz)",
                                "• Matumizi bila matangazo ya udhamini\n• Beji ya Mchangiaji & hifadhi ya wingu\n• Kuunga mkono elimu ya Kiislamu Tanzania (aljumahtz)",
                                "• بدون إعلانات\n• شارة داعم ومزامنة سحابية"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = IvoryText.copy(alpha = 0.92f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IslamicPillBadge(
                                text = "TZS ${NumberFormat.getNumberInstance(Locale.US).format(appConfig.plusMonthlyTzs)} / ${tr(language, "mo", "mwezi", "شهر")}",
                                containerColor = LuminousGold.copy(alpha = 0.22f),
                                contentColor = ChampagneGold
                            )
                            IslamicPillBadge(
                                text = "TZS ${NumberFormat.getNumberInstance(Locale.US).format(appConfig.plusYearlyTzs)} / ${tr(language, "yr", "mwaka", "سنة")}",
                                containerColor = LuminousGold.copy(alpha = 0.22f),
                                contentColor = ChampagneGold
                            )
                        }
                    }
                }
            }

            // Tanzania Direct Mobile Money Numbers
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.VolunteerActivism, null, tint = DeepIslamicGreen)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                tr(language, "Official Payment Channels (Tanzania)", "Namba Rasmi za Malipo (Tanzania)", "قنوات الدفع الرسمية"),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Text(
                            "${tr(language, "Recipient", "Mpokeaji", "المستلم")}: ${appConfig.paymentRecipientName}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        CopyablePayRow("M-Pesa Tanzania", appConfig.mpesaNumber, context)
                        CopyablePayRow("Mixx by Yas (Tigo Pesa)", appConfig.mixxNumber, context)
                        CopyablePayRow("Airtel Money", appConfig.airtelNumber, context)

                        OutlinedButton(
                            onClick = {
                                val dial = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+255615194859"))
                                runCatching { context.startActivity(dial) }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Call, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(tr(language, "Call / WhatsApp +255 615 194 859", "Piga / WhatsApp +255 615 194 859", "اتصل +255615194859"))
                        }
                    }
                }
            }

            // Submit Payment Confirmation (optional login prompt if guest)
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.MonetizationOn, null, tint = DeepIslamicGreen)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                tr(language, "Submit Payment Confirmation", "Thibitisha Malipo Yako", "تأكيد الدفع"),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        if (currentUser == null) {
                            Text(
                                tr(
                                    language,
                                    "Login is optional in Muumini. Sign in with Google below only if you want to submit your payment confirmation for automatic Muumini Plus activation.",
                                    "Kuingia ni hiari katika Muumini. Ingia na Google hapa chini endapo unataka kutuma kumbukumbu ya malipo ili akaunti yako iwashwe Muumini Plus.",
                                    "سجل الدخول لإرسال تأكيد الدفع."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = {
                                    isSigningIn = true
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        onAuthSuccess = {
                                            isSigningIn = false
                                            onAuthChanged()
                                        },
                                        onAuthError = { msg ->
                                            isSigningIn = false
                                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                        },
                                        scope = scope,
                                        onAuthCancelled = { isSigningIn = false }
                                    )
                                },
                                enabled = !isSigningIn,
                                colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("support_google_signin_button")
                            ) {
                                if (isSigningIn) {
                                    CircularProgressIndicator(Modifier.size(18.dp), ChampagneGold, strokeWidth = 2.dp)
                                    Spacer(Modifier.width(8.dp))
                                }
                                Text(tr(language, "Sign in with Google to Confirm", "Ingia na Google Kuthibitisha", "تسجيل الدخول"), color = ChampagneGold)
                            }
                        } else {
                            Text(tr(language, "Select Plan / Purpose", "Chagua Kifurushi / Lengo", "اختر الخطة"), style = MaterialTheme.typography.labelLarge)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PaymentPlanType.entries) { plan ->
                                    FilterChip(
                                        selected = selectedPlan == plan,
                                        onClick = { selectedPlan = plan },
                                        label = { Text(if (language == AppLanguage.KISWAHILI) plan.labelSw else plan.labelEn) }
                                    )
                                }
                            }
                            Text(tr(language, "Payment Channel", "Njia ya Malipo", "طريقة الدفع"), style = MaterialTheme.typography.labelLarge)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PaymentChannel.entries) { ch ->
                                    FilterChip(
                                        selected = selectedChannel == ch,
                                        onClick = { selectedChannel = ch },
                                        label = { Text(if (language == AppLanguage.KISWAHILI) ch.labelSw else ch.labelEn) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = amountInput,
                                onValueChange = { amountInput = it },
                                label = { Text(tr(language, "Amount Paid (TZS)", "Kiasi Ulicholipia (TZS)", "المبلغ")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = txRef,
                                onValueChange = { txRef = it },
                                label = { Text(tr(language, "Transaction Reference / SMS Code", "Namba ya Muamala (mf. MP2612...)", "رقم العملية")) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = payerPhone,
                                onValueChange = { payerPhone = it },
                                label = { Text(tr(language, "Sender Phone (optional)", "Namba Iliyotuma (hiari)", "رقم المرسل")) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = payerNote,
                                onValueChange = { payerNote = it },
                                label = { Text(tr(language, "Note / Business Ad Info (optional)", "Maelezo / Tangazo la Biashara (hiari)", "ملاحظة")) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    val amt = amountInput.replace(",", "").trim().toLongOrNull() ?: 0L
                                    if (amt < 500L || txRef.trim().length < 3) {
                                        Toast.makeText(
                                            context,
                                            tr(language, "Enter amount (>= 500 TZS) and valid reference.", "Weka kiasi (>= 500 TZS) na namba ya muamala.", "أدخل بيانات صحيحة"),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        onSubmitPayment(
                                            selectedPlan,
                                            amt,
                                            selectedChannel,
                                            txRef.trim(),
                                            payerPhone.trim().ifBlank { null },
                                            payerNote.trim().ifBlank { null }
                                        )
                                        txRef = ""
                                        payerNote = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("submit_payment_button")
                            ) {
                                Icon(Icons.Rounded.CheckCircle, null, tint = LuminousGold, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(tr(language, "Send Payment Confirmation", "Tuma Uthibitisho", "إرسال التأكيد"), color = ChampagneGold)
                            }
                        }
                    }
                }
            }

            if (currentUser != null && myPayments.isNotEmpty()) {
                item {
                    Text(
                        tr(language, "My Payment Submissions", "Historia ya Malipo Yangu", "سجل مدفوعاتي"),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                items(myPayments, key = { it.id }) { pay ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pay.resolvedPlanType().labelSw, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "TZS ${NumberFormat.getNumberInstance(Locale.US).format(pay.amountTzs)} • Ref: ${pay.transactionRef}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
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
                    }
                }
            }
        }
    }
}

@Composable
private fun CopyablePayRow(label: String, number: String, context: Context) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(label, style = MaterialTheme.typography.labelMedium)
                Text(number, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            IconButton(onClick = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText(label, number))
                Toast.makeText(context, "Imenakiliwa: $number", Toast.LENGTH_SHORT).show()
            }) {
                Icon(Icons.Rounded.ContentCopy, "Nakili $label")
            }
        }
    }
}
