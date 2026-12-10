package eus.julen.nootbook.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import eus.julen.nootbook.data.local.entity.Lectura
import eus.julen.nootbook.data.local.entity.Libro

data class LibroConLecturas(
    @Embedded val libro: Libro,
    @Relation(
        parentColumn = "id",
        entityColumn = "libroId"
    )
    val lecturas: List<Lectura>
)
