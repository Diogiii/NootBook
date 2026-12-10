package eus.julen.nootbook.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "libros")
data class Libro(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val titulo: String,
    val autor: String? = null,
    val genero: String? = null,
    val idioma: String? = null,
    val paginas: Int? = null,
    val totalCapitulos: Int? = null,
    val totalPaginas: Int? = null,
    val sinopsis: String? = null,
    val portadaUri: String? = null,

    // Modo de seguimiento preferido: "PAGINAS" o "CAPITULOS"
    val tipoProgreso: String = "PAGINAS",

    // Estado y progreso de lectura
    val estado: String = "PENDIENTE",
    val enBusca: Boolean = false,
    val capituloActual: Int = 0,
    val paginaActual: Int = 0,
    val lecturasCount: Int = 0,

    // Valoración y opinión personal
    val valoracion: Int? = null,
    val resena: String? = null,
    val favorito: Boolean = false,

    // Fechas en milisegundos UTC
    val fechaInicio: Long? = null,
    val fechaFin: Long? = null,
    val ultimaLectura: Long? = null,
    val creadoEn: Long = System.currentTimeMillis()
)