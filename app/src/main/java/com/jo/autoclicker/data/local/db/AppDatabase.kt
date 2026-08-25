package com.jo.autoclicker.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.jo.autoclicker.data.local.db.dao.ClickTargetDao
import com.jo.autoclicker.data.local.db.dao.ProfileDao
import com.jo.autoclicker.data.local.db.dao.SwipeTargetDao
import com.jo.autoclicker.data.local.db.dao.VolumeLockConfigDao
import com.jo.autoclicker.data.local.db.entity.ClickTargetEntity
import com.jo.autoclicker.data.local.db.entity.ProfileEntity
import com.jo.autoclicker.data.local.db.entity.SwipeTargetEntity
import com.jo.autoclicker.data.local.db.entity.VolumeLockConfigEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ProfileEntity::class,
        ClickTargetEntity::class,
        SwipeTargetEntity::class,
        VolumeLockConfigEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun profileDao(): ProfileDao
    abstract fun clickTargetDao(): ClickTargetDao
    abstract fun swipeTargetDao(): SwipeTargetDao
    abstract fun volumeLockConfigDao(): VolumeLockConfigDao

    companion object {
        private const val DATABASE_NAME = "autoclicker_db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    .addCallback(DatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateDatabase(database)
                    }
                }
            }

            private suspend fun populateDatabase(db: AppDatabase) {
                // Insert a default profile
                val defaultProfileId = db.profileDao().insertProfile(
                    ProfileEntity(
                        name = "Default Profile",
                        mode = "SINGLE",
                        clickDelayMs = 1000L,
                        swipeDelayMs = 1000L,
                        swipeDurationMs = 500L,
                        stopMode = "INDEFINITE",
                        isActive = true
                    )
                )

                // Insert a default target for the default profile
                db.clickTargetDao().insertClickTarget(
                    ClickTargetEntity(
                        profileId = defaultProfileId,
                        x = 500f,
                        y = 1000f,
                        delayMs = 0L,
                        label = "Tap 1",
                        orderIndex = 0
                    )
                )

                // Insert default volume lock configs for each stream type
                val streams = listOf("MUSIC", "VOICE_CALL", "RING", "ALARM", "NOTIFICATION", "SYSTEM")
                val configs = streams.map { stream ->
                    VolumeLockConfigEntity(
                        streamType = stream,
                        targetVolume = 0,
                        isLocked = false,
                        isEnabled = true
                    )
                }
                db.volumeLockConfigDao().insertVolumeLockConfigs(configs)
            }
        }
    }
}
