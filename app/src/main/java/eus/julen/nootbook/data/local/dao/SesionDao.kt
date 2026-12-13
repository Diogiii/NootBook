package eus.julen.nootbook.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import eus.julen.nootbook.data.local.entity.Sesion
import kotlinx.coroutines.flow.Flow

@Dao
interface SesionDao {

    @Query("SELECT * FROM sesiones WHERE lecturaId = :lecturaId ORDER BY fecha DESC")
    fun obtenerPorLectura(lecturaId: Int): Flow<List<Sesion>>

    @Query("SELECT * FROM sesiones ORDER BY fecha DESC")
    fun obtenerTodas(): Flow<List<Sesion>>

    @Query("SELECT fecha FROM sesiones ORDER BY fecha DESC")
    fun obtenerTodasLasFechas(): Flow<List<Long>>

    @Query("SELECT * FROM sesiones WHERE id = :id")
    suspend fun obtenerPorId(id: Int): Sesion?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(sesion: Sesion): Long

    @Update
    suspend fun actualizar(sesion: Sesion)

    @Delete
    suspend fun eliminar(sesion: Sesion)
}
