package eus.julen.nootbook.data.repository

import eus.julen.nootbook.data.local.dao.LecturaDao
import eus.julen.nootbook.data.local.entity.Lectura
import eus.julen.nootbook.data.local.entity.ReadingStatus
import kotlinx.coroutines.flow.Flow

class LecturaRepository(
    private val lecturaDao: LecturaDao
) {
    fun obtenerPorLibro(libroId: Int): Flow<List<Lectura>> {
        return lecturaDao.obtenerPorLibro(libroId)
    }

    suspend fun obtenerUltimaLectura(libroId: Int): Lectura? {
        return lecturaDao.obtenerUltimaLectura(libroId)
    }

    fun obtenerPorEstado(estado: ReadingStatus): Flow<List<Lectura>> {
        return lecturaDao.obtenerPorEstado(estado)
    }

    suspend fun obtenerPorId(id: Int): Lectura? {
        return lecturaDao.obtenerPorId(id)
    }

    suspend fun insertarLectura(lectura: Lectura): Long {
        return lecturaDao.insertar(lectura)
    }

    suspend fun actualizarLectura(lectura: Lectura) {
        lecturaDao.actualizar(lectura)
    }

    suspend fun eliminarLectura(lectura: Lectura) {
        lecturaDao.eliminar(lectura)
    }
}
