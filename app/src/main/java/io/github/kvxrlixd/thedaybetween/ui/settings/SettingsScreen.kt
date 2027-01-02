package io.github.kvxrlixd.thedaybetween.ui.settings

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.kvxrlixd.thedaybetween.R
import io.github.kvxrlixd.thedaybetween.data.DayEntry
import io.github.kvxrlixd.thedaybetween.security.AppLockManager
import io.github.kvxrlixd.thedaybetween.security.BiometricHelper
import io.github.kvxrlixd.thedaybetween.security.LockType
import io.github.kvxrlixd.thedaybetween.ui.components.AddTaskReminderDialog
import io.github.kvxrlixd.thedaybetween.ui.components.AppIcons
import io.github.kvxrlixd.thedaybetween.util.TaskReminder
import io.github.kvxrlixd.thedaybetween.ui.lock.LockScreen
import io.github.kvxrlixd.thedaybetween.ui.theme.DayBetweenTheme
import io.github.kvxrlixd.thedaybetween.util.AppSettings
import io.github.kvxrlixd.thedaybetween.util.AutoBackupHelper
import io.github.kvxrlixd.thedaybetween.util.DayClock
import io.github.kvxrlixd.thedaybetween.util.FontScale
import io.github.kvxrlixd.thedaybetween.util.JournalExporter
import io.github.kvxrlixd.thedaybetween.util.ReminderReceiver
import io.github.kvxrlixd.thedaybetween.util.ReminderScheduler
import io.github.kvxrlixd.thedaybetween.util.ThemeMode
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class LockFlow {
    NONE,
    CHOOSE_TYPE,
    SET_FIRST,
    SET_CONFIRM,
    VERIFY_TO_CHANGE,
    VERIFY_TO_REMOVE,
}

private val TimeoutOptions = listOf(
    0 to "Immediate",
    30 to "30 seconds",
    60 to "1 minute",
    300 to "5 minutes",
)

private val CutoffOptions = listOf(0, 2, 3, 4, 5)

