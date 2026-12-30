package io.github.kvxrlixd.thedaybetween.ui.lock

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.kvxrlixd.thedaybetween.security.AppLockManager
import io.github.kvxrlixd.thedaybetween.security.BiometricHelper
import io.github.kvxrlixd.thedaybetween.security.LockType
import io.github.kvxrlixd.thedaybetween.security.PinCheckResult
import io.github.kvxrlixd.thedaybetween.ui.components.AppIcons
import io.github.kvxrlixd.thedaybetween.ui.theme.DayBetweenTheme
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun LockScreen(
    lockManager: AppLockManager,
    overrideLockType: LockType? = null,
    title: String? = null,
    subtitle: String? = null,
    allowCancel: Boolean = false,
    onCancel: (() -> Unit)? = null,
    verifyMode: Boolean = true,
    allowBiometric: Boolean = true,
    onSecretConfirmed: ((String) -> Unit)? = null,
) {
    val context = LocalContext.current
    val extras = DayBetweenTheme.extras
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val storedType by lockManager.lockType.collectAsState()
    val biometricEnabled by lockManager.biometricEnabled.collectAsState()
    val activeType = overrideLockType ?: storedType
    val showBiometric = verifyMode && allowBiometric && biometricEnabled && BiometricHelper.canAuthenticate(context)

    var secret by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var remainingSec by remember { mutableLongStateOf(lockManager.remainingLockoutSeconds()) }
    val shakeOffset = remember { Animatable(0f) }

    fun triggerBiometric() {
        BiometricHelper.prompt(
            context = context,
            onSuccess = {
                lockManager.unlockViaBiometric()
                onSecretConfirmed?.invoke("")
            },
            onError = { err -> message = err },
        )
    }

    LaunchedEffect(showBiometric) {
        if (showBiometric && remainingSec == 0L) {
            triggerBiometric()
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            remainingSec = lockManager.remainingLockoutSeconds()
            delay(500L)
        }
    }

    suspend fun triggerShake() {
        listOf(-18f, 18f, -12f, 12f, -6f, 0f).forEach { target ->
            shakeOffset.animateTo(target, tween(45))
        }
    }

    fun submit(value: String) {
        val minLen = 4
        if (busy || remainingSec > 0L) return
        if (!verifyMode) {
            if (value.length < minLen) {
                message = "Use at least $minLen characters"
                return
            }
            onSecretConfirmed?.invoke(value)
            secret = ""
            return
        }
        if (value.isEmpty()) return
        busy = true
        scope.launch {
            val result = withContext(Dispatchers.Default) { lockManager.verifyAndUnlock(value) }
            busy = false
            when (result) {
                PinCheckResult.UNLOCKED -> {
                    message = null
                    secret = ""
                    onSecretConfirmed?.invoke(value)
                }
                PinCheckResult.WRONG_PIN -> {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    message = if (activeType == LockType.PIN) "Wrong PIN. Try again." else "Wrong password. Try again."
                    secret = ""
                    triggerShake()
                }
                PinCheckResult.LOCKED_OUT -> {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    remainingSec = lockManager.remainingLockoutSeconds()
                    message = "Too many attempts."
                    secret = ""
                    triggerShake()
                }
            }
        }
    }

    val isLockedOut = verifyMode && remainingSec > 0L
    val heading = title ?: if (activeType == LockType.PIN) "Enter your PIN" else "Enter your password"
    val sub = subtitle ?: "The Day Between is locked"

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .padding(horizontal = 28.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
            ) {
                Icon(
                    imageVector = AppIcons.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = heading,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (isLockedOut) "Try again in ${formatDuration(remainingSec)}" else sub,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isLockedOut) MaterialTheme.colorScheme.error else extras.subtleText,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(24.dp))

            if (activeType == LockType.PASSWORD) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                ) {
                    OutlinedTextField(
                        value = secret,
                        onValueChange = {
                            secret = it
                            message = null
                        },
                        enabled = !busy && !isLockedOut,
                        singleLine = true,
                        label = { Text("Password") },
                        visualTransformation = if (showPassword) VisualTransformation.None
                        else PasswordVisualTransformation(),
                        trailingIcon = {
                            TextButton(onClick = { showPassword = !showPassword }) {
                                Text(if (showPassword) "Hide" else "Show", style = MaterialTheme.typography.labelMedium)
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(onDone = { submit(secret) }),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = extras.cardBorder,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = message ?: " ",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { submit(secret) },
                        enabled = secret.length >= 4 && !busy && !isLockedOut,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                    ) {
                        Text(if (verifyMode) "Unlock" else "Continue", style = MaterialTheme.typography.labelLarge)
                    }
                    if (showBiometric) {
                        Spacer(Modifier.height(12.dp))
                        TextButton(onClick = { triggerBiometric() }) {
                            Icon(AppIcons.Fingerprint, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Use fingerprint")
                        }
                    }
                }
            } else {
                // Variable-length PIN (4 to 12 digits)
                val displayDots = maxOf(4, secret.length)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                ) {
                    repeat(displayDots.coerceAtMost(12)) { index ->
                        val filled = index < secret.length
                        Box(
                            modifier = Modifier
                                .size(if (displayDots > 6) 11.dp else 14.dp)
                                .clip(CircleShape)
                                .background(
                                    if (filled) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.background,
                                )
                                .border(
                                    width = 2.dp,
                                    color = if (filled) MaterialTheme.colorScheme.primary else extras.cardBorder,
                                    shape = CircleShape,
                                ),
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    text = message ?: if (!verifyMode) "4 to 12 digits" else " ",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (message != null) MaterialTheme.colorScheme.error else extras.subtleText,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(16.dp))

                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf(if (showBiometric) "FP" else "", "0", "DEL"),
                )
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                            row.forEach { key ->
                                when (key) {
                                    "" -> Spacer(Modifier.size(68.dp))
                                    "FP" -> Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(68.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f))
                                            .clickable(enabled = !busy && !isLockedOut) { triggerBiometric() },
                                    ) {
                                        Icon(
                                            imageVector = AppIcons.Fingerprint,
                                            contentDescription = "Fingerprint unlock",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(28.dp),
                                        )
                                    }
                                    "DEL" -> Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(68.dp)
                                            .clip(CircleShape)
                                            .clickable(enabled = secret.isNotEmpty() && !busy) {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                secret = secret.dropLast(1)
                                            },
                                    ) {
                                        Icon(
                                            imageVector = AppIcons.ArrowBack,
                                            contentDescription = "Backspace",
                                            tint = extras.subtleText,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                    else -> Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(68.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                                            .border(1.dp, extras.cardBorder, CircleShape)
                                            .clickable(enabled = !busy && !isLockedOut && secret.length < 12) {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                secret += key
                                                message = null
                                            },
                                    ) {
                                        Text(
                                            text = key,
                                            fontSize = 23.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { submit(secret) },
                    enabled = secret.length >= 4 && !busy && !isLockedOut,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .width(200.dp)
                        .height(48.dp),
                ) {
                    Text(if (verifyMode) "Unlock" else "Continue", style = MaterialTheme.typography.labelLarge)
                }
            }

            if (allowCancel && onCancel != null) {
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onCancel) {
                    Text("Cancel", color = extras.subtleText)
                }
            }
        }
    }
}

private fun formatDuration(seconds: Long): String {
    val m = seconds / 60
    val s = seconds % 60
    return if (m > 0) "${m}m ${s}s" else "${s}s"
}
