package com.example.ui.viewmodel

import android.content.Context
import android.content.Intent
import android.content.pm.CrossProfileApps
import android.net.Uri
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.DualAppsApplication
import com.example.data.preferences.PreferenceStorage
import com.example.data.repository.AppRepository
import com.example.domain.model.AppItem
import com.example.domain.model.RecentActivity
import com.example.domain.model.SandboxWebConfig
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class SortingOption {
    ALPHABETICAL, SIZE, INSTALL_DATE, UPDATE_DATE
}

enum class FilterOption {
    ALL, USER, SYSTEM
}

class DualAppsViewModel(
    private val repository: AppRepository,
    private val preferenceStorage: PreferenceStorage
) : ViewModel() {

    // --- State Backing ---
    private val _rawInstalledApps = MutableStateFlow<List<AppItem>>(emptyList())
    val rawInstalledApps: StateFlow<List<AppItem>> = _rawInstalledApps.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sortBy = MutableStateFlow(SortingOption.ALPHABETICAL)
    val sortBy: StateFlow<SortingOption> = _sortBy.asStateFlow()

    private val _filterOption = MutableStateFlow(FilterOption.USER)
    val filterOption: StateFlow<FilterOption> = _filterOption.asStateFlow()

    private val _selectedApp = MutableStateFlow<AppItem?>(null)
    val selectedApp: StateFlow<AppItem?> = _selectedApp.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    // --- Database-derived Flows ---
    val sandboxConfigs: StateFlow<List<SandboxWebConfig>> = repository.getSandboxConfigs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentActivities: StateFlow<List<RecentActivity>> = repository.getRecentActivities()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Preferences Flows ---
    val themeMode = preferenceStorage.themeModeFlow.stateIn(viewModelScope, SharingStarted.Eagerly, "system")
    val dynamicColors = preferenceStorage.dynamicColorsFlow.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val animationsEnabled = preferenceStorage.animationsEnabledFlow.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val notificationsEnabled = preferenceStorage.notificationsEnabledFlow.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val appLanguage = preferenceStorage.appLanguageFlow.stateIn(viewModelScope, SharingStarted.Eagerly, "system")

    // --- Computed State (Search, Sort, Filter) ---
    val filteredInstalledApps: StateFlow<List<AppItem>> = combine(
        _rawInstalledApps,
        _searchQuery,
        _sortBy,
        _filterOption
    ) { apps, query, sort, filter ->
        var filtered = apps.filter {
            it.appName.contains(query, ignoreCase = true) || it.packageName.contains(query, ignoreCase = true)
        }

        filtered = when (filter) {
            FilterOption.ALL -> filtered
            FilterOption.USER -> filtered.filter { !it.isSystemApp }
            FilterOption.SYSTEM -> filtered.filter { it.isSystemApp }
        }

        when (sort) {
            SortingOption.ALPHABETICAL -> filtered.sortedBy { it.appName.lowercase() }
            SortingOption.SIZE -> filtered.sortedByDescending { it.apkSize }
            SortingOption.INSTALL_DATE -> filtered.sortedByDescending { it.installTime }
            SortingOption.UPDATE_DATE -> filtered.sortedByDescending { it.lastUpdateTime }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Statistics ---
    val totalStorageUsed: StateFlow<Long> = _rawInstalledApps.map { apps ->
        apps.sumOf { it.apkSize }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val favoritesCount: StateFlow<Int> = _rawInstalledApps.map { apps ->
        apps.count { it.isFavorite }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // --- Lifecycle / Refresh ---
    fun refreshInstalledApps(context: Context) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val list = repository.getInstalledApps(context)
                _rawInstalledApps.value = list
            } catch (e: Exception) {
                _toastMessage.emit("Failed to query applications: ${e.localizedMessage}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun setSelectedAppByPackage(packageName: String) {
        val app = _rawInstalledApps.value.find { it.packageName == packageName }
        _selectedApp.value = app
    }

    // --- Actions ---
    fun toggleFavorite(packageName: String, isCurrentlyFav: Boolean) {
        viewModelScope.launch {
            if (isCurrentlyFav) {
                repository.deleteFavorite(packageName)
                _rawInstalledApps.value = _rawInstalledApps.value.map {
                    if (it.packageName == packageName) it.copy(isFavorite = false, isPinned = false) else it
                }
            } else {
                repository.insertFavorite(packageName, isPinned = false)
                _rawInstalledApps.value = _rawInstalledApps.value.map {
                    if (it.packageName == packageName) it.copy(isFavorite = true) else it
                }
            }
            // Update selected app if opened
            if (_selectedApp.value?.packageName == packageName) {
                _selectedApp.value = _selectedApp.value?.copy(isFavorite = !isCurrentlyFav)
            }
        }
    }

    fun togglePinApp(packageName: String, isCurrentlyPinned: Boolean) {
        viewModelScope.launch {
            repository.updatePinnedStatus(packageName, !isCurrentlyPinned)
            _rawInstalledApps.value = _rawInstalledApps.value.map {
                if (it.packageName == packageName) it.copy(isPinned = !isCurrentlyPinned) else it
            }
            if (_selectedApp.value?.packageName == packageName) {
                _selectedApp.value = _selectedApp.value?.copy(isPinned = !isCurrentlyPinned)
            }
        }
    }

    fun launchOriginalInstance(context: Context, packageName: String, appName: String) {
        viewModelScope.launch {
            try {
                val intent = context.packageManager.getLaunchIntentForPackage(packageName)
                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                    repository.addRecentActivity(packageName, appName, "LAUNCH")
                    _toastMessage.emit("Launching original $appName...")
                } else {
                    _toastMessage.emit("App cannot be launched directly (no Launcher activity found).")
                }
            } catch (e: Exception) {
                _toastMessage.emit("Launch failed: ${e.localizedMessage}")
            }
        }
    }

    fun launchManagedInstance(context: Context, packageName: String, appName: String) {
        viewModelScope.launch {
            var launched = false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                try {
                    val crossProfileApps = context.getSystemService(Context.CROSS_PROFILE_APPS_SERVICE) as? CrossProfileApps
                    val targetUsers = crossProfileApps?.targetUserProfiles
                    if (!targetUsers.isNullOrEmpty()) {
                        val componentName = context.packageManager.getLaunchIntentForPackage(packageName)?.component
                        if (componentName != null) {
                            crossProfileApps.startMainActivity(componentName, targetUsers[0])
                            repository.addRecentActivity(packageName, appName, "LAUNCH_CLONE")
                            _toastMessage.emit("Launching Dual instance of $appName...")
                            launched = true
                        }
                    }
                } catch (e: Exception) {
                    // Fallback to manual explanation below
                }
            }
            if (!launched) {
                _toastMessage.emit("Managed user profiles not running. Configure Work Profile inside 'Managed Profiles' on Home.")
            }
        }
    }

    fun openAppInfo(context: Context, packageName: String) {
        try {
            val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            viewModelScope.launch { _toastMessage.emit("Could not open system App Info.") }
        }
    }

    fun clearRecentActivity() {
        viewModelScope.launch {
            repository.clearRecentActivities()
            _toastMessage.emit("Recent activity cleared.")
        }
    }

    // --- Preferences Mutators ---
    fun setThemeMode(mode: String) {
        viewModelScope.launch { preferenceStorage.setThemeMode(mode) }
    }

    fun setDynamicColors(enabled: Boolean) {
        viewModelScope.launch { preferenceStorage.setDynamicColors(enabled) }
    }

    fun setAnimationsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferenceStorage.setAnimationsEnabled(enabled) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferenceStorage.setNotificationsEnabled(enabled) }
    }

    fun setAppLanguage(lang: String) {
        viewModelScope.launch { preferenceStorage.setAppLanguage(lang) }
    }

    // --- Search / Filters Mutators ---
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSortBy(option: SortingOption) {
        _sortBy.value = option
    }

    fun setFilterOption(option: FilterOption) {
        _filterOption.value = option
    }

    // --- Work Profile Metadata ---
    fun getWorkProfileStatus(context: Context): String {
        return repository.getWorkProfileStatus(context)
    }

    // --- Sandbox config custom additions ---
    fun addCustomSandbox(name: String, url: String) {
        viewModelScope.launch {
            if (name.isBlank() || url.isBlank()) return@launch
            var safeUrl = url.trim()
            if (!safeUrl.startsWith("http://") && !safeUrl.startsWith("https://")) {
                safeUrl = "https://$safeUrl"
            }
            repository.addSandboxConfig(
                SandboxWebConfig(
                    name = name,
                    url = safeUrl,
                    iconName = "globe",
                    isCustom = true
                )
            )
            _toastMessage.emit("Web Sandbox app '$name' created!")
        }
    }

    fun deleteSandbox(config: SandboxWebConfig) {
        viewModelScope.launch {
            repository.removeSandboxConfig(config)
            _toastMessage.emit("Web Sandbox app '${config.name}' removed.")
        }
    }

    // --- Backup & Restore ---
    fun backupFavorites(context: Context, onShareCsv: (String) -> Unit) {
        viewModelScope.launch {
            val csv = repository.exportFavoritesToCSV(context)
            onShareCsv(csv)
        }
    }

    fun restoreFavorites(csvContent: String) {
        viewModelScope.launch {
            try {
                val count = repository.importFavoritesFromCSV(csvContent)
                _toastMessage.emit("Successfully imported $count favorite configuration(s)!")
            } catch (e: Exception) {
                _toastMessage.emit("Failed to restore data. Check CSV format.")
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val app = DualAppsApplication.instance
                return DualAppsViewModel(app.repository, app.preferenceStorage) as T
            }
        }
    }
}
