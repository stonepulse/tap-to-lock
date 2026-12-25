package com.pavel.taptolock.ui

import android.appwidget.AppWidgetManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pavel.taptolock.AppPrefs
import com.pavel.taptolock.HapticPreset
import com.pavel.taptolock.HapticsHelper
import com.pavel.taptolock.JitLockController
import com.pavel.taptolock.LockAttemptResult
import com.pavel.taptolock.R
import com.pavel.taptolock.TapToLockWidgetProvider
import com.pavel.taptolock.ui.theme.LocalM3EEmphasizedTypography
import com.pavel.taptolock.ui.theme.M3ETokens

@Composable
fun TapToLockScreen(resumeTick: Int) {
    val context = LocalContext.current
    val emphasized = LocalM3EEmphasizedTypography.current
    val adbCommand = remember(context.packageName) {
        "adb shell pm grant ${context.packageName} android.permission.WRITE_SECURE_SETTINGS"
    }

    var permissionGranted by remember { mutableStateOf(JitLockController.hasWriteSecureSettings(context)) }
    var serviceListed by remember { mutableStateOf(JitLockController.isSelfListedInEnabledServices(context)) }
    var lastError by remember { mutableStateOf(AppPrefs.getLastError(context)) }

    var doubleTapEnabled by remember { mutableStateOf(AppPrefs.isDoubleTapEnabled(context)) }
    var hapticEnabled by remember { mutableStateOf(AppPrefs.isHapticEnabled(context)) }
    var hapticPreset by remember { mutableStateOf(AppPrefs.getHapticPreset(context)) }
    var outlineVisible by remember { mutableStateOf(AppPrefs.isOutlineVisible(context)) }

    fun refreshSystemStatus() {
        permissionGranted = JitLockController.hasWriteSecureSettings(context)
        serviceListed = JitLockController.isSelfListedInEnabledServices(context)
        lastError = AppPrefs.getLastError(context)
    }

    LaunchedEffect(resumeTick) {
        refreshSystemStatus()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Column(
                modifier = Modifier.padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = emphasized.headlineMediumEmphasized,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    StatusBadgePill(
                        granted = permissionGranted,
                        text = stringResource(if (permissionGranted) R.string.badge_ready else R.string.badge_setup)
                    )
                }
                Text(
                    text = stringResource(R.string.app_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // System Status Card
            StatusCard(
                permissionGranted = permissionGranted,
                serviceListed = serviceListed,
                lastError = lastError,
                adbCommand = adbCommand,
                onCopyAdb = {
                    val clipboard = context.getSystemService(ClipboardManager::class.java)
                    clipboard?.setPrimaryClip(ClipData.newPlainText("ADB command", adbCommand))
                    Toast.makeText(context, R.string.adb_copied, Toast.LENGTH_SHORT).show()
                },
                onResetService = {
                    JitLockController.cleanupIfListed(context)
                    refreshSystemStatus()
                }
            )

            // Section Header
            Text(
                text = stringResource(R.string.settings_section_title),
                style = emphasized.labelLargeEmphasized,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 8.dp, top = 4.dp)
            )

            // Connected Material 3 Expressive Settings Stack
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                // Card 0: Activation Mode
                Surface(
                    shape = M3ETokens.groupedCardShape(index = 0, count = 3),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SettingIconBox(
                                icon = AppIcons.Touch,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                iconColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.setting_mode_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(
                                        if (doubleTapEnabled) R.string.setting_mode_double_desc
                                        else R.string.setting_mode_single_desc
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        ExpressiveSegmentedBar(
                            options = listOf(
                                stringResource(R.string.mode_double_tap),
                                stringResource(R.string.mode_single_tap)
                            ),
                            selectedIndex = if (doubleTapEnabled) 0 else 1,
                            onSelect = { idx ->
                                val enabled = idx == 0
                                doubleTapEnabled = enabled
                                AppPrefs.setDoubleTapEnabled(context, enabled)
                            }
                        )
                    }
                }

                // Card 1: Native Pixel Haptics + Presets
                Surface(
                    shape = M3ETokens.groupedCardShape(index = 1, count = 3),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SettingIconBox(
                                icon = AppIcons.Vibration,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                iconColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.setting_haptic_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.setting_haptic_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            ExpressiveSwitch(
                                checked = hapticEnabled,
                                onCheckedChange = { checked ->
                                    hapticEnabled = checked
                                    AppPrefs.setHapticEnabled(context, checked)
                                    if (checked) {
                                        HapticsHelper.previewPreset(context, hapticPreset)
                                    }
                                }
                            )
                        }

                        AnimatedVisibility(
                            visible = hapticEnabled,
                            enter = expandVertically(M3ETokens.defaultSpatial()) + fadeIn(M3ETokens.defaultEffects()),
                            exit = shrinkVertically(M3ETokens.defaultSpatial()) + fadeOut(M3ETokens.fastEffects())
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                val presets = remember {
                                    listOf(
                                        HapticPreset.SINGLE_CLICK,
                                        HapticPreset.UNLOCK_LIKE,
                                        HapticPreset.LOCK_LATCH
                                    )
                                }
                                ExpressiveSegmentedBar(
                                    options = listOf(
                                        stringResource(R.string.haptic_chip_click),
                                        stringResource(R.string.haptic_chip_unlock),
                                        stringResource(R.string.haptic_chip_latch)
                                    ),
                                    selectedIndex = presets.indexOf(hapticPreset).coerceAtLeast(0),
                                    onSelect = { idx ->
                                        val selected = presets[idx]
                                        hapticPreset = selected
                                        AppPrefs.setHapticPreset(context, selected)
                                        HapticsHelper.previewPreset(context, selected)
                                    }
                                )
                                Text(
                                    text = stringResource(
                                        when (hapticPreset) {
                                            HapticPreset.SINGLE_CLICK -> R.string.haptic_desc_click
                                            HapticPreset.UNLOCK_LIKE -> R.string.haptic_desc_unlock
                                            HapticPreset.LOCK_LATCH -> R.string.haptic_desc_latch
                                        }
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Card 2: Widget Placement Outline
                Surface(
                    shape = M3ETokens.groupedCardShape(index = 2, count = 3),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SettingIconBox(
                            icon = AppIcons.Outline,
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            iconColor = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.setting_outline_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.setting_outline_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        ExpressiveSwitch(
                            checked = outlineVisible,
                            onCheckedChange = { checked ->
                                outlineVisible = checked
                                AppPrefs.setOutlineVisible(context, checked)
                                TapToLockWidgetProvider.updateAllWidgets(context)
                            }
                        )
                    }
                }
            }

            // Actions Section
            Text(
                text = stringResource(R.string.actions_section_title),
                style = emphasized.labelLargeEmphasized,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 8.dp, top = 4.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        val manager = AppWidgetManager.getInstance(context)
                        if (manager.isRequestPinAppWidgetSupported) {
                            val provider = ComponentName(context, TapToLockWidgetProvider::class.java)
                            manager.requestPinAppWidget(provider, null, null)
                        } else {
                            Toast.makeText(context, R.string.toast_pin_unsupported, Toast.LENGTH_LONG).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(M3ETokens.CornerExtraLarge),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = AppIcons.AddWidget,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.btn_add_widget),
                        style = emphasized.labelLargeEmphasized
                    )
                }

                FilledTonalButton(
                    onClick = {
                        when (JitLockController.requestLock(context)) {
                            LockAttemptResult.MISSING_PERMISSION -> {
                                Toast.makeText(context, R.string.toast_missing_permission, Toast.LENGTH_SHORT).show()
                            }
                            else -> refreshSystemStatus()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(M3ETokens.CornerExtraLarge)
                ) {
                    Icon(
                        imageVector = AppIcons.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.btn_test_lock),
                        style = emphasized.labelLargeEmphasized
                    )
                }
            }

            // Minimal privacy & overhead footer
            Text(
                text = stringResource(R.string.privacy_footer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 8.dp)
            )
        }
    }
}

@Composable
private fun StatusBadgePill(
    granted: Boolean,
    text: String
) {
    val bg by animateColorAsState(
        targetValue = if (granted) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.errorContainer
        },
        animationSpec = M3ETokens.defaultEffects(),
        label = "badge_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (granted) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onErrorContainer
        },
        animationSpec = M3ETokens.defaultEffects(),
        label = "badge_fg"
    )
    Surface(
        shape = CircleShape,
        color = bg
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun StatusCard(
    permissionGranted: Boolean,
    serviceListed: Boolean,
    lastError: String?,
    adbCommand: String,
    onCopyAdb: () -> Unit,
    onResetService: () -> Unit
) {
    val containerColor by animateColorAsState(
        targetValue = if (permissionGranted) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
        },
        animationSpec = M3ETokens.defaultEffects(),
        label = "status_card_bg"
    )
    val accentBg = if (permissionGranted) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.error
    }
    val accentFg = if (permissionGranted) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onError
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(accentBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (permissionGranted) AppIcons.Check else AppIcons.Warning,
                        contentDescription = null,
                        tint = accentFg,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.status_section_title),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(
                            if (permissionGranted) R.string.status_granted else R.string.status_missing
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Live service idle pill (tappable to clean if somehow still listed)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (serviceListed) {
                    MaterialTheme.colorScheme.errorContainer
                } else {
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
                },
                modifier = if (serviceListed) {
                    Modifier.clickable(role = Role.Button, onClick = onResetService)
                } else {
                    Modifier
                }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                if (serviceListed) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.primary
                            )
                    )
                    Text(
                        text = stringResource(
                            if (serviceListed) R.string.status_service_listed
                            else R.string.status_service_idle
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (serviceListed) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }

            if (!lastError.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(
                        text = lastError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    )
                }
            }

            AnimatedVisibility(
                visible = !permissionGranted,
                enter = expandVertically(M3ETokens.defaultSpatial()) + fadeIn(M3ETokens.defaultEffects()),
                exit = shrinkVertically(M3ETokens.defaultSpatial()) + fadeOut(M3ETokens.fastEffects())
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.adb_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        SelectionContainer {
                            Text(
                                text = adbCommand,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            )
                        }
                    }
                    FilledTonalButton(
                        onClick = onCopyAdb,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(M3ETokens.CornerExtraLarge),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        Icon(
                            imageVector = AppIcons.Copy,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.btn_copy_adb),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingIconBox(
    icon: ImageVector,
    containerColor: Color,
    iconColor: Color
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(21.dp)
        )
    }
}

