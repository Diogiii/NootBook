package eus.julen.nootbook.data.repository

import eus.julen.nootbook.data.local.dao.LibroDao
import eus.julen.nootbook.data.local.entity.Libro
import eus.julen.nootbook.data.local.relation.LibroConLecturas
import kotlinx.coroutines.flow.Flow

class LibroRepository(
    private val libroDao: LibroDao
) {

    fun obtenerTodos(): Flow<List<Libro>> {
        return libroDao.obtenerTodos()
    }

    fun obtenerTodosConLecturas(): Flow<List<LibroConLecturas>> {
        return libroDao.obtenerTodosConLecturas()
    }

    suspend fun obtenerConLecturasPorId(id: Int): LibroConLecturas? {
        return libroDao.obtenerConLecturasPorId(id)
    }

    suspend fun obtenerPorId(id: Int): Libro? {
        return libroDao.obtenerPorId(id)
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
