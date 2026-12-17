package me.weishu.kernelsu.ui.screen.settings

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Adb
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.FolderDelete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.weishu.kernelsu.ui.theme.AppThemeStyle
import me.weishu.kernelsu.ui.theme.ColorMode
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.weishu.kernelsu.BuildConfig
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ksuApp
import me.weishu.kernelsu.ui.component.dialog.rememberConfirmDialog
import me.weishu.kernelsu.ui.component.dialog.rememberLoadingDialog
import me.weishu.kernelsu.ui.component.oneui.OneUiCard
import me.weishu.kernelsu.ui.component.oneui.OneUiDivider
import me.weishu.kernelsu.ui.component.oneui.OneUiListItem
import me.weishu.kernelsu.ui.component.oneui.OneUiSwitchItem
import me.weishu.kernelsu.ui.component.oneui.OneUiTopBar
import me.weishu.kernelsu.ui.component.oneui.OneSuUpdateActionButtons
import me.weishu.kernelsu.ui.component.statustag.StatusTag
import me.weishu.kernelsu.ui.component.uninstalldialog.UninstallDialog
import me.weishu.kernelsu.ui.screen.home.getManagerVersion
import me.weishu.kernelsu.ui.util.checkNewVersion
import me.weishu.kernelsu.ui.util.module.LatestVersionInfo
import me.weishu.kernelsu.ui.util.getBugreportFile

@Composable
private fun featureSummary(status: String, defaultSummaryRes: Int): String = when (status) {
    "unsupported" -> stringResource(R.string.feature_status_unsupported_summary)
    "managed" -> stringResource(R.string.feature_status_managed_summary)
    "forced" -> stringResource(R.string.feature_status_forced_summary)
    else -> stringResource(defaultSummaryRes)
}

