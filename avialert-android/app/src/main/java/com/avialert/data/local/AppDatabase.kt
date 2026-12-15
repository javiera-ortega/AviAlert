package com.avialert.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.avialert.data.local.dao.AlertaDao
import com.avialert.data.local.dao.GalponDao
import com.avialert.data.local.dao.MedicionDao
import com.avialert.data.local.dao.RolDao
import com.avialert.data.local.dao.UsuarioDao
import com.avialert.data.local.entity.AlertaEntity
import com.avialert.data.local.entity.GalponEntity
import com.avialert.data.local.entity.MedicionEntity
import com.avialert.data.local.entity.RolEntity
import com.avialert.data.local.entity.UsuarioEntity

@Database(
    entities = [UsuarioEntity::class, RolEntity::class, GalponEntity::class, MedicionEntity::class, AlertaEntity::class],
    // v3: usuarios pasa a ser cache de ms-usuarios (sin contraseñas) y se agrega la tabla roles
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun rolDao(): RolDao
    abstract fun galponDao(): GalponDao
    abstract fun medicionDao(): MedicionDao
    abstract fun alertaDao(): AlertaDao
}
