package com.example.mycinemapetproject.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.mycinemapetproject.data.local.db.dao.ProfileDao
import com.example.mycinemapetproject.data.local.db.entity.CollectionEntity
import com.example.mycinemapetproject.data.local.db.entity.HistoryEntity
import com.example.mycinemapetproject.data.local.db.entity.MovieCollectionCrossRef
import com.example.mycinemapetproject.data.local.db.entity.MovieEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [MovieEntity::class, CollectionEntity::class, MovieCollectionCrossRef::class, HistoryEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE movies ADD COLUMN countryNames TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cinema_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                val dao = INSTANCE?.profileDao()
                                dao?.insertCollection(CollectionEntity(name = "Любимые", isDefault = true, type = "FAVORITES"))
                                dao?.insertCollection(CollectionEntity(name = "Хочу посмотреть", isDefault = true, type = "WATCH_LATER"))
                                dao?.insertCollection(CollectionEntity(name = "Просмотренные", isDefault = true, type = "WATCHED"))
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}