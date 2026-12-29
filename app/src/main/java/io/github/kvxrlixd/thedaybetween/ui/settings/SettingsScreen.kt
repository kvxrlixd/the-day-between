package io.github.kvxrlixd.thedaybetween.ui.settings

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.kvxrlixd.thedaybetween.R
import io.github.kvxrlixd.thedaybetween.data.DayEntry
import io.github.kvxrlixd.thedaybetween.security.AppLockManager
import io.github.kvxrlixd.thedaybetween.ui.components.AppIcons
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

private enum class PinFlow { NONE, SET_FIRST, SET_CONFIRM, VERIFY_TO_CHANGE, VERIFY_TO_REMOVE }

@Composable
fun SettingsScreen(
    settings: AppSettings,
    entries: List<DayEntry>,
    lockManager: AppLockManager,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onImportEntries: suspend (List<DayEntry>) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val extras = DayBetweenTheme.extras
    val lockEnabled by lockManager.isLockEnabled.collectAsState()

    var pinFlow by remember { mutableStateOf(PinFlow.NONE) }
    var pendingPin by remember { mutableStateOf("") }

    if (pinFlow != PinFlow.NONE) {
        when (pinFlow) {
            PinFlow.SET_FIRST -> LockScreen(
                lockManager = lockManager,
                title = "Choose a 4-digit PIN",
                subtitle = "Used to unlock your journal",
                allowCancel = true,
                verifyMode = false,
                onCancel = { pinFlow = PinFlow.NONE },
                onPinConfirmed = { first ->
                    pendingPin = first
                    pinFlow = PinFlow.SET_CONFIRM
                },
            )
            PinFlow.SET_CONFIRM -> LockScreen(
                lockManager = lockManager,
                title = "Confirm your PIN",
                subtitle = "Enter the same 4 digits again",
                allowCancel = true,
                verifyMode = false,
                onCancel = {
                    pendingPin = ""
                    pinFlow = PinFlow.NONE
                },
                onPinConfirmed = { second ->
                    if (second == pendingPin) {
                        lockManager.setPin(second)
                        Toast.makeText(context, "PIN lock enabled", Toast.LENGTH_SHORT).show()
                        pendingPin = ""
                        pinFlow = PinFlow.NONE
                    } else {
                        Toast.makeText(context, "PINs did not match", Toast.LENGTH_SHORT).show()
                        pendingPin = ""
                        pinFlow = PinFlow.SET_FIRST
                    }
                },
            )
            PinFlow.VERIFY_TO_CHANGE -> LockScreen(
                lockManager = lockManager,
                title = "Current PIN",
                subtitle = "Verify before changing your PIN",
                allowCancel = true,
                verifyMode = true,
                onCancel = { pinFlow = PinFlow.NONE },
                onPinConfirmed = { pinFlow = PinFlow.SET_FIRST },
            )
            PinFlow.VERIFY_TO_REMOVE -> LockScreen(
                lockManager = lockManager,
                title = "Current PIN",
                subtitle = "Verify to turn off PIN lock",
                allowCancel = true,
                verifyMode = true,
                onCancel = { pinFlow = PinFlow.NONE },
                onPinConfirmed = {
                    lockManager.removePin()
                    Toast.makeText(context, "PIN lock removed", Toast.LENGTH_SHORT).show()
                    pinFlow = PinFlow.NONE
                },
            )
            PinFlow.NONE -> Unit
        }
        return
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

    val formattedTime = run {
        val t = LocalTime.of(settings.reminderHour.coerceIn(0, 23), settings.reminderMinute.coerceIn(0, 59))
        val pattern = if (settings.use24HourTime) "HH:mm" else "h:mm a"
        t.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
    }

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

        // Security & Lock card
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
                    Text("PIN lock", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = if (lockEnabled) "4-digit PIN with lockout protection" else "Protect your journal with a PIN",
                        style = MaterialTheme.typography.labelMedium,
                        color = extras.subtleText,
                    )
                }
                Switch(
                    checked = lockEnabled,
                    onCheckedChange = { wantEnable ->
                        pinFlow = if (wantEnable) PinFlow.SET_FIRST else PinFlow.VERIFY_TO_REMOVE
                    },
                )
            }

            if (lockEnabled) {
                HorizontalDivider(color = extras.cardBorder, modifier = Modifier.padding(vertical = 10.dp))
                Text("Auto-lock after leaving app", style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    listOf(0 to "Immediate", 30 to "30s", 60 to "1 min", 300 to "5 min").forEach { (sec, label) ->
                        FilterChip(
                            selected = settings.autoLockTimeoutSec == sec,
                            onClick = { onUpdateSettings { it.copy(autoLockTimeoutSec = sec) } },
                            label = { Text(label) },
                            shape = RoundedCornerShape(50),
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedButton(
                        onClick = { pinFlow = PinFlow.VERIFY_TO_CHANGE },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Change PIN")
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

        // Daily reminder card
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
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
                        }
                        .padding(vertical = 6.dp),
                ) {
                    Text("Reminder time", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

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

        // Appearance & layout
        SectionCard(title = "Appearance & writing") {
            Text("Theme", style = MaterialTheme.typography.labelMedium, color = extras.subtleText)
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { mode ->
                    val label = when (mode) {
                        ThemeMode.SYSTEM -> "System"
                        ThemeMode.LIGHT -> "Light"
                        ThemeMode.DARK -> "Dark"
                    }
                    FilterChip(
                        selected = settings.themeMode == mode,
                        onClick = { onUpdateSettings { it.copy(themeMode = mode) } },
                        label = { Text(label) },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Text("Text size", style = MaterialTheme.typography.labelMedium, color = extras.subtleText)
            Spacer(Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                FontScale.entries.forEach { scale ->
                    FilterChip(
                        selected = settings.fontScale == scale,
                        onClick = { onUpdateSettings { it.copy(fontScale = scale) } },
                        label = { Text(scale.label) },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Text("New day starts at", style = MaterialTheme.typography.labelMedium, color = extras.subtleText)
            Spacer(Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                listOf(0, 2, 3, 4, 5).forEach { hour ->
                    FilterChip(
                        selected = settings.dayCutoffHour == hour,
                        onClick = { onUpdateSettings { it.copy(dayCutoffHour = hour) } },
                        label = { Text(DayClock.formatCutoffLabel(hour)) },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    )
                }
            }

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
                Text("v0.3", style = MaterialTheme.typography.labelMedium, color = extras.subtleText)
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
