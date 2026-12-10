package eus.julen.nootbook.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import eus.julen.nootbook.data.local.entity.Libro
import eus.julen.nootbook.data.local.entity.Nota

data class NotaConLibro(
    @Embedded val nota: Nota,
    @Relation(
        parentColumn = "libroId",
        entityColumn = "id"
    )
    val libro: Libro
)