@Composable
fun SettingsScreen(
    settings: AppSettings,
    entries: List<DayEntry>,
    taskReminders: List<TaskReminder>,
    lockManager: AppLockManager,
    onSaveTaskReminder: (TaskReminder) -> Unit,
    onToggleTaskReminder: (String, Boolean) -> Unit,
    onDeleteTaskReminder: (String) -> Unit,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onImportEntries: suspend (List<DayEntry>) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val extras = DayBetweenTheme.extras
    val lockEnabled by lockManager.isLockEnabled.collectAsState()
    val currentLockType by lockManager.lockType.collectAsState()
    val biometricEnabled by lockManager.biometricEnabled.collectAsState()
    val hasBiometric = remember(context) { BiometricHelper.canAuthenticate(context) }

    var lockFlow by remember { mutableStateOf(LockFlow.NONE) }
    var chosenType by remember { mutableStateOf(LockType.PIN) }
    var pendingSecret by remember { mutableStateOf("") }

    var showTimeoutDialog by remember { mutableStateOf(false) }
    var showFontDialog by remember { mutableStateOf(false) }
    var showCutoffDialog by remember { mutableStateOf(false) }
    var showTaskDialog by remember { mutableStateOf(false) }

    // Modal Lock flows
    when (lockFlow) {
        LockFlow.CHOOSE_TYPE -> {
            AlertDialog(
                onDismissRequest = { lockFlow = LockFlow.NONE },
                title = { Text("Choose lock type") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Pick a custom PIN (4 to 12 digits) or a password.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = extras.subtleText,
                        )
                        Spacer(Modifier.height(4.dp))
                        DialogOptionRow(
                            label = "PIN (4 to 12 digits)",
                            selected = chosenType == LockType.PIN,
                            onClick = {
                                chosenType = LockType.PIN
                                lockFlow = LockFlow.SET_FIRST
                            },
                        )
                        DialogOptionRow(
                            label = "Password",
                            selected = chosenType == LockType.PASSWORD,
                            onClick = {
                                chosenType = LockType.PASSWORD
                                lockFlow = LockFlow.SET_FIRST
                            },
                        )
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { lockFlow = LockFlow.NONE }) { Text("Cancel") }
                },
            )
        }

        LockFlow.SET_FIRST -> {
            LockScreen(
                lockManager = lockManager,
                overrideLockType = chosenType,
                title = if (chosenType == LockType.PIN) "Choose a PIN" else "Choose a password",
                subtitle = "Used to unlock your journal",
                allowCancel = true,
                verifyMode = false,
                allowBiometric = false,
                onCancel = { lockFlow = LockFlow.NONE },
                onSecretConfirmed = { first ->
                    pendingSecret = first
                    lockFlow = LockFlow.SET_CONFIRM
                },
            )
            return
        }

        LockFlow.SET_CONFIRM -> {
            LockScreen(
                lockManager = lockManager,
                overrideLockType = chosenType,
                title = if (chosenType == LockType.PIN) "Confirm your PIN" else "Confirm your password",
                subtitle = "Enter it again to finish",
                allowCancel = true,
                verifyMode = false,
                allowBiometric = false,
                onCancel = {
                    pendingSecret = ""
                    lockFlow = LockFlow.NONE
                },
                onSecretConfirmed = { second ->
                    if (second == pendingSecret) {
                        lockManager.setSecret(second, chosenType)
                        Toast.makeText(
                            context,
                            if (chosenType == LockType.PIN) "PIN lock enabled" else "Password lock enabled",
                            Toast.LENGTH_SHORT,
                        ).show()
                        pendingSecret = ""
                        lockFlow = LockFlow.NONE
                    } else {
                        Toast.makeText(context, "Did not match. Try again.", Toast.LENGTH_SHORT).show()
                        pendingSecret = ""
                        lockFlow = LockFlow.SET_FIRST
                    }
                },
            )
            return
        }

        LockFlow.VERIFY_TO_CHANGE -> {
            LockScreen(
                lockManager = lockManager,
                title = if (currentLockType == LockType.PIN) "Current PIN" else "Current password",
                subtitle = "Verify before changing lock",
                allowCancel = true,
                verifyMode = true,
                allowBiometric = false,
                onCancel = { lockFlow = LockFlow.NONE },
                onSecretConfirmed = { lockFlow = LockFlow.CHOOSE_TYPE },
            )
            return
        }

        LockFlow.VERIFY_TO_REMOVE -> {
            LockScreen(
                lockManager = lockManager,
                title = if (currentLockType == LockType.PIN) "Current PIN" else "Current password",
                subtitle = "Verify to turn off app lock",
                allowCancel = true,
                verifyMode = true,
                allowBiometric = false,
                onCancel = { lockFlow = LockFlow.NONE },
                onSecretConfirmed = {
                    lockManager.removeLock()
                    Toast.makeText(context, "App lock removed", Toast.LENGTH_SHORT).show()
                    lockFlow = LockFlow.NONE
                },
            )
            return
        }

        LockFlow.NONE -> Unit
    }

    if (showTimeoutDialog) {
        OptionPickerDialog(
            title = "Auto-lock after leaving",
            options = TimeoutOptions.map { it.second },
            selectedIndex = TimeoutOptions.indexOfFirst { it.first == settings.autoLockTimeoutSec }.coerceAtLeast(0),
            onSelect = { idx ->
                val sec = TimeoutOptions[idx].first
                onUpdateSettings { it.copy(autoLockTimeoutSec = sec) }
                showTimeoutDialog = false
            },
            onDismiss = { showTimeoutDialog = false },
        )
    }

    if (showFontDialog) {
        val entriesList = FontScale.entries
        OptionPickerDialog(
            title = "Text size",
            options = entriesList.map { it.label },
            selectedIndex = entriesList.indexOf(settings.fontScale).coerceAtLeast(1),
            onSelect = { idx ->
                onUpdateSettings { it.copy(fontScale = entriesList[idx]) }
                showFontDialog = false
            },
            onDismiss = { showFontDialog = false },
        )
    }

    if (showTaskDialog) {
        AddTaskReminderDialog(
            use24HourTime = settings.use24HourTime,
            onSave = { r ->
                onSaveTaskReminder(r)
                showTaskDialog = false
            },
            onDismiss = { showTaskDialog = false },
        )
    }

    if (showCutoffDialog) {
        OptionPickerDialog(
            title = "New day starts at",
            options = CutoffOptions.map { DayClock.formatCutoffLabel(it) },
            selectedIndex = CutoffOptions.indexOf(settings.dayCutoffHour).coerceAtLeast(3),
            onSelect = { idx ->
                onUpdateSettings { it.copy(dayCutoffHour = CutoffOptions[idx]) }
                showCutoffDialog = false
            },
            onDismiss = { showCutoffDialog = false },
        )
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            ReminderScheduler.syncWithSettings(context, settings.copy(reminderEnabled = true))
        } else {
            Toast.makeText(context, "Notification permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    val backupFolderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(uri, flags)
        }
        val uriStr = uri.toString()
        onUpdateSettings { it.copy(autoBackupTreeUri = uriStr) }
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                AutoBackupHelper.writeBackup(context, uriStr, entries)
            }
            Toast.makeText(
                context,
                if (ok) "Auto-backup folder set" else "Could not write to folder",
                Toast.LENGTH_SHORT,
            ).show()
        }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val json = JournalExporter.toJson(entries)
                    context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                }.isSuccess
            }
            Toast.makeText(
                context,
                if (ok) "Backup saved (${entries.size} days)" else "Could not export backup",
                Toast.LENGTH_SHORT,
            ).show()
        }
    }

    val exportTxtLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val txt = JournalExporter.toPlainText(entries)
                    context.contentResolver.openOutputStream(uri)?.use { it.write(txt.toByteArray()) }
                }.isSuccess
            }
            Toast.makeText(
                context,
                if (ok) "Text export saved" else "Could not export text",
                Toast.LENGTH_SHORT,
            ).show()
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val count = withContext(Dispatchers.IO) {
                runCatching {
                    val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: return@runCatching -1
                    val imported = JournalExporter.fromJson(raw)
                    onImportEntries(imported)
                    imported.size
                }.getOrDefault(-1)
            }
            Toast.makeText(
                context,
                if (count >= 0) "Imported $count days" else "Invalid backup file",
                Toast.LENGTH_SHORT,
            ).show()
        }
    }

    val formattedTime = remember(settings.reminderHour, settings.reminderMinute, settings.use24HourTime) {
        val t = LocalTime.of(settings.reminderHour.coerceIn(0, 23), settings.reminderMinute.coerceIn(0, 59))
        val pattern = if (settings.use24HourTime) "HH:mm" else "h:mm a"
        t.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
    }
    val timeoutLabel = TimeoutOptions.firstOrNull { it.first == settings.autoLockTimeoutSec }?.second ?: "Immediate"

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Text(
            text = stringResource(R.string.settings),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )

        // Security & lock
        SectionCard(title = "Security & lock") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = AppIcons.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("App lock", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = if (lockEnabled) {
                            "${if (currentLockType == LockType.PIN) "PIN" else "Password"} lock active"
                        } else {
                            "PIN (4-12 digits) or password"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = extras.subtleText,
                    )
                }
                Switch(
                    checked = lockEnabled,
                    onCheckedChange = { wantEnable ->
                        lockFlow = if (wantEnable) LockFlow.CHOOSE_TYPE else LockFlow.VERIFY_TO_REMOVE
                    },
                )
            }

            if (lockEnabled) {
                if (hasBiometric) {
                    HorizontalDivider(color = extras.cardBorder, modifier = Modifier.padding(vertical = 10.dp))
                    ToggleRow(
                        title = "Fingerprint / face unlock",
                        subtitle = "Quick unlock alongside your ${if (currentLockType == LockType.PIN) "PIN" else "password"}",
                        checked = biometricEnabled,
                        onCheckedChange = { enabled -> lockManager.setBiometricEnabled(enabled) },
                    )
                }

                HorizontalDivider(color = extras.cardBorder, modifier = Modifier.padding(vertical = 10.dp))
                PickerRow(
                    label = "Auto-lock after leaving",
                    value = timeoutLabel,
                    onClick = { showTimeoutDialog = true },
                )

                HorizontalDivider(color = extras.cardBorder, modifier = Modifier.padding(vertical = 10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedButton(
                        onClick = { lockFlow = LockFlow.VERIFY_TO_CHANGE },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Change lock")
                    }
                    OutlinedButton(
                        onClick = { lockManager.lockNow() },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Lock now")
                    }
                }
            }

            HorizontalDivider(color = extras.cardBorder, modifier = Modifier.padding(vertical = 10.dp))
            ToggleRow(
                title = "Block screenshots & previews",
                subtitle = "Hides content in recent apps switcher",
                checked = settings.blockScreenshots,
                onCheckedChange = { checked -> onUpdateSettings { it.copy(blockScreenshots = checked) } },
            )
        }

        // Daily reminder
        SectionCard(title = "Daily reminder") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = AppIcons.Bell,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Evening check-in", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Uses your phone's current time zone",
                        style = MaterialTheme.typography.labelMedium,
                        color = extras.subtleText,
                    )
                }
                Switch(
                    checked = settings.reminderEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(reminderEnabled = enabled) }
                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                        ) {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            ReminderScheduler.syncWithSettings(context, settings.copy(reminderEnabled = enabled))
                        }
                    },
                )
            }

            if (settings.reminderEnabled) {
                HorizontalDivider(color = extras.cardBorder, modifier = Modifier.padding(vertical = 10.dp))
                PickerRow(
                    label = "Reminder time",
                    value = formattedTime,
                    onClick = {
                        TimePickerDialog(
                            context,
                            { _, hour, minute ->
                                val updated = settings.copy(reminderHour = hour, reminderMinute = minute)
                                onUpdateSettings { updated }
                                ReminderScheduler.syncWithSettings(context, updated)
                            },
                            settings.reminderHour,
                            settings.reminderMinute,
                            settings.use24HourTime,
                        ).show()
                    },
                )

                HorizontalDivider(color = extras.cardBorder, modifier = Modifier.padding(vertical = 10.dp))
                ToggleRow(
                    title = "Skip if already logged today",
                    subtitle = "Stay quiet when you already saved something",
                    checked = settings.skipIfLogged,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(skipIfLogged = checked) } },
                )

                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                        ) {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            ReminderReceiver.showNotification(context)
                            Toast.makeText(context, "Test notification sent", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Send test notification")
                }
            }
        }

        // Task reminders
        SectionCard(title = "Task reminders") {
            if (taskReminders.isEmpty()) {
                Text(
                    text = "Add reminders for specific tasks like reading, walks, or medicine.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extras.subtleText,
                )
            } else {
                taskReminders.forEachIndexed { idx, r ->
                    if (idx > 0) {
                        HorizontalDivider(color = extras.cardBorder, modifier = Modifier.padding(vertical = 8.dp))
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(r.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                            Text(
                                text = "${r.formattedTime(settings.use24HourTime)}  ${r.repeat.label}" +
                                    if (r.note.isNotBlank()) "  ${r.note}" else "",
                                style = MaterialTheme.typography.labelMedium,
                                color = extras.subtleText,
                            )
                        }
                        Switch(
                            checked = r.enabled,
                            onCheckedChange = { enabled -> onToggleTaskReminder(r.id, enabled) },
                        )
                        Spacer(Modifier.width(4.dp))
                        TextButton(onClick = { onDeleteTaskReminder(r.id) }) {
                            Icon(
                                AppIcons.Trash,
                                contentDescription = "Delete reminder",
                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = { showTaskDialog = true },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Add task reminder")
            }
        }

        // Appearance & writing (clean rows, no horizontal scrolling!)
        SectionCard(title = "Appearance & writing") {
            ThemeSegmentedControl(
                selected = settings.themeMode,
                onSelect = { mode -> onUpdateSettings { it.copy(themeMode = mode) } },
            )
            HorizontalDivider(color = extras.cardBorder, modifier = Modifier.padding(vertical = 10.dp))
            PickerRow(
                label = "Text size",
                value = settings.fontScale.label,
                onClick = { showFontDialog = true },
            )
            HorizontalDivider(color = extras.cardBorder, modifier = Modifier.padding(vertical = 10.dp))
            PickerRow(
                label = "New day starts at",
                value = DayClock.formatCutoffLabel(settings.dayCutoffHour),
                onClick = { showCutoffDialog = true },
            )
            HorizontalDivider(color = extras.cardBorder, modifier = Modifier.padding(vertical = 10.dp))
            ToggleRow(
                title = "Show 7-day strip on Today",
                subtitle = "Quick dots for the past week",
                checked = settings.showWeekStrip,
                onCheckedChange = { checked -> onUpdateSettings { it.copy(showWeekStrip = checked) } },
            )
            HorizontalDivider(color = extras.cardBorder, modifier = Modifier.padding(vertical = 10.dp))
            ToggleRow(
                title = "Show daily prompt",
                subtitle = "A question to help you get started",
                checked = settings.showDailyPrompt,
                onCheckedChange = { checked -> onUpdateSettings { it.copy(showDailyPrompt = checked) } },
            )
            HorizontalDivider(color = extras.cardBorder, modifier = Modifier.padding(vertical = 10.dp))
            ToggleRow(
                title = "24-hour time",
                subtitle = "Display reminder time as 20:00",
                checked = settings.use24HourTime,
                onCheckedChange = { checked -> onUpdateSettings { it.copy(use24HourTime = checked) } },
            )
        }

        // Data & backup
        SectionCard(title = "Data & backup") {
            Text(
                text = if (settings.autoBackupTreeUri != null) {
                    "Auto-backup is active. Your notes are updated in the selected folder when you write."
                } else {
                    "Export a copy of your journal, or pick a folder for automatic backups."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = extras.subtleText,
            )
            Spacer(Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedButton(
                    onClick = { backupFolderLauncher.launch(null) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(if (settings.autoBackupTreeUri != null) "Change folder" else "Auto-backup folder")
                }
                if (settings.autoBackupTreeUri != null) {
                    OutlinedButton(
                        onClick = { onUpdateSettings { it.copy(autoBackupTreeUri = null) } },
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text("Turn off")
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedButton(
                    onClick = { exportJsonLauncher.launch("the-day-between-backup.json") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(AppIcons.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Backup")
                }
                OutlinedButton(
                    onClick = { importJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(AppIcons.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Restore")
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { exportTxtLauncher.launch("the-day-between.txt") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Export readable text (.txt)")
            }
        }

        // About
        SectionCard(title = "About") {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("The Day Between", style = MaterialTheme.typography.bodyLarge)
                Text("v0.5", style = MaterialTheme.typography.labelMedium, color = extras.subtleText)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "New days currently begin at ${DayClock.formatCutoffLabel(settings.dayCutoffHour)}.",
                style = MaterialTheme.typography.bodyMedium,
                color = extras.subtleText,
            )
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ThemeSegmentedControl(
    selected: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
) {
    val extras = DayBetweenTheme.extras
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(4.dp),
    ) {
        ThemeMode.entries.forEach { mode ->
            val isSelected = selected == mode
            val bg by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.surfaceContainerLowest else Color.Transparent,
                animationSpec = tween(220),
                label = "segBg_${mode.name}",
            )
            val fg by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else extras.subtleText,
                animationSpec = tween(220),
                label = "segFg_${mode.name}",
            )
            val label = when (mode) {
                ThemeMode.SYSTEM -> "System"
                ThemeMode.LIGHT -> "Light"
                ThemeMode.DARK -> "Dark"
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg)
                    .clickable { onSelect(mode) }
                    .padding(vertical = 10.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    color = fg,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun PickerRow(
    label: String,
    value: String,
    onClick: () -> Unit,
) {
    val extras = DayBetweenTheme.extras
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = AppIcons.ChevronRight,
                contentDescription = null,
                tint = extras.subtleText,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun OptionPickerDialog(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                options.forEachIndexed { index, label ->
                    DialogOptionRow(
                        label = label,
                        selected = index == selectedIndex,
                        onClick = { onSelect(index) },
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
    )
}

@Composable
private fun DialogOptionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 6.dp),
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    val extras = DayBetweenTheme.extras
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, extras.cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val extras = DayBetweenTheme.extras
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.labelMedium, color = extras.subtleText)
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
