package com.example.looprex.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.looprex.data.local.model.user.UserDao
import com.example.looprex.data.local.model.user.UserEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [UserEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        private const val DB_NAME = "looprex.db"

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DB_NAME
                )
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Precarga de datos
                            CoroutineScope(Dispatchers.IO).launch {
                                val dao = getInstance(context).userDao()

                                val seed = listOf(
                                    UserEntity(
                                        rut = "11111111-1",
                                        name = "Admin",
                                        lastName = "Looprex",
                                        email = "admin@looprex.cl",
                                        phone = "911111111",
                                        password = "Admin123!",
                                        idRole = 1,
                                        idState = 1
                                    ),
                                    UserEntity(
                                        rut = "22222222-2",
                                        name = "Usuario",
                                        lastName = "Demo",
                                        email = "user@looprex.cl",
                                        phone = "922222222",
                                        password = "User123!",
                                        idRole = 2,
                                        idState = 1
                                    )
                                )

                                if (dao.count() == 0) {
                                    seed.forEach { dao.insert(it) }
                                }
                            }
                        }
                    })
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}