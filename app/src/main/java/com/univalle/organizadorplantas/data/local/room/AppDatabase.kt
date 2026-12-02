package com.univalle.organizadorplantas.data.local.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [PlantaEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun plantaDao(): PlantaDao

    companion object {
        // Volatile asegura que los cambios a la variable INSTANCE sean visibles inmediatamente a otros hilos
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE plantas ADD COLUMN ultimoRiego TEXT")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            // Devuelve la instancia si ya existe, o crea una nueva si es nula en un bloque sincronizado
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "organizador_plantas_db"
                )
                .addMigrations(MIGRATION_1_2)
                .build().also { INSTANCE = it }
            }
        }
    }
}
