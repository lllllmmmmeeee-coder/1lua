package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tools.FileItem
import com.example.tools.LuaCompileOptions
import com.example.tools.LuaSortOrder
import com.example.tools.PakCustomMode
import com.example.tools.PakUnpackOptions
import com.example.tools.RJToolBridge
import com.example.tools.TaskProgress
import com.example.tools.ToolMode
import com.example.utils.AppLocalization
import com.example.utils.AppStrings
import com.example.utils.DeviceInfoProvider
import com.example.utils.IntegrityChecker
import com.example.utils.OpenCheckReport
import com.example.utils.StorageHelper
import com.example.utils.WorkspaceManager
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppScreen {
    CHECK,
    HOME,
    SETTINGS,
    TOOL,
}

data class RJToolUiState(
    val screen: AppScreen = AppScreen.CHECK,
    val languageMode: String = "auto",
    val strings: AppStrings = AppLocalization.stringsFor("auto"),
    val checkReport: OpenCheckReport? = null,
    val isChecking: Boolean = true,
    val beijingTime: String = DeviceInfoProvider.formatBeijingTime(),
    val storageGranted: Boolean = false,
    val usingFallbackStorage: Boolean = false,
    val workspaceRootPath: String = "",
    val workspaceNotice: String? = null,
    val activeTool: ToolMode = ToolMode.PAK_UNPACK,
    val availableFiles: List<FileItem> = emptyList(),
    val selectedFiles: Set<String> = emptySet(),
    val showFilePicker: Boolean = false,
    val luaSortOrder: LuaSortOrder = LuaSortOrder.MODIFIED_DESC,
    val luaDecompileTolerant: Boolean = true,
    val pakLuaOnly: Boolean = false,
    val pakDecompileLua: Boolean = false,
    val pakCustomEnabled: Boolean = false,
    val pakCustomMode: PakCustomMode = PakCustomMode.INDEX,
    val compileOptions: LuaCompileOptions = LuaCompileOptions(),
    val isRunning: Boolean = false,
    val progressFraction: Float = 0f,
    val progressStage: String = "",
    val progressFile: String = "",
    val elapsedSeconds: Double = 0.0,
    val logText: String = "",
    val lastSuccess: Boolean? = null,
    val inspectedModuleName: String? = null,
    val inspectedModuleContent: String? = null,
)

class RJToolViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = WorkspaceManager.prefs(application)
    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<RJToolUiState> = _uiState.asStateFlow()

    private var activeTaskJob: Job? = null
    private val allowedAssetNames = IntegrityChecker.CORE_ASSET_PATHS.map { it.substringAfterLast('/') }.toSet()

    init {
        startClockTicker()
        runSelfCheck()
    }

    override fun onCleared() {
        activeTaskJob?.cancel()
        activeTaskJob = null
        super.onCleared()
    }

    private fun loadInitialState(): RJToolUiState {
        val lang = prefs.getString("language_mode", "auto") ?: "auto"
        val resolved = StorageHelper.resolveWorkspace(getApplication())
        return RJToolUiState(
            languageMode = lang,
            strings = AppLocalization.stringsFor(lang),
            storageGranted = resolved.hasFullAccess,
            usingFallbackStorage = resolved.isFallback,
            workspaceRootPath = resolved.rootDir.absolutePath,
            luaSortOrder = LuaSortOrder.fromKey(prefs.getString("lua_sort_order", LuaSortOrder.MODIFIED_DESC.key)),
            luaDecompileTolerant = prefs.getBoolean("lua_decompile_tolerant", true),
            pakLuaOnly = prefs.getBoolean("pak_lua_only", false),
            pakDecompileLua = prefs.getBoolean("pak_decompile_lua", false),
            pakCustomEnabled = prefs.getBoolean("pak_custom_index", false),
            pakCustomMode = WorkspaceManager.readCustomMode(prefs),
            compileOptions = WorkspaceManager.readCompileOptions(prefs),
        )
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (isActive) {
                _uiState.update { it.copy(beijingTime = DeviceInfoProvider.formatBeijingTime()) }
                delay(1000L)
            }
        }
    }

    fun runSelfCheck() {
        viewModelScope.launch {
            _uiState.update { it.copy(isChecking = true) }
            val report = withContext(Dispatchers.IO) {
                DeviceInfoProvider.runOpenSelfCheck(getApplication())
            }
            _uiState.update { current ->
                current.copy(
                    checkReport = report,
                    isChecking = false,
                    storageGranted = report.storageGranted,
                    usingFallbackStorage = report.usingFallbackStorage,
                    workspaceRootPath = report.workspacePath,
                )
            }
        }
    }

    fun enterHome() {
        refreshStorageStatus()
        _uiState.update { it.copy(screen = AppScreen.HOME, showFilePicker = false) }
    }

    fun openSettings() {
        if (_uiState.value.isRunning) return
        _uiState.update { it.copy(screen = AppScreen.SETTINGS, showFilePicker = false) }
    }

    fun openTool(mode: ToolMode) {
        _uiState.update {
            it.copy(
                screen = AppScreen.TOOL,
                activeTool = mode,
                selectedFiles = emptySet(),
                availableFiles = emptyList(),
                logText = "",
                lastSuccess = null,
                progressFraction = 0f,
                progressStage = "",
                progressFile = "",
                elapsedSeconds = 0.0,
                workspaceNotice = null,
            )
        }
        // Perform all workspace directory IO off the main thread.
        viewModelScope.launch {
            val (resolved, notice, files) = withContext(Dispatchers.IO) {
                val ws = StorageHelper.resolveWorkspace(getApplication())
                val dirRes = WorkspaceManager.ensureWorkspaceDirectories(ws.rootDir)
                val listRes = WorkspaceManager.listInputFilesResult(ws.rootDir, mode, _uiState.value.luaSortOrder)
                Triple(
                    ws,
                    dirRes.exceptionOrNull()?.message ?: listRes.exceptionOrNull()?.message,
                    listRes.getOrDefault(emptyList()),
                )
            }
            _uiState.update {
                it.copy(
                    storageGranted = resolved.hasFullAccess,
                    usingFallbackStorage = resolved.isFallback,
                    workspaceRootPath = resolved.rootDir.absolutePath,
                    workspaceNotice = notice,
                    availableFiles = files,
                )
            }
        }
    }

    fun navigateBack() {
        val state = _uiState.value
        when {
            state.inspectedModuleName != null -> closeCorePreview()
            state.showFilePicker -> _uiState.update { it.copy(showFilePicker = false) }
            state.screen == AppScreen.TOOL && !state.isRunning -> _uiState.update { it.copy(screen = AppScreen.HOME) }
            state.screen == AppScreen.SETTINGS -> _uiState.update { it.copy(screen = AppScreen.HOME) }
        }
    }

    fun refreshStorageStatus() {
        viewModelScope.launch {
            val (resolved, notice) = withContext(Dispatchers.IO) {
                val ws = StorageHelper.resolveWorkspace(getApplication())
                val res = WorkspaceManager.ensureWorkspaceDirectories(ws.rootDir)
                ws to res.exceptionOrNull()?.message
            }
            _uiState.update { current ->
                current.copy(
                    storageGranted = resolved.hasFullAccess,
                    usingFallbackStorage = resolved.isFallback,
                    workspaceRootPath = resolved.rootDir.absolutePath,
                    workspaceNotice = notice,
                    checkReport = current.checkReport?.copy(
                        storageGranted = resolved.hasFullAccess,
                        usingFallbackStorage = resolved.isFallback,
                        workspacePath = resolved.rootDir.absolutePath,
                    ),
                )
            }
        }
    }

    fun reportStorageSettingsError(message: String) {
        _uiState.update { it.copy(workspaceNotice = message) }
    }

    fun setLanguage(code: String) {
        prefs.edit().putString("language_mode", code).apply()
        _uiState.update {
            it.copy(
                languageMode = code,
                strings = AppLocalization.stringsFor(code),
            )
        }
    }

    fun setLuaSortOrder(order: LuaSortOrder) {
        prefs.edit().putString("lua_sort_order", order.key).apply()
        _uiState.update { it.copy(luaSortOrder = order) }
        if (_uiState.value.screen == AppScreen.TOOL) {
            refreshInputFiles(_uiState.value.activeTool)
        }
    }

    fun setLuaDecompileTolerant(enabled: Boolean) {
        prefs.edit().putBoolean("lua_decompile_tolerant", enabled).apply()
        _uiState.update { it.copy(luaDecompileTolerant = enabled) }
    }

    fun setPakLuaOnly(enabled: Boolean) {
        prefs.edit().putBoolean("pak_lua_only", enabled).apply()
        _uiState.update { it.copy(pakLuaOnly = enabled) }
    }

    fun setPakDecompileLua(enabled: Boolean) {
        prefs.edit().putBoolean("pak_decompile_lua", enabled).apply()
        _uiState.update { it.copy(pakDecompileLua = enabled) }
    }

    fun setPakCustomEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("pak_custom_index", enabled).apply()
        _uiState.update { it.copy(pakCustomEnabled = enabled) }
    }

    fun setPakCustomMode(mode: PakCustomMode) {
        prefs.edit().putString("pak_custom_mode", mode.key).apply()
        _uiState.update { it.copy(pakCustomMode = mode) }
    }

    fun updateCompileOptions(transform: (LuaCompileOptions) -> LuaCompileOptions) {
        val updated = transform(_uiState.value.compileOptions)
        WorkspaceManager.writeCompileOptions(prefs, updated)
        _uiState.update { it.copy(compileOptions = updated) }
    }

    fun openFilePicker() {
        val state = _uiState.value
        viewModelScope.launch {
            val (rootDir, listResult) = withContext(Dispatchers.IO) {
                val ws = StorageHelper.resolveWorkspace(getApplication())
                WorkspaceManager.ensureWorkspaceDirectories(ws.rootDir)
                ws.rootDir to WorkspaceManager.listInputFilesResult(ws.rootDir, state.activeTool, state.luaSortOrder)
            }
            val validFiles = listResult.getOrDefault(emptyList())
            val validPathSet = validFiles.map { it.file.absolutePath }.toSet()
            _uiState.update {
                it.copy(
                    workspaceRootPath = rootDir.absolutePath,
                    availableFiles = validFiles,
                    selectedFiles = it.selectedFiles.intersect(validPathSet),
                    workspaceNotice = listResult.exceptionOrNull()?.message,
                    showFilePicker = true,
                )
            }
        }
    }

    fun dismissFilePicker() {
        _uiState.update { it.copy(showFilePicker = false) }
    }

    fun confirmSelectedFiles(paths: Set<String>) {
        _uiState.update { it.copy(selectedFiles = paths, showFilePicker = false) }
    }

    private fun refreshInputFiles(mode: ToolMode) {
        val sort = _uiState.value.luaSortOrder
        viewModelScope.launch {
            val listRes = withContext(Dispatchers.IO) {
                val ws = StorageHelper.resolveWorkspace(getApplication())
                WorkspaceManager.listInputFilesResult(ws.rootDir, mode, sort)
            }
            _uiState.update {
                it.copy(
                    availableFiles = listRes.getOrDefault(emptyList()),
                    workspaceNotice = listRes.exceptionOrNull()?.message,
                )
            }
        }
    }

    fun cancelActiveTask() {
        activeTaskJob?.cancel()
        activeTaskJob = null
        _uiState.update {
            it.copy(
                isRunning = false,
                progressStage = it.strings.cancel,
                lastSuccess = false,
                logText = if (it.logText.isBlank()) "[CANCELLED]" else "${it.logText}\n[CANCELLED]",
            )
        }
    }

    fun runActiveTool() {
        val state = _uiState.value
        if (state.isRunning) return

        activeTaskJob?.cancel()
        activeTaskJob = viewModelScope.launch {
            try {
                val (rootDir, selected) = withContext(Dispatchers.IO) {
                    val ws = StorageHelper.resolveWorkspace(getApplication())
                    WorkspaceManager.ensureWorkspaceDirectories(ws.rootDir)
                    val existing = state.selectedFiles.map(::File).filter { it.isFile && it.canRead() }
                    ws.rootDir to existing
                }

                val allowEmptyForCustomEdited = state.activeTool == ToolMode.PAK_REPACK &&
                    state.pakCustomEnabled && state.pakCustomMode == PakCustomMode.EDITED
                if (selected.isEmpty() && !allowEmptyForCustomEdited) {
                    _uiState.update {
                        it.copy(
                            workspaceRootPath = rootDir.absolutePath,
                            lastSuccess = false,
                            logText = state.strings.noFilesFound + "\n" + WorkspaceManager.subDir(rootDir, state.activeTool.inputFolder).absolutePath,
                        )
                    }
                    return@launch
                }

                _uiState.update {
                    it.copy(
                        isRunning = true,
                        workspaceRootPath = rootDir.absolutePath,
                        progressFraction = 0f,
                        progressStage = state.strings.running,
                        progressFile = "",
                        elapsedSeconds = 0.0,
                        logText = "",
                        lastSuccess = null,
                    )
                }

                // Every tool execution routes directly through RJToolBridge.
                val flow = when (state.activeTool) {
                    ToolMode.PAK_UNPACK -> RJToolBridge.unpackPakFlow(
                        files = selected,
                        outputDir = WorkspaceManager.subDir(rootDir, ToolMode.PAK_UNPACK.outputFolder),
                        options = PakUnpackOptions(
                            luaOnly = state.pakLuaOnly,
                            decompileLua = state.pakDecompileLua,
                            tolerant = state.luaDecompileTolerant,
                        ),
                    )
                    ToolMode.PAK_REPACK -> {
                        val mode = if (state.pakCustomEnabled) state.pakCustomMode else PakCustomMode.EDITED
                        val csvFile = if (mode == PakCustomMode.INDEX) {
                            val csvRes = withContext(Dispatchers.IO) {
                                WorkspaceManager.ensureIndexCsv(getApplication(), rootDir)
                            }
                            if (csvRes.isFailure) {
                                RJToolBridge.emptyErrorFlow("Failed to prepare index.csv: ${csvRes.exceptionOrNull()?.message}")
                                    .collect { applyProgress(it) }
                                return@launch
                            }
                            csvRes.getOrNull()
                        } else {
                            null
                        }
                        RJToolBridge.repackPakFlow(
                            originalPaks = selected,
                            editedDir = WorkspaceManager.subDir(rootDir, "EDITTED"),
                            outputDir = WorkspaceManager.subDir(rootDir, ToolMode.PAK_REPACK.outputFolder),
                            indexCsvFile = csvFile,
                            mode = mode,
                        )
                    }
                    ToolMode.LUA_DECOMPILE -> RJToolBridge.decompileLuaFlow(
                        files = selected,
                        outputDir = WorkspaceManager.subDir(rootDir, ToolMode.LUA_DECOMPILE.outputFolder),
                        tolerant = state.luaDecompileTolerant,
                    )
                    ToolMode.LUA_COMPILE -> RJToolBridge.compileLuaFlow(
                        files = selected,
                        outputDir = WorkspaceManager.subDir(rootDir, ToolMode.LUA_COMPILE.outputFolder),
                        options = state.compileOptions,
                    )
                }

                flow.collect { progress -> applyProgress(progress) }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isRunning = false,
                        progressStage = "Error",
                        lastSuccess = false,
                        logText = "[ERROR] ${e.message ?: e.javaClass.simpleName}",
                    )
                }
            }
        }
    }

    private fun applyProgress(progress: TaskProgress) {
        _uiState.update { state ->
            val result = progress.result
            val updatedLog = when {
                result != null -> buildString {
                    append(result.message)
                    if (result.log.isNotBlank()) {
                        append("\n\n")
                        append(result.log)
                    }
                }
                !progress.logLine.isNullOrBlank() -> if (state.logText.isBlank()) progress.logLine else "${state.logText}\n${progress.logLine}"
                else -> state.logText
            }
            state.copy(
                isRunning = result == null,
                progressFraction = progress.fraction,
                progressStage = progress.stage,
                progressFile = progress.fileName,
                elapsedSeconds = progress.elapsedSeconds,
                logText = updatedLog,
                lastSuccess = result?.ok ?: state.lastSuccess,
            )
        }
    }

    fun clearLog() {
        _uiState.update { it.copy(logText = "", lastSuccess = null, progressFraction = 0f, progressStage = "") }
    }

    fun inspectCoreModule(name: String) {
        if (name !in allowedAssetNames) return
        viewModelScope.launch {
            val content = withContext(Dispatchers.IO) {
                runCatching {
                    getApplication<Application>().assets.open("chaquopy/$name").bufferedReader(Charsets.UTF_8).use { reader ->
                        val buf = CharArray(128 * 1024)
                        val count = reader.read(buf)
                        if (count <= 0) "" else String(buf, 0, count)
                    }
                }.getOrElse { "Unable to read chaquopy/$name: ${it.message}" }
            }
            _uiState.update {
                it.copy(
                    inspectedModuleName = name,
                    inspectedModuleContent = content,
                )
            }
        }
    }

    fun closeCorePreview() {
        _uiState.update { it.copy(inspectedModuleName = null, inspectedModuleContent = null) }
    }
}
