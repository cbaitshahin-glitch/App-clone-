package com.example.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Domain representation of an installed application.
 */
data class AppItem(
    val appName: String,
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    val isSystemApp: Boolean,
    val installTime: Long,
    val lastUpdateTime: Long,
    val apkSize: Long,
    val isFavorite: Boolean = false,
    val isPinned: Boolean = false
)

/**
 * Room Entity to track application favorites.
 */
@Entity(tableName = "favorites")
data class FavoriteApp(
    @PrimaryKey val packageName: String,
    val isPinned: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Room Entity to store recent actions done in the manager.
 */
@Entity(tableName = "recent_activities")
data class RecentActivity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val packageName: String,
    val appName: String,
    val actionType: String, // "LAUNCH", "VIEW_DETAILS", "BACKUP", "LAUNCH_CLONE"
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Room Entity to configure isolated dual web-app sessions.
 */
@Entity(tableName = "sandbox_configs")
data class SandboxWebConfig(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val url: String,
    val iconName: String, // e.g. "whatsapp", "telegram", "facebook", "twitter", "discord"
    val isCustom: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
