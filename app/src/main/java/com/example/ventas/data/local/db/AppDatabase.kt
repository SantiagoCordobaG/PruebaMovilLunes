package com.example.ventas.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.ventas.data.local.dao.OrdenServiceDao
import com.example.ventas.data.local.entity.ExamenEntity
import com.example.ventas.data.local.entity.OrdenServiceEntity
import com.example.ventas.data.local.entity.ParametroResultadoEntity

@Database(
    entities = [OrdenServiceEntity::class, ExamenEntity::class, ParametroResultadoEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun ordenServiceDao(): OrdenServiceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ventas_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
