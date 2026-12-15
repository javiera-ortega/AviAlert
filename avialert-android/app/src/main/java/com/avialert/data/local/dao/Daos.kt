package com.avialert.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.avialert.data.local.entity.AlertaEntity
import com.avialert.data.local.entity.GalponEntity
import com.avialert.data.local.entity.MedicionEntity
import com.avialert.data.local.entity.RolEntity
import com.avialert.data.local.entity.UsuarioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {
    @Query("SELECT * FROM usuarios ORDER BY nombre ASC")
    fun observarTodos(): Flow<List<UsuarioEntity>>

    @Query("SELECT * FROM usuarios WHERE id = :id")
    suspend fun obtenerPorId(id: Long): UsuarioEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(usuario: UsuarioEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarTodos(usuarios: List<UsuarioEntity>)

    /** Quita de la cache los usuarios que ya no existen en el microservicio. */
    @Query("DELETE FROM usuarios WHERE id NOT IN (:ids)")
    suspend fun eliminarExcepto(ids: List<Long>)

    @Query("DELETE FROM usuarios WHERE id = :id")
    suspend fun eliminar(id: Long)
}

@Dao
interface RolDao {
    @Query("SELECT * FROM roles ORDER BY id ASC")
    fun observarTodos(): Flow<List<RolEntity>>

    @Query("SELECT * FROM roles WHERE id = :id")
    suspend fun obtenerPorId(id: Long): RolEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(rol: RolEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarTodos(roles: List<RolEntity>)

    @Query("DELETE FROM roles WHERE id NOT IN (:ids)")
    suspend fun eliminarExcepto(ids: List<Long>)

    @Query("DELETE FROM roles WHERE id = :id")
    suspend fun eliminar(id: Long)
}

@Dao
interface GalponDao {
    @Query("SELECT * FROM galpones ORDER BY nombre ASC")
    fun observarTodos(): Flow<List<GalponEntity>>

    @Query("SELECT * FROM galpones WHERE id = :id")
    fun observarPorId(id: Long): Flow<GalponEntity?>

    @Query("SELECT * FROM galpones WHERE id = :id")
    suspend fun obtenerPorId(id: Long): GalponEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(galpon: GalponEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarTodos(galpones: List<GalponEntity>)

    /** Quita de la cache los galpones que ya no existen en el microservicio. */
    @Query("DELETE FROM galpones WHERE id NOT IN (:ids)")
    suspend fun eliminarExcepto(ids: List<Long>)

    @Query("DELETE FROM galpones WHERE id = :id")
    suspend fun eliminar(id: Long)
}

@Dao
interface MedicionDao {
    @Query("SELECT * FROM mediciones WHERE galponId = :galponId ORDER BY fechaHora DESC")
    fun observarPorGalpon(galponId: Long): Flow<List<MedicionEntity>>

    @Query("SELECT * FROM mediciones WHERE galponId = :galponId ORDER BY fechaHora DESC")
    suspend fun obtenerPorGalpon(galponId: Long): List<MedicionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarTodas(mediciones: List<MedicionEntity>)

    @Query("DELETE FROM mediciones WHERE galponId = :galponId")
    suspend fun eliminarPorGalpon(galponId: Long)
}

@Dao
interface AlertaDao {
    @Query("SELECT * FROM alertas WHERE atendida = 0 ORDER BY fechaHora DESC")
    fun observarActivas(): Flow<List<AlertaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarTodas(alertas: List<AlertaEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(alerta: AlertaEntity)

    /** Quita de la cache las alertas que ya no estan activas en el microservicio. */
    @Query("DELETE FROM alertas WHERE id NOT IN (:ids)")
    suspend fun eliminarExcepto(ids: List<Long>)

    @Query("DELETE FROM alertas WHERE galponId = :galponId")
    suspend fun eliminarPorGalpon(galponId: Long)
}