@Composable
private fun ExpressiveSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        thumbContent = if (checked) {
            {
                Icon(
                    imageVector = AppIcons.Check,
                    contentDescription = null,
                    modifier = Modifier.size(SwitchDefaults.IconSize)
                )
            }
        } else {
            null
        }
    )
}

@Composable
private fun ExpressiveSegmentedBar(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val bgColor by animateColorAsState(
                targetValue = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHighest
                },
                animationSpec = M3ETokens.defaultEffects(),
                label = "seg_bg_$index"
            )
            val contentColor by animateColorAsState(
                targetValue = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                animationSpec = M3ETokens.defaultEffects(),
                label = "seg_fg_$index"
            )
            val outerCorner: Dp by animateDpAsState(
                targetValue = if (selected) 22.dp else 18.dp,
                animationSpec = M3ETokens.fastSpatial(),
                label = "seg_radius_$index"
            )
            val shape = M3ETokens.connectedSegmentShape(
                index = index,
                count = options.size,
                selected = selected,
                outer = outerCorner,
                inner = 6.dp
            )
            Surface(
                shape = shape,
                color = bgColor,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(shape)
                    .clickable(role = Role.RadioButton) { onSelect(index) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (selected) {
                        Icon(
                            imageVector = AppIcons.Check,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Lightweight inline Material vector icons (zero material-icons-extended bloat).
 */
private object AppIcons {
    val Check: ImageVector by lazy {
        ImageVector.Builder("Check", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.4f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 12.5f)
                lineTo(9.8f, 17.2f)
                lineTo(19f, 7.5f)
            }
        }.build()
    }

    val Warning: ImageVector by lazy {
        ImageVector.Builder("Warning", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 4f)
                lineTo(20.5f, 19f)
                lineTo(3.5f, 19f)
                close()
                moveTo(12f, 10f)
                lineTo(12f, 13.5f)
                moveTo(12f, 16.3f)
                lineTo(12f, 16.4f)
            }
        }.build()
    }

    val Copy: ImageVector by lazy {
        ImageVector.Builder("Copy", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 9f)
                horizontalLineTo(19f)
                verticalLineTo(20f)
                horizontalLineTo(9f)
                close()
                moveTo(15f, 9f)
                verticalLineTo(5f)
                horizontalLineTo(5f)
                verticalLineTo(16f)
                horizontalLineTo(9f)
            }
        }.build()
    }

    val Lock: ImageVector by lazy {
        ImageVector.Builder("Lock", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8f, 10f)
                verticalLineTo(7.5f)
                arcTo(4f, 4f, 0f, isMoreThanHalf = true, isPositiveArc = true, 16f, 7.5f)
                verticalLineTo(10f)
                moveTo(6f, 10f)
                horizontalLineTo(18f)
                arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 20f, 12f)
                verticalLineTo(18f)
                arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 18f, 20f)
                horizontalLineTo(6f)
                arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 4f, 18f)
                verticalLineTo(12f)
                arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 6f, 10f)
                close()
                moveTo(12f, 14f)
                lineTo(12f, 16.5f)
            }
        }.build()
    }

    val Touch: ImageVector by lazy {
        ImageVector.Builder("Touch", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 4f)
                arcTo(5f, 5f, 0f, isMoreThanHalf = false, isPositiveArc = false, 7f, 9f)
                moveTo(12f, 4f)
                arcTo(5f, 5f, 0f, isMoreThanHalf = false, isPositiveArc = true, 17f, 9f)
                moveTo(12f, 7.5f)
                verticalLineTo(14.5f)
                moveTo(9f, 11.5f)
                lineTo(12f, 14.5f)
                lineTo(15f, 11.5f)
                moveTo(7f, 18.5f)
                horizontalLineTo(17f)
            }
        }.build()
    }

    val Vibration: ImageVector by lazy {
        ImageVector.Builder("Vibration", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 6f)
                horizontalLineTo(15f)
                arcTo(1.5f, 1.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, 16.5f, 7.5f)
                verticalLineTo(16.5f)
                arcTo(1.5f, 1.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, 15f, 18f)
                horizontalLineTo(9f)
                arcTo(1.5f, 1.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, 7.5f, 16.5f)
                verticalLineTo(7.5f)
                arcTo(1.5f, 1.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, 9f, 6f)
                close()
                moveTo(4.5f, 9f)
                verticalLineTo(15f)
                moveTo(19.5f, 9f)
                verticalLineTo(15f)
                moveTo(2f, 11f)
                verticalLineTo(13f)
                moveTo(22f, 11f)
                verticalLineTo(13f)
            }
        }.build()
    }

    val Outline: ImageVector by lazy {
        ImageVector.Builder("Outline", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 8f)
                verticalLineTo(5f)
                horizontalLineTo(8f)
                moveTo(16f, 5f)
                horizontalLineTo(20f)
                verticalLineTo(8f)
                moveTo(20f, 16f)
                verticalLineTo(19f)
                horizontalLineTo(16f)
                moveTo(8f, 19f)
                horizontalLineTo(4f)
                verticalLineTo(16f)
                moveTo(12f, 9f)
                verticalLineTo(15f)
                moveTo(9f, 12f)
                horizontalLineTo(15f)
            }
        }.build()
    }

    val AddWidget: ImageVector by lazy {
        ImageVector.Builder("AddWidget", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.5f, 4.5f)
                horizontalLineTo(10f)
                verticalLineTo(10f)
                horizontalLineTo(4.5f)
                close()
                moveTo(14f, 4.5f)
                horizontalLineTo(19.5f)
                verticalLineTo(10f)
                horizontalLineTo(14f)
                close()
                moveTo(4.5f, 14f)
                horizontalLineTo(10f)
                verticalLineTo(19.5f)
                horizontalLineTo(4.5f)
                close()
                moveTo(16.75f, 14f)
                verticalLineTo(19.5f)
                moveTo(14f, 16.75f)
                horizontalLineTo(19.5f)
            }
        }.build()
    }
}
