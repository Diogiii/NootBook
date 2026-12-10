package eus.julen.nootbook.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "notas",
    foreignKeys = [
        ForeignKey(
            entity = Libro::class,
            parentColumns = ["id"],
            childColumns = ["libroId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Lectura::class,
            parentColumns = ["id"],
            childColumns = ["lecturaId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = Sesion::class,
            parentColumns = ["id"],
            childColumns = ["sesionId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["libroId"]),
        Index(value = ["lecturaId"]),
        Index(value = ["sesionId"])
    ]
)
data class Nota(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    // Relación con el libro
    val libroId: Int,

    // Relaciones opcionales con lectura y sesión
    val lecturaId: Int? = null,
    val sesionId: Int? = null,

    // Contenido principal de la nota
    val contenido: String,

    // Etiqueta/Tipo (ej: "Resumen", "Reflexión", "Cita", etc.)
    val tipo: String? = "Resumen",

    // Capítulo donde guardas la nota (opcional)
    val capitulo: Int? = null,

    // Pagina donde guardas la nota (opcional)
    val pagina: Int? = null,

    // Contador de veces que has leído esta nota
    val lecturasCount: Int = 0,

    // Marcador de favorita
    val favorito: Boolean = false,

    // Fecha de creación en milisegundos UTC
    val creadoEn: Long = System.currentTimeMillis()
)
