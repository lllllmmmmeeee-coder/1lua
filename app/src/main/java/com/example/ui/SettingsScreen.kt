package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.tools.LuaSortOrder
import com.example.utils.AppLocalization

@Composable
fun SettingsScreen(
    state: RJToolUiState,
    onLanguageSelected: (String) -> Unit,
    onSortOrderSelected: (LuaSortOrder) -> Unit,
    onTolerantChanged: (Boolean) -> Unit,
    onBackToTools: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = state.strings
    val version = stringResource(id = R.string.app_version)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column {
            Text(
                text = s.settingsTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = s.appSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        RJCard {
            Text(text = s.languageTitle, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = s.languageSub,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppLocalization.supportedLanguages.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        pair.forEach { lang ->
                            RJSoftButton(
                                text = lang.label,
                                selected = state.languageMode == lang.code,
                                onClick = { onLanguageSelected(lang.code) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("lang_${lang.code}"),
                            )
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        RJCard {
            Text(text = s.luaOrderTitle, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = s.luaOrderSub,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RJSoftButton(
                    text = s.sortNewest,
                    selected = state.luaSortOrder == LuaSortOrder.MODIFIED_DESC,
                    onClick = { onSortOrderSelected(LuaSortOrder.MODIFIED_DESC) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sort_newest"),
                )
                RJSoftButton(
                    text = s.sortName,
                    selected = state.luaSortOrder == LuaSortOrder.NAME_ASC,
                    onClick = { onSortOrderSelected(LuaSortOrder.NAME_ASC) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sort_name"),
                )
                RJSoftButton(
                    text = s.sortOldest,
                    selected = state.luaSortOrder == LuaSortOrder.MODIFIED_ASC,
                    onClick = { onSortOrderSelected(LuaSortOrder.MODIFIED_ASC) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sort_oldest"),
                )
            }
        }

        RJCard {
            Text(text = s.luaDecompileSection, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .toggleable(
                        value = state.luaDecompileTolerant,
                        role = Role.Checkbox,
                        onValueChange = onTolerantChanged,
                    )
                    .testTag("tolerant_checkbox"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = state.luaDecompileTolerant,
                    onCheckedChange = null,
                    colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
                )
                Text(
                    text = s.tolerantMode,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = 10.dp),
                )
            }
            Text(
                text = s.tolerantModeDesc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        RJCard {
            Text(text = s.openArchitectureTitle, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = s.openArchitectureDesc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        RJCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.rjtool_icon_original),
                    contentDescription = "RJTool Open",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp)),
                )
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(text = stringResource(id = R.string.app_name), style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = s.toolkitSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    LtrMonoText(
                        text = "v$version",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = MaterialTheme.typography.labelMedium.fontSize,
                    )
                }
            }
        }

        RJSoftButton(
            text = s.backToTools,
            onClick = onBackToTools,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("back_to_tools_button"),
        )
    }
}
