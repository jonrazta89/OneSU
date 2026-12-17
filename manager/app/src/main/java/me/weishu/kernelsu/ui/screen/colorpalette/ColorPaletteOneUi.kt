package me.weishu.kernelsu.ui.screen.colorpalette

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.oneui.OneUiCard
import me.weishu.kernelsu.ui.component.oneui.OneUiDivider
import me.weishu.kernelsu.ui.component.oneui.OneUiListItem
import me.weishu.kernelsu.ui.component.oneui.OneUiSectionHeader
import me.weishu.kernelsu.ui.component.oneui.OneUiSwitchItem
import me.weishu.kernelsu.ui.component.oneui.OneUiTopBar
import me.weishu.kernelsu.ui.theme.AppThemeStyle
import me.weishu.kernelsu.ui.theme.ColorMode

@Composable
fun ColorPaletteScreenOneUi(
    state: ColorPaletteUiState,
    actions: ColorPaletteScreenActions,
) {
    val dark = state.currentColorMode.isDark || (state.currentColorMode.isSystem && isSystemInDarkTheme())
    val amoled = state.currentColorMode.isAmoled

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        OneUiTopBar(title = stringResource(R.string.settings_theme), onBack = actions.onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                OneUiSectionHeader(title = "Appearance")
                OneUiCard {
                    var showTheme = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(true) }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showTheme.value = !showTheme.value },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Theme",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    if (showTheme.value) "Tap to hide theme settings" else "${state.currentAppThemeStyle.label} · live preview",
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
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            AppThemeStyle.entries.forEach { style ->
                                val selected = state.currentAppThemeStyle == style
                                val color = when (style) {
                                    AppThemeStyle.ONEUI -> Color(0xFF387AFF)
                                    AppThemeStyle.DFROOT -> Color(0xFF4EA6FF)
                                    AppThemeStyle.OCEAN -> Color(0xFF00A9C7)
                                    AppThemeStyle.SUNSET -> Color(0xFFFF7A45)
                                    AppThemeStyle.FOREST -> Color(0xFF34B26B)
                                    AppThemeStyle.VIOLET -> Color(0xFF9A7BFF)
                                    AppThemeStyle.ROSE -> Color(0xFFFF5D8A)
                                    AppThemeStyle.MIDNIGHT -> Color(0xFF7AA2FF)
                                    AppThemeStyle.GOLD -> Color(0xFFE0B04A)
                                    AppThemeStyle.CRIMSON -> Color(0xFFD1001F)
                                }
                                Box(
                                    modifier = Modifier
                                        .size(if (selected) 28.dp else 24.dp)
                                        .background(color, RoundedCornerShape(50))
                                        .clickable { actions.onSetAppThemeStyle(style) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (selected) {
                                        Box(
                                            Modifier
                                                .size(8.dp)
                                                .background(Color.White, RoundedCornerShape(50))
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeToggle(
                                label = "Dark",
                                checked = dark,
                                onChecked = { enabled ->
                                    actions.onSetColorMode(
                                        when {
                                            enabled && amoled -> ColorMode.DARK_AMOLED
                                            enabled -> ColorMode.DARK
                                            else -> ColorMode.LIGHT
                                        }
                                    )
                                },
                                modifier = Modifier.weight(1f),
                            )
                            ThemeToggle(
                                label = "AMOLED",
                                checked = amoled,
                                onChecked = { enabled ->
                                    actions.onSetColorMode(if (enabled) ColorMode.DARK_AMOLED else ColorMode.DARK)
                                },
                                modifier = Modifier.weight(1f),
                                enabled = dark,
                            )
                            ThemeToggle(
                                label = "Mono",
                                checked = state.monochrome,
                                onChecked = actions.onSetThemeMonochrome,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeToggle(
    label: String,
    checked: Boolean,
    onChecked: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val bg = if (checked) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceContainerLowest
    val fg = when {
        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        checked -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Box(
        modifier = modifier
            .background(bg, RoundedCornerShape(14.dp))
            .clickable(enabled = enabled) { onChecked(!checked) }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = fg)
    }
}
