package eus.julen.nootbook.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import eus.julen.nootbook.data.local.entity.Lectura
import eus.julen.nootbook.data.local.entity.ReadingStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface LecturaDao {

    @Query("SELECT * FROM lecturas WHERE libroId = :libroId ORDER BY id DESC")
    fun obtenerPorLibro(libroId: Int): Flow<List<Lectura>>

    @Query("SELECT * FROM lecturas WHERE libroId = :libroId ORDER BY id DESC LIMIT 1")
    suspend fun obtenerUltimaLectura(libroId: Int): Lectura?

    @Query("SELECT * FROM lecturas WHERE estado = :estado ORDER BY ultimaLectura DESC")
    fun obtenerPorEstado(estado: ReadingStatus): Flow<List<Lectura>>

    @Query("SELECT * FROM lecturas WHERE id = :id")
    suspend fun obtenerPorId(id: Int): Lectura?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(lectura: Lectura): Long

    @Update
    suspend fun actualizar(lectura: Lectura)

    @Delete
    suspend fun eliminar(lectura: Lectura)
}
