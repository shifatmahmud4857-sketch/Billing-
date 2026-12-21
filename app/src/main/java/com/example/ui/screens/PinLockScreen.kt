package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backspace
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.AppConstants
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.StatusDanger

@Composable
fun PinLockScreen(
    isSetupMode: Boolean,
    biometricEnabled: Boolean,
    biometricAvailable: Boolean,
    onSetupPin: (String) -> Unit,
    onVerifyPin: (String, (Boolean) -> Unit) -> Unit,
    onRequestBiometric: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pinInput by remember(isSetupMode) { mutableStateOf("") }
    var firstPin by remember(isSetupMode) { mutableStateOf<String?>(null) }
    var errorText by remember(isSetupMode) { mutableStateOf<String?>(null) }

    // Auto-trigger biometric prompt once when opening locked screen
    LaunchedEffect(isSetupMode, biometricEnabled, biometricAvailable) {
        if (!isSetupMode && biometricEnabled && biometricAvailable) {
            onRequestBiometric()
        }
    }

    fun handleDigit(digit: String) {
        if (pinInput.length < 6) {
            pinInput += digit
            errorText = null
        }
    }

    fun handleBackspace() {
        if (pinInput.isNotEmpty()) {
            pinInput = pinInput.dropLast(1)
            errorText = null
        }
    }

    fun handleSubmit() {
        if (isSetupMode) {
            if (firstPin == null) {
                if (pinInput.length !in 4..6) {
                    errorText = "৪ থেকে ৬ ডিজিটের PIN দিন"
                    return
                }
                firstPin = pinInput
                pinInput = ""
                errorText = null
            } else {
                if (pinInput != firstPin) {
                    errorText = "PIN মিলেনি! আবার চেষ্টা করুন"
                    pinInput = ""
                    return
                }
                onSetupPin(pinInput)
            }
        } else {
            if (pinInput.length < 4) {
                errorText = "সঠিক PIN দিন (৪-৬ ডিজিট)"
                return
            }
            onVerifyPin(pinInput) { ok ->
                if (!ok) {
                    errorText = "ভুল PIN! আবার চেষ্টা করুন"
                    pinInput = ""
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NavyDeep)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_wifi_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            NavyDeep.copy(alpha = 0.85f),
                            NavyPrimary.copy(alpha = 0.94f),
                            NavyDeep.copy(alpha = 0.98f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Branding header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(SkyAccent.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isSetupMode) Icons.Rounded.Wifi else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = SkyContainer,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Text(
                    text = "Bill Collect",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = CrispWhite
                )
                Text(
                    text = when {
                        isSetupMode && firstPin == null -> "প্রথমবার প্রবেশ: ৪-৬ ডিজিটের PIN সেট করুন"
                        isSetupMode && firstPin != null -> "নিশ্চিত করতে একই PIN পুনরায় লিখুন"
                        else -> "অ্যাপ খুলতে আপনার PIN দিন"
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = SkyContainer,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(20.dp))

            // PIN Dots indicator
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val dotsCount = maxOf(4, pinInput.length)
                    for (i in 0 until dotsCount.coerceAtMost(6)) {
                        val filled = i < pinInput.length
                        Box(
                            modifier = Modifier
                                .size(if (filled) 18.dp else 15.dp)
                                .clip(CircleShape)
                                .background(if (filled) CrispWhite else CrispWhite.copy(alpha = 0.25f))
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                AnimatedVisibility(visible = errorText != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = StatusDanger.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = errorText.orEmpty(),
                            color = Color(0xFFFFB4AB),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Number Keypad
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9")
                )
                rows.forEach { row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        row.forEach { digit ->
                            KeypadCircleButton(
                                label = digit,
                                onClick = { handleDigit(digit) },
                                modifier = Modifier.testTag("pin_key_$digit")
                            )
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Biometric button or Reset slot
                    if (!isSetupMode && biometricEnabled && biometricAvailable) {
                        Surface(
                            modifier = Modifier
                                .size(70.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onRequestBiometric)
                                .testTag("pin_biometric_button"),
                            shape = CircleShape,
                            color = SkyAccent.copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, SkyContainer.copy(alpha = 0.5f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Fingerprint,
                                    contentDescription = "Unlock with Fingerprint",
                                    tint = CrispWhite,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    } else {
                        Spacer(Modifier.size(70.dp))
                    }

                    KeypadCircleButton(
                        label = "0",
                        onClick = { handleDigit("0") },
                        modifier = Modifier.testTag("pin_key_0")
                    )

                    Surface(
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                            .clickable(onClick = { handleBackspace() })
                            .testTag("pin_backspace_button"),
                        shape = CircleShape,
                        color = CrispWhite.copy(alpha = 0.1f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Backspace,
                                contentDescription = "Delete Digit",
                                tint = CrispWhite,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

                Button(
                    onClick = { handleSubmit() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrispWhite,
                        contentColor = NavyPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("pin_submit_button")
                ) {
                    Text(
                        text = when {
                            isSetupMode && firstPin == null -> "পরবর্তী ধাপ (Next)"
                            isSetupMode -> "PIN সেট করুন (Confirm)"
                            else -> "Unlock করুন"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (isSetupMode && firstPin != null) {
                    OutlinedButton(
                        onClick = {
                            firstPin = null
                            pinInput = ""
                            errorText = null
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SkyContainer.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrispWhite),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("আবার শুরু থেকে দিন")
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Developer Footer
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${AppConstants.DEVELOPER_BY} ${AppConstants.DEVELOPER_NAME}",
                    style = MaterialTheme.typography.labelMedium,
                    color = SkyContainer,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = AppConstants.DEVELOPER_CONTACT,
                    style = MaterialTheme.typography.labelSmall,
                    color = CrispWhite.copy(alpha = 0.72f)
                )
            }
        }
    }
}

@Composable
private fun KeypadCircleButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .size(70.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = CrispWhite.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, CrispWhite.copy(alpha = 0.16f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold,
                color = CrispWhite
            )
        }
    }
}
