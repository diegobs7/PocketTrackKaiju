package com.example.pockettrackkaiju_tea.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Migraciones de la base de datos local. Cada cambio de esquema agrega una aquí. */
object Migraciones {

    /**
     * Versión 1 a 2: los usuarios pasaran al backend, asi que Room dejara de guardar
     * la tabla "usuarios". Productos y movimientos no cambian y conservaran sus datos.
     */

    val MIGRACION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("DROP TABLE IF EXISTS usuarios")
        }
    }
}