package ai.antigem.ui.settings

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Lan
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import ai.antigem.data.platform.OriginDeviceProfile
import ai.antigem.data.platform.RunProtection
import ai.antigem.i18n.L
import ai.antigem.theme.AppColors
import ai.antigem.theme.ClaudeTerracotta
import ai.antigem.theme.GeminiBlue
import ai.antigem.theme.GeminiPurple
import ai.antigem.ui.components.LocalTalkBackOn
import ai.antigem.ui.components.a11yMinTouchTarget
import ai.antigem.ui.components.bouncyVerticalScroll
import ai.antigem.ui.settings.search.SearchableSetting

/** Settings → Run protection: checked status and public settings actions for OriginOS/Android 17. */
@Composable
internal fun RunProtectionScreen(cardBg: Color, cardBorder: BorderStroke) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val profile = remember { OriginDeviceProfile.detect() }
    var refresh by remember { mutableIntStateOf(0) }
    val status = remember(refresh) { RunProtection.status(context) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refresh++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { refresh++ }
    val localNetworkLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { refresh++ }

    fun launchOrWarn(action: () -> Boolean) {
        if (!action()) Toast.makeText(context, L.settings.runProtection.openFailed, Toast.LENGTH_SHORT).show()
        refresh++
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .bouncyVerticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = AppColors.success.copy(alpha = 0.1f),
            border = BorderStroke(1.dp, AppColors.success.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Security,
                    contentDescription = null,
                    tint = AppColors.success,
                    modifier = Modifier.size(26.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = L.settings.runProtection.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = L.settings.runProtection.summary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    Text(
                        text = L.settings.runProtection.readyCount(status.readyCount, status.totalCount),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AppColors.success
                    )
                    if (!profile.isOriginTarget) {
                        Text(
                            text = L.settings.runProtection.targetNotice,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = ClaudeTerracotta
                        )
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            border = cardBorder
        ) {
            Column {
                SearchableSetting(
                    SettingsSection.RUN_PROTECTION,
                    L.settings.runProtection.notifications,
                    hint = L.settings.runProtection.notificationsHint,
                    keywords = "notification foreground service background"
                ) {
                    ProtectionRow(
                        icon = Icons.Outlined.NotificationsActive,
                        tint = ClaudeTerracotta,
                        title = L.settings.runProtection.notifications,
                        subtitle = L.settings.runProtection.notificationsHint,
                        status = if (status.notificationsGranted) L.common.allowed else L.settings.runProtection.notificationNotAllowed,
                        statusColor = if (status.notificationsGranted) AppColors.success else ClaudeTerracotta,
                        actionLabel = if (status.notificationsGranted) null else L.common.allow,
                        onAction = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                launchOrWarn { RunProtection.openNotificationSettings(context) }
                            }
                        }
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                SearchableSetting(
                    SettingsSection.RUN_PROTECTION,
                    L.settings.runProtection.battery,
                    hint = L.settings.runProtection.batteryHint,
                    keywords = "battery optimization doze background unrestricted"
                ) {
                    ProtectionRow(
                        icon = Icons.Outlined.Bolt,
                        tint = GeminiBlue,
                        title = L.settings.runProtection.battery,
                        subtitle = L.settings.runProtection.batteryHint,
                        status = if (status.batteryUnrestricted) L.settings.runProtection.batteryUnrestricted else L.settings.runProtection.batteryOptimized,
                        statusColor = if (status.batteryUnrestricted) AppColors.success else GeminiBlue,
                        actionLabel = if (status.batteryUnrestricted) null else L.common.allow,
                        onAction = { launchOrWarn { RunProtection.openBatteryOptimization(context) } }
                    )
                }
                if (status.localNetworkApplicable) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    SearchableSetting(
                        SettingsSection.RUN_PROTECTION,
                        L.settings.runProtection.localNetwork,
                        hint = L.settings.runProtection.localNetworkHint,
                        keywords = "local network wifi nearby devices android 17 pc discovery"
                    ) {
                        ProtectionRow(
                            icon = Icons.Outlined.Lan,
                            tint = GeminiBlue,
                            title = L.settings.runProtection.localNetwork,
                            subtitle = L.settings.runProtection.localNetworkHint,
                            status = if (status.localNetworkGranted) L.common.allowed else L.settings.runProtection.localNetworkNotAllowed,
                            statusColor = if (status.localNetworkGranted) AppColors.success else GeminiBlue,
                            actionLabel = if (status.localNetworkGranted) null else L.common.allow,
                            onAction = { localNetworkLauncher.launch(Manifest.permission.ACCESS_LOCAL_NETWORK) }
                        )
                    }
                }
                if (profile.isOriginTarget) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    SearchableSetting(
                        SettingsSection.RUN_PROTECTION,
                        L.settings.runProtection.highPower,
                        hint = L.settings.runProtection.highPowerHint,
                        keywords = "originos vivo iqoo background power high power saving"
                    ) {
                        ProtectionRow(
                            icon = Icons.Outlined.PowerSettingsNew,
                            tint = ClaudeTerracotta,
                            title = L.settings.runProtection.highPower,
                            subtitle = L.settings.runProtection.highPowerHint,
                            status = L.settings.runProtection.originOsSetting,
                            statusColor = AppColors.textSecondary,
                            actionLabel = L.common.open,
                            onAction = { launchOrWarn { RunProtection.openHighBackgroundPower(context) } }
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    SearchableSetting(
                        SettingsSection.RUN_PROTECTION,
                        L.settings.runProtection.autostart,
                        hint = L.settings.runProtection.autostartHint,
                        keywords = "autostart startup boot background launch originos vivo iqoo"
                    ) {
                        ProtectionRow(
                            icon = Icons.Outlined.Autorenew,
                            tint = GeminiPurple,
                            title = L.settings.runProtection.autostart,
                            subtitle = L.settings.runProtection.autostartHint,
                            status = L.settings.runProtection.originOsSetting,
                            statusColor = AppColors.textSecondary,
                            actionLabel = L.common.open,
                            onAction = { launchOrWarn { RunProtection.openAutostart(context) } }
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    SearchableSetting(
                        SettingsSection.RUN_PROTECTION,
                        L.settings.runProtection.lockRecents,
                        hint = L.settings.runProtection.lockRecentsHint,
                        keywords = "lock recents recent tasks whitelist originos vivo iqoo"
                    ) {
                        ProtectionRow(
                            icon = Icons.Outlined.Lock,
                            tint = GeminiBlue,
                            title = L.settings.runProtection.lockRecents,
                            subtitle = L.settings.runProtection.lockRecentsHint,
                            status = L.settings.runProtection.originOsSetting,
                            statusColor = AppColors.textSecondary,
                            actionLabel = null,
                            onAction = null
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                SearchableSetting(
                    SettingsSection.RUN_PROTECTION,
                    L.settings.runProtection.appInfo,
                    hint = L.settings.runProtection.appInfoHint,
                    keywords = "app details permissions autostart notification settings"
                ) {
                    ProtectionRow(
                        icon = Icons.Outlined.PowerSettingsNew,
                        tint = AppColors.success,
                        title = L.settings.runProtection.appInfo,
                        subtitle = L.settings.runProtection.appInfoHint,
                        status = L.common.open,
                        statusColor = AppColors.textSecondary,
                        actionLabel = L.common.open,
                        onAction = { launchOrWarn { RunProtection.openAppDetails(context) } }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProtectionRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    status: String,
    statusColor: Color,
    actionLabel: String?,
    onAction: (() -> Unit)?,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = AppColors.onBackground
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.5.sp,
                lineHeight = 17.sp,
                color = AppColors.textSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = status,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = statusColor
            )
        }
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.width(10.dp))
            FilledTonalButton(
                onClick = onAction,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = tint.copy(alpha = 0.14f),
                    contentColor = tint
                ),
                contentPadding = PaddingValues(horizontal = 14.dp),
                modifier = Modifier
                    .a11yMinTouchTarget(LocalTalkBackOn.current)
                    .height(34.dp)
            ) {
                Text(text = actionLabel, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
