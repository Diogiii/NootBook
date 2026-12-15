package eus.julen.nootbook.ui.viewmodels

enum class EstadoOption(val state: String) {
    PENDIENTE("Pendiente"),
    LEYENDO("Leyendo"),
    TERMINADO("Terminado"),
    PAUSA("En Pausa"),
    ABANDONADO("Abandonado")
}

enum class ValoracionOption(val label: String) {
    SIN_VALORAR("Sin valorar"),
    TRES_O_MAS("3 o más"),
    CUATRO_O_MAS("4 o más"),
    CINCO("5")
}

enum class OrdenBibliotecaOption(val label: String) {
    TITULO("Título"),
    AUTOR("Autor"),
    ANADIDO("Añadido"),
    FECHA_LECTURA("Fecha de lectura"),
    VALORACION("Valoración"),
    PAGINAS("Páginas")
}

data class FiltroBibliotecaState(
    val busquedaQuery: String = "",
    val estadosSeleccionados: Set<EstadoOption> = emptySet(),
    val valoracionSeleccionada: Float? = null,
    val generosSeleccionados: Set<String> = emptySet(),
    val idiomasSeleccionados: Set<String> = emptySet(),
    val anosSeleccionados: Set<Int> = emptySet(),
    val soloConNotas: Boolean = false,
    val soloFavoritos: Boolean = false,
    val ordenSeleccionado: OrdenBibliotecaOption = OrdenBibliotecaOption.FECHA_LECTURA,
    val ordenAscendente: Boolean = false
) {
    val tieneFiltrosAvanzadosActivos: Boolean
        get() = valoracionSeleccionada != null ||
                generosSeleccionados.isNotEmpty() ||
                idiomasSeleccionados.isNotEmpty() ||
                anosSeleccionados.isNotEmpty() ||
                soloConNotas

    val totalFiltrosActivos: Int
        get() {
            var count = 0
            count += estadosSeleccionados.size
            if (valoracionSeleccionada != null) count++
            count += generosSeleccionados.size
            count += idiomasSeleccionados.size
            count += anosSeleccionados.size
            if (soloConNotas) count++
            if (soloFavoritos) count++
            return count
        }
}
