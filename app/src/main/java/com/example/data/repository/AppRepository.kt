package com.example.data.repository

import android.app.admin.DevicePolicyManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.UserManager
import com.example.data.database.AppDao
import com.example.domain.model.AppItem
import com.example.domain.model.FavoriteApp
import com.example.domain.model.RecentActivity
import com.example.domain.model.SandboxWebConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import java.io.File

class AppRepository(private val appDao: AppDao) {

    /**
     * Retrieve all installed apps on the device, checking favorited status reactively.
     */
    suspend fun getInstalledApps(context: Context): List<AppItem> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val packages = pm.getInstalledPackages(PackageManager.GET_META_DATA)
        val favoritesList = appDao.getAllFavorites().firstOrNull() ?: emptyList()
        val favoritesMap = favoritesList.associateBy { it.packageName }

        packages.mapNotNull { pkg ->
            val appInfo = pkg.applicationInfo ?: return@mapNotNull null
            // Exclude our own application to keep the list clean
            if (pkg.packageName == context.packageName) return@mapNotNull null

            val appName = pm.getApplicationLabel(appInfo).toString()
            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val apkSize = try {
                File(appInfo.sourceDir).length()
            } catch (e: Exception) {
                0L
            }

            val fav = favoritesMap[pkg.packageName]

            AppItem(
                appName = appName,
                packageName = pkg.packageName,
                versionName = pkg.versionName ?: "1.0",
                versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) pkg.longVersionCode else pkg.versionCode.toLong(),
                isSystemApp = isSystem,
                installTime = pkg.firstInstallTime,
                lastUpdateTime = pkg.lastUpdateTime,
                apkSize = apkSize,
                isFavorite = fav != null,
                isPinned = fav?.isPinned == true
            )
        }
    }

    // --- FAVORITES ---
    fun getFavorites(): Flow<List<FavoriteApp>> = appDao.getAllFavorites()

    suspend fun insertFavorite(packageName: String, isPinned: Boolean = false) = withContext(Dispatchers.IO) {
        appDao.insertFavorite(FavoriteApp(packageName, isPinned))
    }

    suspend fun deleteFavorite(packageName: String) = withContext(Dispatchers.IO) {
        appDao.deleteFavorite(packageName)
    }

    suspend fun updatePinnedStatus(packageName: String, isPinned: Boolean) = withContext(Dispatchers.IO) {
        appDao.updatePinnedStatus(packageName, isPinned)
    }

    // --- RECENT ACTIVITIES ---
    fun getRecentActivities(): Flow<List<RecentActivity>> = appDao.getRecentActivities()

    suspend fun addRecentActivity(packageName: String, appName: String, actionType: String) = withContext(Dispatchers.IO) {
        appDao.insertRecentActivity(
            RecentActivity(
                packageName = packageName,
                appName = appName,
                actionType = actionType
            )
        )
    }

    suspend fun clearRecentActivities() = withContext(Dispatchers.IO) {
        appDao.clearAllRecentActivities()
    }

    // --- SANDBOX CONFIGS ---
    fun getSandboxConfigs(): Flow<List<SandboxWebConfig>> = appDao.getAllSandboxConfigs()

    suspend fun addSandboxConfig(config: SandboxWebConfig) = withContext(Dispatchers.IO) {
        appDao.insertSandboxConfig(config)
    }

    suspend fun removeSandboxConfig(config: SandboxWebConfig) = withContext(Dispatchers.IO) {
        appDao.deleteSandboxConfig(config)
    }

    // --- WORK PROFILE DETECTION ---
    fun getWorkProfileStatus(context: Context): String {
        return try {
            val userManager = context.getSystemService(Context.USER_SERVICE) as? UserManager
            if (userManager != null) {
                val profiles = userManager.userProfiles
                if (profiles.size > 1) {
                    "Enabled (${profiles.size} profiles)"
                } else {
                    "Disabled (Single profile)"
                }
            } else {
                "Unknown"
            }
        } catch (e: Exception) {
            "Unsupported"
        }
    }

    // --- BACKUP & RESTORE (CSV METADATA) ---
    suspend fun exportFavoritesToCSV(context: Context): String = withContext(Dispatchers.IO) {
        val favorites = appDao.getAllFavorites().firstOrNull() ?: emptyList()
        val builder = StringBuilder()
        builder.append("PackageName,IsPinned,Timestamp\n")
        favorites.forEach {
            builder.append("${it.packageName},${it.isPinned},${it.timestamp}\n")
        }
        builder.toString()
    }

    suspend fun importFavoritesFromCSV(csvContent: String): Int = withContext(Dispatchers.IO) {
        val lines = csvContent.split("\n")
        var importedCount = 0
        lines.forEachIndexed { index, line ->
            if (index == 0 || line.isBlank()) return@forEachIndexed
            val parts = line.split(",")
            if (parts.isNotEmpty()) {
                val packageName = parts[0].trim()
                if (packageName.isNotEmpty()) {
                    val isPinned = parts.getOrNull(1)?.trim()?.toBoolean() ?: false
                    appDao.insertFavorite(FavoriteApp(packageName, isPinned))
                    importedCount++
                }
            }
        }
        importedCount
    }
}
