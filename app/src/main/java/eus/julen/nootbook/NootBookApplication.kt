package eus.julen.nootbook

import android.app.Application
import eus.julen.nootbook.data.NootBookDatabase
import eus.julen.nootbook.data.repository.LibroRepository
import eus.julen.nootbook.data.repository.NotaRepository

class NootBookApplication : Application() {

    // Instancia única de la base de datos
    private val database by lazy { NootBookDatabase.getDatabase(this) }

    // Repositorios accesibles desde cualquier parte de la app
    val libroRepository by lazy { LibroRepository(database.libroDao()) }
    val notaRepository by lazy { NotaRepository(database.notaDao()) }
}
