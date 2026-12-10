package eus.julen.nootbook.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "lecturas",
    foreignKeys = [
        ForeignKey(
            entity = Libro::class,
            parentColumns = ["id"],
            childColumns = ["libroId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["libroId"])]
)
data class Lectura(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val libroId: Int,
    val estado: ReadingStatus = ReadingStatus.TO_READ,
    val tipoProgreso: TrackingMode = TrackingMode.PAGES,
    val paginaActual: Int? = 0,
    val capituloActual: Int? = 0,
    val fechaInicio: Long? = null,
    val fechaFin: Long? = null,
    val ultimaLectura: Long? = null
)
