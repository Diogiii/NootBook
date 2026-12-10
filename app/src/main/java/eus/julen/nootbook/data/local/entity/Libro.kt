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
    val isbn: String? = null,
    val editorial: String? = null,
    val anoPublicacion: Int? = null,
    val totalPaginas: Int? = null,
    val totalCapitulos: Int? = null,
    val sinopsis: String? = null,
    val portadaUri: String? = null,

    // Valoración y opinión personal
    val valoracion: Int? = null,
    val resena: String? = null,
    val favorito: Boolean = false,

    // Fechas en milisegundos UTC
    val creadoEn: Long = System.currentTimeMillis()
)
