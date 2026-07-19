package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.domain.model.FavoriteApp
import com.example.domain.model.RecentActivity
import com.example.domain.model.SandboxWebConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [FavoriteApp::class, RecentActivity::class, SandboxWebConfig::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "dual_apps_manager_db"
                )
                .addCallback(AppDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDefaultSandboxConfigs(database.appDao())
                }
            }
        }

        suspend fun populateDefaultSandboxConfigs(appDao: AppDao) {
            val defaults = listOf(
                SandboxWebConfig(name = "WhatsApp Web", url = "https://web.whatsapp.com", iconName = "whatsapp"),
                SandboxWebConfig(name = "Telegram Web", url = "https://web.telegram.org", iconName = "telegram"),
                SandboxWebConfig(name = "Discord App", url = "https://discord.com/app", iconName = "discord"),
                SandboxWebConfig(name = "Messenger Web", url = "https://www.messenger.com", iconName = "messenger"),
                SandboxWebConfig(name = "Twitter / X", url = "https://mobile.x.com", iconName = "twitter"),
                SandboxWebConfig(name = "LinkedIn Web", url = "https://www.linkedin.com", iconName = "linkedin"),
                SandboxWebConfig(name = "Slack Web", url = "https://slack.com/signin", iconName = "slack")
            )
            appDao.insertDefaultSandboxConfigs(defaults)
        }
    }
}
