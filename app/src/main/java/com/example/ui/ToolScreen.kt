package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tools.LuaCompileOptions
import com.example.tools.PakCustomMode
import com.example.tools.ToolMode
import com.example.utils.DeviceInfoProvider
import com.example.utils.WorkspaceManager
import java.io.File
import java.util.Locale

@Composable
fun ToolScreen(
    state: RJToolUiState,
    onBack: () -> Unit,
    onChooseFiles: () -> Unit,
    onDismissPicker: () -> Unit,
    onConfirmFiles: (Set<String>) -> Unit,
    onPakLuaOnlyChanged: (Boolean) -> Unit,
    onPakDecompileChanged: (Boolean) -> Unit,
    onPakCustomEnabledChanged: (Boolean) -> Unit,
    onPakCustomModeChanged: (PakCustomMode) -> Unit,
    onUpdateCompileOptions: ((LuaCompileOptions) -> LuaCompileOptions) -> Unit,
    onRunTool: () -> Unit,
    onCancelTask: () -> Unit,
    onClearLog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = state.strings
    val mode = state.activeTool
    val rootDir = File(state.workspaceRootPath.ifBlank { WorkspaceManager.ROOT_DIR.absolutePath })
    val inputDirPath = WorkspaceManager.subDir(rootDir, mode.inputFolder).absolutePath
    val editedDirPath = WorkspaceManager.subDir(rootDir, "EDITTED").absolutePath
    val outputDirPath = WorkspaceManager.subDir(rootDir, mode.outputFolder).absolutePath

    val title = when (mode) {
        ToolMode.PAK_UNPACK -> s.pakUnpackTitle
        ToolMode.PAK_REPACK -> s.pakRepackTitle
        ToolMode.LUA_DECOMPILE -> s.luaDecompileTitle
        ToolMode.LUA_COMPILE -> s.luaCompileTitle
    }
    val subtitle = when (mode) {
        ToolMode.PAK_UNPACK -> s.pakUnpackSub
        ToolMode.PAK_REPACK -> s.pakRepackSub
        ToolMode.LUA_DECOMPILE -> s.luaDecompileSub
        ToolMode.LUA_COMPILE -> s.luaCompileSub
    }
    val runLabel = when (mode) {
        ToolMode.PAK_UNPACK -> s.startUnpack
        ToolMode.PAK_REPACK -> s.startRepack
        ToolMode.LUA_DECOMPILE -> s.startDecompile
        ToolMode.LUA_COMPILE -> s.startCompile
    }

    val selectedSummary = when (state.selectedFiles.size) {
        0 -> s.notSelected
        1 -> state.selectedFiles.first().substringAfterLast('/')
        else -> String.format(Locale.US, s.filesSelectedFmt, state.selectedFiles.size)
    }
    val canRun = !state.isRunning && (
        state.selectedFiles.isNotEmpty() ||
            (mode == ToolMode.PAK_REPACK && state.pakCustomEnabled && state.pakCustomMode == PakCustomMode.EDITED)
        )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TextButton(
            onClick = { if (!state.isRunning) onBack() },
            enabled = !state.isRunning,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("tool_back_button"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = s.back,
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = s.back, color = MaterialTheme.colorScheme.primary)
        }

        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (!state.workspaceNotice.isNullOrBlank()) {
            RJCard(padding = PaddingValues(12.dp)) {
                Text(
                    text = state.workspaceNotice,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }

        RJCard(padding = PaddingValues(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${s.inputLabel} · ${mode.inputFolder}",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    if (state.selectedFiles.size == 1) {
                        LtrMonoText(
                            text = selectedSummary,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            maxLines = 2,
                        )
                    } else {
                        Text(
                            text = selectedSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                RJSoftButton(
                    text = s.choose,
                    enabled = !state.isRunning,
                    onClick = onChooseFiles,
                    modifier = Modifier.testTag("choose_files_button"),
                )
            }
        }

        if (mode.usesEditedFolder) {
            PathInfoCard(label = s.editedLabel, path = editedDirPath)
        }
        PathInfoCard(label = s.outputLabel, path = outputDirPath)

        if (mode == ToolMode.PAK_UNPACK) {
            RJCard(padding = PaddingValues(12.dp)) {
                OptionCheckboxRow(s.luaOnlyOption, null, state.pakLuaOnly, onPakLuaOnlyChanged, "pak_lua_only")
                OptionCheckboxRow(s.decompileLuaOption, null, state.pakDecompileLua, onPakDecompileChanged, "pak_decompile_lua")
            }
        }

        if (mode == ToolMode.PAK_REPACK) {
            RJCard(padding = PaddingValues(12.dp)) {
                OptionCheckboxRow(s.customRepackOption, null, state.pakCustomEnabled, onPakCustomEnabledChanged, "pak_custom_checkbox")
                Column(modifier = Modifier.alpha(if (state.pakCustomEnabled) 1f else 0.45f)) {
                    RadioOptionRow(
                        label = s.modeIndexCsv,
                        selected = state.pakCustomMode == PakCustomMode.INDEX,
                        enabled = state.pakCustomEnabled,
                        onSelect = { onPakCustomModeChanged(PakCustomMode.INDEX) },
                        testTag = "repack_mode_index",
                    )
                    RadioOptionRow(
                        label = s.modeEditedDir,
                        selected = state.pakCustomMode == PakCustomMode.EDITED,
                        enabled = state.pakCustomEnabled,
                        onSelect = { onPakCustomModeChanged(PakCustomMode.EDITED) },
                        testTag = "repack_mode_edited",
                    )
                }
            }
        }

        if (mode == ToolMode.LUA_COMPILE) {
            val opts = state.compileOptions
            RJCard(padding = PaddingValues(14.dp)) {
                Text(s.compileSettingsTitle, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    s.compileSettingsSub,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(8.dp))
                OptionCheckboxRow(
                    label = s.stripDebugOption,
                    description = s.stripDebugDesc,
                    checked = opts.stripDebug,
                    onCheckedChange = { v -> onUpdateCompileOptions { it.copy(stripDebug = v) } },
                    testTag = "compile_strip_debug",
                )
                OptionCheckboxRow(
                    label = s.verifyBytecodeOption,
                    description = s.verifyBytecodeDesc,
                    checked = opts.verifyBytecode,
                    onCheckedChange = { v -> onUpdateCompileOptions { it.copy(verifyBytecode = v) } },
                    testTag = "compile_verify_bytecode",
                )
                OptionCheckboxRow(
                    label = s.emitDisassemblyOption,
                    description = s.emitDisassemblyDesc,
                    checked = opts.emitDisassembly,
                    onCheckedChange = { v -> onUpdateCompileOptions { it.copy(emitDisassembly = v) } },
                    testTag = "compile_emit_disassembly",
                )
            }
        }

        if (state.isRunning) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RJPrimaryButton(
                    text = s.running,
                    enabled = false,
                    onClick = {},
                    modifier = Modifier
                        .weight(1f)
                        .testTag("run_tool_button"),
                )
                RJSoftButton(
                    text = s.stopTask,
                    onClick = onCancelTask,
                    modifier = Modifier.testTag("cancel_tool_button"),
                )
            }
        } else {
            RJPrimaryButton(
                text = runLabel,
                enabled = canRun,
                onClick = onRunTool,
                modifier = Modifier.testTag("run_tool_button"),
            )
        }

        if (state.isRunning || state.progressStage.isNotBlank()) {
            RJCard(padding = PaddingValues(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = state.progressStage,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    LtrMonoText(
                        text = "${String.format(Locale.US, "%.1f", state.elapsedSeconds)} s",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (state.progressFraction > 0f || !state.isRunning) {
                    LinearProgressIndicator(
                        progress = { state.progressFraction },
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary,
                    )
                } else {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (state.progressFile.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    LtrMonoText(
                        text = state.progressFile,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        maxLines = 1,
                    )
                }
            }
        }

        if (state.logText.isNotBlank()) {
            RJMonospaceLogCard(
                strings = s,
                text = state.logText,
                isError = state.lastSuccess == false,
                onClear = onClearLog,
            )
        }
    }

    if (state.showFilePicker) {
        var tempSelection by remember(state.availableFiles, state.selectedFiles) {
            mutableStateOf(state.selectedFiles)
        }
        AlertDialog(
            onDismissRequest = onDismissPicker,
            title = { Text(text = "${s.choose} (${mode.inputFolder})", style = MaterialTheme.typography.titleMedium) },
            text = {
                if (state.availableFiles.isEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(text = s.noFilesFound, style = MaterialTheme.typography.bodyMedium)
                        LtrMonoText(text = inputDirPath, fontSize = 11.5.sp)
                    }
                } else {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            TextButton(
                                onClick = { tempSelection = state.availableFiles.map { it.file.absolutePath }.toSet() },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("picker_select_all"),
                            ) {
                                Text(s.selectAll)
                            }
                            TextButton(
                                onClick = { tempSelection = emptySet() },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("picker_clear_all"),
                            ) {
                                Text(s.clearAll)
                            }
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 320.dp)
                                .verticalScroll(rememberScrollState()),
                        ) {
                            state.availableFiles.forEach { item ->
                                val path = item.file.absolutePath
                                val checked = path in tempSelection
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .toggleable(
                                            value = checked,
                                            role = Role.Checkbox,
                                            onValueChange = { nowChecked ->
                                                tempSelection = if (nowChecked) tempSelection + path else tempSelection - path
                                            },
                                        )
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Checkbox(
                                        checked = checked,
                                        onCheckedChange = null,
                                        colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
                                    )
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(start = 10.dp),
                                    ) {
                                        LtrMonoText(
                                            text = item.name,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                        )
                                        LtrMonoText(
                                            text = DeviceInfoProvider.formatBytes(item.sizeBytes),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 10.5.sp,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { onConfirmFiles(tempSelection) },
                    modifier = Modifier.testTag("picker_confirm_button"),
                ) {
                    Text(s.confirm)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismissPicker,
                    modifier = Modifier.testTag("picker_cancel_button"),
                ) {
                    Text(s.cancel)
                }
            },
        )
    }
}

@Composable
private fun PathInfoCard(label: String, path: String) {
    RJCard(padding = PaddingValues(14.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
        Spacer(modifier = Modifier.height(4.dp))
        SelectionContainer {
            LtrMonoText(
                text = path,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.5.sp,
            )
        }
    }
}

@Composable
private fun OptionCheckboxRow(
    label: String,
    description: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .toggleable(
                    value = checked,
                    role = Role.Checkbox,
                    onValueChange = onCheckedChange,
                )
                .testTag(testTag),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = null,
                colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
            )
            Column(modifier = Modifier.padding(start = 10.dp)) {
                Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                if (!description.isNullOrBlank()) {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun RadioOptionRow(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onSelect: () -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onSelect,
            )
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
            enabled = enabled,
            colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(start = 10.dp),
        )
    }
}
