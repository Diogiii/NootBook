package eus.julen.nootbook.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import eus.julen.nootbook.data.local.entity.Nota
import eus.julen.nootbook.data.local.relation.NotaConLibro
import kotlinx.coroutines.flow.Flow

@Dao
interface NotaDao {

    @Query("SELECT * FROM notas ORDER BY creadoEn DESC")
    fun obtenerTodas(): Flow<List<Nota>>

    @Query("SELECT * FROM notas WHERE id = :id")
    suspend fun obtenerPorId(id: Int): Nota?

    @Transaction
    @Query("SELECT * FROM notas ORDER BY creadoEn DESC")
    fun obtenerTodasConLibro(): Flow<List<NotaConLibro>>

    @Query("SELECT * FROM notas WHERE libroId = :libroId ORDER BY creadoEn DESC")
    fun obtenerPorLibro(libroId: Int): Flow<List<Nota>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(nota: Nota): Long

    @Update
    suspend fun actualizar(nota: Nota)

    @Delete
    suspend fun eliminar(nota: Nota)
}