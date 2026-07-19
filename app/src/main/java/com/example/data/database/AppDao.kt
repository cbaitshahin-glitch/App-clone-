package com.example.data.database

import androidx.room.*
import com.example.domain.model.FavoriteApp
import com.example.domain.model.RecentActivity
import com.example.domain.model.SandboxWebConfig
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    // --- FAVORITES ---
    @Query("SELECT * FROM favorites")
    fun getAllFavorites(): Flow<List<FavoriteApp>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteApp)

    @Query("DELETE FROM favorites WHERE packageName = :packageName")
    suspend fun deleteFavorite(packageName: String)

    @Query("UPDATE favorites SET isPinned = :isPinned WHERE packageName = :packageName")
    suspend fun updatePinnedStatus(packageName: String, isPinned: Boolean)

    // --- RECENT ACTIVITIES ---
    @Query("SELECT * FROM recent_activities ORDER BY timestamp DESC LIMIT 30")
    fun getRecentActivities(): Flow<List<RecentActivity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecentActivity(activity: RecentActivity)

    @Query("DELETE FROM recent_activities")
    suspend fun clearAllRecentActivities()

    // --- SANDBOX CONFIGS ---
    @Query("SELECT * FROM sandbox_configs ORDER BY id ASC")
    fun getAllSandboxConfigs(): Flow<List<SandboxWebConfig>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSandboxConfig(config: SandboxWebConfig)

    @Delete
    suspend fun deleteSandboxConfig(config: SandboxWebConfig)

    @Transaction
    suspend fun insertDefaultSandboxConfigs(configs: List<SandboxWebConfig>) {
        configs.forEach { insertSandboxConfig(it) }
    }
}
