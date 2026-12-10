package eus.julen.nootbook.data.repository

import eus.julen.nootbook.data.local.entity.Nota

class NotaActions(
    private val notaRepository: NotaRepository
) {

    suspend fun incrementarLecturas(nota: Nota) {
        notaRepository.actualizarNota(
            nota.copy(
                lecturasCount = nota.lecturasCount + 1
            )
        )
    }

    suspend fun restablecerLecturas(nota: Nota) {
        notaRepository.actualizarNota(
            nota.copy(
                lecturasCount = 0
            )
        )
    }

    suspend fun alternarFavorito(nota: Nota) {
        notaRepository.actualizarNota(
            nota.copy(
                favorito = !nota.favorito
            )
        )
    }

    suspend fun borrarNota(notaId: Int) {
        val nota = notaRepository.obtenerPorId(notaId)

        if (nota != null) {
            notaRepository.eliminarNota(nota)
        }
    }
}