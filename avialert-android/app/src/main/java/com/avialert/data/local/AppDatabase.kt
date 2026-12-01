package com.avialert.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.avialert.data.local.dao.AlertaDao
import com.avialert.data.local.dao.GalponDao
import com.avialert.data.local.dao.MedicionDao
import com.avialert.data.local.dao.UsuarioDao
import com.avialert.data.local.entity.AlertaEntity
import com.avialert.data.local.entity.GalponEntity
import com.avialert.data.local.entity.MedicionEntity
import com.avialert.data.local.entity.UsuarioEntity

@Database(
    entities = [UsuarioEntity::class, GalponEntity::class, MedicionEntity::class, AlertaEntity::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun galponDao(): GalponDao
    abstract fun medicionDao(): MedicionDao
    abstract fun alertaDao(): AlertaDao
}
