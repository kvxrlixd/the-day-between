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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.kvxrlixd.thedaybetween.security.AppLockManager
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
    title: String = "Enter your PIN",
    subtitle: String = "The Day Between is locked",
    allowCancel: Boolean = false,
    onCancel: (() -> Unit)? = null,
    verifyMode: Boolean = true,
    onPinConfirmed: ((String) -> Unit)? = null,
) {
    val extras = DayBetweenTheme.extras
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var pin by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var remainingSec by remember { mutableLongStateOf(lockManager.remainingLockoutSeconds()) }
    val shakeOffset = remember { Animatable(0f) }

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
        if (busy || remainingSec > 0L) return
        if (!verifyMode) {
            onPinConfirmed?.invoke(value)
            pin = ""
            return
        }
        busy = true
        scope.launch {
            val result = withContext(Dispatchers.Default) { lockManager.verifyAndUnlock(value) }
            busy = false
            when (result) {
                PinCheckResult.UNLOCKED -> {
                    message = null
                    pin = ""
                    onPinConfirmed?.invoke(value)
                }
                PinCheckResult.WRONG_PIN -> {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    message = "Wrong PIN. Try again."
                    pin = ""
                    triggerShake()
                }
                PinCheckResult.LOCKED_OUT -> {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    remainingSec = lockManager.remainingLockoutSeconds()
                    message = "Too many attempts."
                    pin = ""
                    triggerShake()
                }
            }
        }
    }

    val isLockedOut = verifyMode && remainingSec > 0L
    val dotCount = 4

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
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
            Spacer(Modifier.height(18.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (isLockedOut) "Try again in ${formatDuration(remainingSec)}" else subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isLockedOut) MaterialTheme.colorScheme.error else extras.subtleText,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(28.dp))

            // PIN dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
            ) {
                repeat(dotCount.coerceAtMost(6)) { index ->
                    val filled = index < pin.length
                    Box(
                        modifier = Modifier
                            .size(16.dp)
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

            Spacer(Modifier.height(16.dp))
            Text(
                text = message ?: " ",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(18.dp))

            // Keypad
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf(if (pin.isNotEmpty() || !allowCancel) "" else "CANCEL", "0", "DEL"),
            )
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                        row.forEach { key ->
                            when (key) {
                                "" -> Spacer(Modifier.size(72.dp))
                                "CANCEL" -> Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .clickable { onCancel?.invoke() },
                                ) {
                                    Text(
                                        text = "Cancel",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = extras.subtleText,
                                    )
                                }
                                "DEL" -> Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .clickable(enabled = pin.isNotEmpty() && !busy) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            pin = pin.dropLast(1)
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
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                                        .border(1.dp, extras.cardBorder, CircleShape)
                                        .clickable(enabled = !busy && !isLockedOut && pin.length < 4) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            val next = pin + key
                                            pin = next
                                            message = null
                                            if (next.length == 4) { submit(next) }
                                        },
                                ) {
                                    Text(
                                        text = key,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (pin.length in 4..6 && !busy && !isLockedOut && !verifyMode) {
                Spacer(Modifier.height(18.dp))
                TextButton(onClick = { submit(pin) }) {
                    Text("Continue", style = MaterialTheme.typography.labelLarge)
                }
            }
            if (allowCancel && onCancel != null) {
                Spacer(Modifier.height(6.dp))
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
