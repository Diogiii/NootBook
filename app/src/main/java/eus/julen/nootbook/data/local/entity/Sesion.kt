package eus.julen.nootbook.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sesiones",
    foreignKeys = [
        ForeignKey(
            entity = Lectura::class,
            parentColumns = ["id"],
            childColumns = ["lecturaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["lecturaId"])]
)
data class Sesion(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val lecturaId: Int,
    val fecha: Long = System.currentTimeMillis(),
    val paginaInicial: Int? = null,
    val paginaFinal: Int? = null,
    val capituloInicial: Int? = null,
    val capituloFinal: Int? = null,
    val duracionMinutos: Int? = null
)
