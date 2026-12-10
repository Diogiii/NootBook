package eus.julen.nootbook.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import eus.julen.nootbook.data.local.entity.Libro
import eus.julen.nootbook.data.local.relation.LibroConLecturas
import kotlinx.coroutines.flow.Flow

@Dao
interface LibroDao {

    @Query("SELECT * FROM libros ORDER BY creadoEn DESC")
    fun obtenerTodos(): Flow<List<Libro>>

    @Query("SELECT * FROM libros WHERE id = :id")
    suspend fun obtenerPorId(id: Int): Libro?

    @Transaction
    @Query("SELECT * FROM libros ORDER BY creadoEn DESC")
    fun obtenerTodosConLecturas(): Flow<List<LibroConLecturas>>

    @Transaction
    @Query("SELECT * FROM libros WHERE id = :id")
    suspend fun obtenerConLecturasPorId(id: Int): LibroConLecturas?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(libro: Libro): Long

    @Update
    suspend fun actualizar(libro: Libro)

    @Delete
    suspend fun eliminar(libro: Libro)
}
