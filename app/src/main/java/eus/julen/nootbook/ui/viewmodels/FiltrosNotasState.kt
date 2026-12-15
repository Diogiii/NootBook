package eus.julen.nootbook.ui.viewmodels

enum class TipoNotaOption(val label: String) {
    RESUMEN("Resumen"),
    PENSAMIENTO("Pensamiento"),
    CITA("Cita"),
    PREGUNTA("Pregunta")
}

enum class FechaEscrituraOption(val label: String) {
    ESTA_SEMANA("Esta semana"),
    ESTE_MES("Este mes"),
    ESTE_ANO("Este año"),
    PERSONALIZADO("Personalizado")
}

enum class VecesLeidaOption(val label: String) {
    NUNCA("Nunca leídas"),
    UNA_O_MAS("1 o más"),
    TRES_O_MAS("3 o más")
}

enum class OrdenNotasOption(val label: String) {
    MAS_RECIENTES("Más recientes"),
    MAS_ANTIGUAS("Más antiguas"),
    MAS_LEIDAS("Más leídas"),
    MENOS_LEIDAS("Menos leídas"),
    LIBRO_Y_CAPITULO("Libro y capítulo")
}

data class FiltrosNotasState(
    val tiposSeleccionados: Set<TipoNotaOption> = emptySet(),
    val libroIdSeleccionado: Int? = null,
    val capituloSeleccionado: String? = null,
    val fechaSeleccionada: FechaEscrituraOption? = null,
    val vecesLeidaSeleccionada: VecesLeidaOption? = null,
    val soloFavoritas: Boolean = false,
    val ordenSeleccionado: OrdenNotasOption = OrdenNotasOption.MAS_RECIENTES
) {
    val tieneFiltrosAvanzadosActivos: Boolean
        get() = tiposSeleccionados.isNotEmpty() ||
                libroIdSeleccionado != null ||
                !capituloSeleccionado.isNullOrBlank() ||
                fechaSeleccionada != null ||
                vecesLeidaSeleccionada != null

    val totalFiltrosActivos: Int
        get() {
            var count = 0
            count += tiposSeleccionados.size
            if (libroIdSeleccionado != null) count++
            if (!capituloSeleccionado.isNullOrBlank()) count++
            if (fechaSeleccionada != null) count++
            if (vecesLeidaSeleccionada != null) count++
            if (soloFavoritas) count++
            return count
        }
}