@Composable
fun SettingPagerOneUi(
    uiState: SettingsUiState,
    actions: SettingsScreenActions,
    bottomInnerPadding: Dp,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val loadingDialog = rememberLoadingDialog()
    var showUninstallDialog by remember { mutableStateOf(false) }
    var showSuCompatDialog by remember { mutableStateOf(false) }

    val suCompatModes = listOf(
        stringResource(R.string.settings_mode_enable_by_default),
        stringResource(R.string.settings_mode_disable_until_reboot),
        stringResource(R.string.settings_mode_disable_always),
    )

    UninstallDialog(
        show = showUninstallDialog,
        onDismissRequest = { showUninstallDialog = false },
    )

    if (showSuCompatDialog) {
        AlertDialog(
            onDismissRequest = { showSuCompatDialog = false },
            title = { Text(stringResource(R.string.settings_sucompat)) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    suCompatModes.forEachIndexed { index, label ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    actions.onSetSuCompatMode(index)
                                    showSuCompatDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = uiState.suCompatMode == index,
                                onClick = {
                                    actions.onSetSuCompatMode(index)
                                    showSuCompatDialog = false
                                },
                            )
                            Text(text = label, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSuCompatDialog = false }) {
                    Text(stringResource(android.R.string.cancel))
                }
            },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        OneUiTopBar(title = stringResource(R.string.settings))
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = bottomInnerPadding + 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                OneUiCard {
                    OneUiSwitchItem(
                        title = stringResource(R.string.settings_module_check_update),
                        summary = stringResource(R.string.settings_check_update_summary),
                        icon = Icons.Filled.SystemUpdate,
                        checked = uiState.checkModuleUpdate,
                        onCheckedChange = actions.onSetCheckModuleUpdate,
                    )
                }
            }

            item {
                val dark = uiState.themeMode == 2 || uiState.themeMode == 5 || uiState.themeMode == 6 || ((uiState.themeMode == 0 || uiState.themeMode == 3) && isSystemInDarkTheme())
                val amoled = uiState.themeMode == 6
                val currentStyle = AppThemeStyle.fromId(uiState.appThemeStyle)
                val showTheme = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(true) }
                OneUiCard {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { showTheme.value = !showTheme.value },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            androidx.compose.material3.Icon(
                                imageVector = Icons.Filled.Palette,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(end = 16.dp).size(22.dp),
                            )
                            Column(Modifier.weight(1f)) {
                                Text("Theme", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    if (showTheme.value) "Tap to hide theme settings" else "${currentStyle.label} · live preview",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                if (showTheme.value) "Close" else "Open",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        if (showTheme.value) {
                            Spacer(Modifier.height(12.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                AppThemeStyle.entries.forEach { style ->
                                    val selected = currentStyle == style
                                    val color = when (style) {
                                        AppThemeStyle.ONEUI -> androidx.compose.ui.graphics.Color(0xFF387AFF)
                                        AppThemeStyle.DFROOT -> androidx.compose.ui.graphics.Color(0xFF4EA6FF)
                                        AppThemeStyle.OCEAN -> androidx.compose.ui.graphics.Color(0xFF00A9C7)
                                        AppThemeStyle.SUNSET -> androidx.compose.ui.graphics.Color(0xFFFF7A45)
                                        AppThemeStyle.FOREST -> androidx.compose.ui.graphics.Color(0xFF34B26B)
                                        AppThemeStyle.VIOLET -> androidx.compose.ui.graphics.Color(0xFF9A7BFF)
                                        AppThemeStyle.ROSE -> androidx.compose.ui.graphics.Color(0xFFFF5D8A)
                                        AppThemeStyle.MIDNIGHT -> androidx.compose.ui.graphics.Color(0xFF7AA2FF)
                                        AppThemeStyle.GOLD -> androidx.compose.ui.graphics.Color(0xFFE0B04A)
                                        AppThemeStyle.CRIMSON -> androidx.compose.ui.graphics.Color(0xFFD1001F)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(if (selected) 28.dp else 24.dp)
                                            .background(color, RoundedCornerShape(50))
                                            .clickable { actions.onSetAppThemeStyle(style.id) },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (selected) {
                                            Box(Modifier.size(8.dp).background(androidx.compose.ui.graphics.Color.White, RoundedCornerShape(50)))
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val bgSelected = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                val bgNormal = MaterialTheme.colorScheme.surfaceContainerLowest
                                fun modeFor(d: Boolean, a: Boolean) = when { d && a -> 6; d -> 2; else -> 1 }

                                val darkBg = if (dark) bgSelected else bgNormal
                                val darkFg = if (dark) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                Box(
                                    modifier = Modifier.weight(1f).background(darkBg, RoundedCornerShape(14.dp)).clickable { actions.onSetColorMode(modeFor(!dark, amoled)) }.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) { Text("Dark", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = darkFg) }

                                val amoledBg = if (amoled) bgSelected else bgNormal
                                val amoledFg = when { !dark -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f); amoled -> MaterialTheme.colorScheme.primary; else -> MaterialTheme.colorScheme.onSurfaceVariant }
                                Box(
                                    modifier = Modifier.weight(1f).background(amoledBg, RoundedCornerShape(14.dp)).clickable(enabled = dark) { actions.onSetColorMode(if (!amoled) 6 else 2) }.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) { Text("AMOLED", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = amoledFg) }

                                val monoBg = if (uiState.themeMonochrome) bgSelected else bgNormal
                                val monoFg = if (uiState.themeMonochrome) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                Box(
                                    modifier = Modifier.weight(1f).background(monoBg, RoundedCornerShape(14.dp)).clickable { actions.onSetThemeMonochrome(!uiState.themeMonochrome) }.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) { Text("Mono", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = monoFg) }
                            }
                        }
                    }
                }
            }

            item {
                OneUiCard {
                    OneUiListItem(
                        title = stringResource(R.string.settings_profile_template),
                        summary = stringResource(R.string.settings_profile_template_summary),
                        icon = Icons.Filled.Tune,
                        showChevron = true,
                        onClick = actions.onOpenProfileTemplate,
                    )
                }
            }

            item {
                OneUiCard {
                    val suCompatSupported = uiState.suCompatStatus == "supported"
                    OneUiListItem(
                        title = stringResource(R.string.settings_sucompat),
                        summary = if (suCompatSupported) {
                            suCompatModes.getOrElse(uiState.suCompatMode) { suCompatModes[0] }
                        } else {
                            featureSummary(uiState.suCompatStatus, R.string.settings_sucompat_summary)
                        },
                        icon = Icons.Filled.Shield,
                        enabled = suCompatSupported,
                        showChevron = true,
                        onClick = { showSuCompatDialog = true },
                    )
                    OneUiDivider()
                    OneUiSwitchItem(
                        title = stringResource(R.string.settings_kernel_umount),
                        summary = featureSummary(uiState.kernelUmountStatus, R.string.settings_kernel_umount_summary),
                        icon = Icons.Filled.FolderDelete,
                        checked = uiState.isKernelUmountEnabled,
                        enabled = uiState.kernelUmountStatus == "supported",
                        onCheckedChange = actions.onSetKernelUmountEnabled,
                    )
                    OneUiDivider()
                    OneUiSwitchItem(
                        title = stringResource(R.string.settings_selinux_hide),
                        summary = featureSummary(uiState.selinuxHideStatus, R.string.settings_selinux_hide_summary),
                        icon = Icons.Filled.EnhancedEncryption,
                        checked = uiState.isSelinuxHideEnabled,
                        enabled = uiState.selinuxHideStatus == "supported",
                        onCheckedChange = actions.onSetSelinuxHideEnabled,
                    )
                    OneUiDivider()
                    OneUiSwitchItem(
                        title = stringResource(R.string.settings_sulog),
                        summary = featureSummary(uiState.sulogStatus, R.string.settings_sulog_summary),
                        icon = Icons.Filled.History,
                        checked = uiState.isSulogEnabled,
                        enabled = uiState.sulogStatus == "supported",
                        onCheckedChange = actions.onSetSulogEnabled,
                    )
                    OneUiDivider()
                    OneUiSwitchItem(
                        title = stringResource(R.string.settings_adb_root),
                        summary = featureSummary(uiState.adbRootStatus, R.string.settings_adb_root_summary),
                        icon = Icons.Filled.Adb,
                        checked = uiState.isAdbRootEnabled,
                        enabled = uiState.adbRootStatus == "supported",
                        onCheckedChange = actions.onSetAdbRootEnabled,
                    )
                    OneUiDivider()
                    OneUiSwitchItem(
                        title = stringResource(R.string.settings_shell_su_adb_only),
                        summary = featureSummary(uiState.shellSuAdbOnlyStatus, R.string.settings_shell_su_adb_only_summary),
                        icon = Icons.Filled.Terminal,
                        checked = uiState.isShellSuAdbOnlyEnabled,
                        enabled = uiState.shellSuAdbOnlyStatus == "supported",
                        onCheckedChange = actions.onSetShellSuAdbOnlyEnabled,
                    )
                }
            }

            item {
                OneUiCard {
                    OneUiSwitchItem(
                        title = stringResource(R.string.settings_soft_reboot),
                        summary = stringResource(R.string.settings_soft_reboot_summary),
                        icon = Icons.Filled.RestartAlt,
                        enabled = !uiState.isLateLoadMode,
                        checked = uiState.isLateLoadMode || uiState.useSoftReboot,
                        onCheckedChange = actions.onSetUseSoftReboot,
                    )
                    OneUiDivider()
                    OneUiSwitchItem(
                        title = stringResource(R.string.settings_umount_modules_default),
                        summary = stringResource(R.string.settings_umount_modules_default_summary),
                        icon = Icons.Filled.Security,
                        checked = uiState.isDefaultUmountModules,
                        onCheckedChange = actions.onSetDefaultUmountModules,
                    )
                    OneUiDivider()
                    OneUiSwitchItem(
                        title = stringResource(R.string.enable_web_debugging),
                        summary = stringResource(R.string.enable_web_debugging_summary),
                        icon = Icons.Filled.BugReport,
                        checked = uiState.enableWebDebugging,
                        onCheckedChange = actions.onSetEnableWebDebugging,
                    )
                    OneUiDivider()
                    OneUiSwitchItem(
                        title = stringResource(R.string.settings_auto_jailbreak),
                        summary = stringResource(R.string.settings_auto_jailbreak_summary),
                        icon = Icons.Filled.Security,
                        enabled = uiState.isLateLoadMode,
                        checked = uiState.autoJailbreak,
                        onCheckedChange = actions.onSetAutoJailbreak,
                    )
                }
            }

            item {
                OneUiCard {
                    if (uiState.isLkmMode) {
                        OneUiListItem(
                            title = stringResource(R.string.settings_uninstall),
                            icon = Icons.Filled.DeleteForever,
                            iconTint = MaterialTheme.colorScheme.error,
                            enabled = !uiState.isLateLoadMode,
                            showChevron = true,
                            onClick = { showUninstallDialog = true },
                        )
                        OneUiDivider()
                    }
                    OneUiListItem(
                        title = stringResource(R.string.send_log),
                        icon = Icons.Filled.Share,
                        showChevron = true,
                        onClick = {
                            scope.launch {
                                val bugreport = loadingDialog.withLoading {
                                    withContext(Dispatchers.IO) { getBugreportFile(context) }
                                }
                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${BuildConfig.APPLICATION_ID}.fileprovider",
                                    bugreport,
                                )
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    setDataAndType(uri, "application/gzip")
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                runCatching {
                                    context.startActivity(Intent.createChooser(shareIntent, context.getString(R.string.send_log)))
                                }.onFailure {
                                    Toast.makeText(context, it.message ?: "Failed to share log", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                    )
                    OneUiDivider()
                    OneUiListItem(
                        title = stringResource(R.string.about),
                        icon = Icons.Filled.Info,
                        showChevron = true,
                        onClick = actions.onOpenAbout,
                    )
                }
            }
        }
    }
}
