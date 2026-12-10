package eus.julen.nootbook.data.repository

import eus.julen.nootbook.data.local.dao.LibroDao
import eus.julen.nootbook.data.local.entity.Libro
import kotlinx.coroutines.flow.Flow

class LibroRepository(
    private val libroDao: LibroDao
) {

    fun obtenerTodos(): Flow<List<Libro>> {
        return libroDao.obtenerTodos()
    }

    suspend fun obtenerPorId(id: Int): Libro? {
        return libroDao.obtenerPorId(id)
    }

    fun obtenerPorEstado(estado: String): Flow<List<Libro>> {
        return libroDao.obtenerPorEstado(estado)
    }

    suspend fun insertarLibro(libro: Libro): Long {
        return libroDao.insertar(libro)
    }

    suspend fun actualizarLibro(libro: Libro) {
        libroDao.actualizar(libro)
    }

    suspend fun eliminarLibro(libro: Libro) {
        libroDao.eliminar(libro)
    }
}