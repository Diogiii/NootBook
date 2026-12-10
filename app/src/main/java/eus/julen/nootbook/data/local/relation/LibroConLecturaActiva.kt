package eus.julen.nootbook.data.local.relation

import eus.julen.nootbook.data.local.entity.Lectura
import eus.julen.nootbook.data.local.entity.Libro

data class LibroConLecturaActiva(
    val libro: Libro,
    val lecturaActiva: Lectura?,
    val totalLecturasCompletadas: Int = 0
)
