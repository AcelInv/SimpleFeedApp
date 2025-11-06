package com.my.p5

import android.content.Context
import androidx.room.*
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [PostEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun postDao(): PostDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database" // nama file database
                )
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Insert dummy posts hanya sekali saat database pertama kali dibuat
                            CoroutineScope(Dispatchers.IO).launch {
                                getDatabase(context).postDao().apply {
                                    insert(
                                        PostEntity(
                                            username = "Herman",
                                            caption = "Liburan ke pantai 🌊",
                                            imageUri = "android.resource://com.my.p5/drawable/sample1"
                                        )
                                    )
                                    insert(
                                        PostEntity(
                                            username = "Yellow_Cat",
                                            caption = "Hari yang menyenangkan! ☀️",
                                            imageUri = "android.resource://com.my.p5/drawable/sample2"
                                        )
                                    )
                                }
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
