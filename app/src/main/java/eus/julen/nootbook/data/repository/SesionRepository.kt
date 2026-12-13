package eus.julen.nootbook.data.repository

import eus.julen.nootbook.data.local.dao.SesionDao
import eus.julen.nootbook.data.local.entity.Sesion
import kotlinx.coroutines.flow.Flow

class SesionRepository(
    private val sesionDao: SesionDao
) {
    fun obtenerPorLectura(lecturaId: Int): Flow<List<Sesion>> {
        return sesionDao.obtenerPorLectura(lecturaId)
    }

    fun obtenerTodas(): Flow<List<Sesion>> {
        return sesionDao.obtenerTodas()
    }

    fun obtenerTodasLasFechas(): Flow<List<Long>> {
        return sesionDao.obtenerTodasLasFechas()
    }

    suspend fun obtenerPorId(id: Int): Sesion? {
        return sesionDao.obtenerPorId(id)
    }

    suspend fun insertarSesion(sesion: Sesion): Long {
        return sesionDao.insertar(sesion)
    }

    suspend fun actualizarSesion(sesion: Sesion) {
        sesionDao.actualizar(sesion)
    }

    suspend fun eliminarSesion(sesion: Sesion) {
        sesionDao.eliminar(sesion)
    }
}
