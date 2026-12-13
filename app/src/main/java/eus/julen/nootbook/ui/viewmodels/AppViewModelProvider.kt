package eus.julen.nootbook.ui.viewmodels

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import eus.julen.nootbook.NootBookApplication
import eus.julen.nootbook.data.NootBookDatabase
import eus.julen.nootbook.data.repository.NotaActions

object AppViewModelProvider {
    val Factory: ViewModelProvider.Factory = viewModelFactory {

        // HomeViewModel
        initializer {
            val app = NootBookApplication()
            val notaRepository = NootBookDatabase.getNotaRepository(app)

            HomeViewModel(
                libroRepository = NootBookDatabase.getLibroRepository(app),
                lecturaRepository = NootBookDatabase.getLecturaRepository(app),
                sesionRepository = NootBookDatabase.getSesionRepository(app),
                notaRepository = notaRepository,
                notaActions = NotaActions(notaRepository)
            )
        }

        // BibliotecaViewModel
        initializer {
            val app = NootBookApplication()
            BibliotecaViewModel(
                savedStateHandle = createSavedStateHandle(),
                libroRepository = NootBookDatabase.getLibroRepository(app)
            )
        }

        // NotasViewModel
        initializer {
            val app = NootBookApplication()
            val notaRepository = NootBookDatabase.getNotaRepository(app)

            NotasViewModel(
                notaRepository = notaRepository,
                libroRepository = NootBookDatabase.getLibroRepository(app),
                notaActions = NotaActions(notaRepository)
            )
        }

        // AddEditLibroViewModel
        initializer {
            val app = NootBookApplication()
            AddEditLibroViewModel(
                savedStateHandle = createSavedStateHandle(),
                libroRepository = NootBookDatabase.getLibroRepository(app),
                lecturaRepository = NootBookDatabase.getLecturaRepository(app)
            )
        }

        // AddEditNotaViewModel
        initializer {
            val app = NootBookApplication()
            AddEditNotaViewModel(
                savedStateHandle = createSavedStateHandle(),
                notaRepository = NootBookDatabase.getNotaRepository(app),
                libroRepository = NootBookDatabase.getLibroRepository(app)
            )
        }

        // PerfilViewModel
        initializer {
            val app = NootBookApplication()
            PerfilViewModel(
                libroRepository = NootBookDatabase.getLibroRepository(app),
                notaRepository = NootBookDatabase.getNotaRepository(app),
                sesionRepository = NootBookDatabase.getSesionRepository(app)
            )
        }

        // FichaLibroViewModel
        initializer {
            val app = NootBookApplication()
            val notaRepository = NootBookDatabase.getNotaRepository(app)

            FichaLibroViewModel(
                savedStateHandle = createSavedStateHandle(),
                libroRepository = NootBookDatabase.getLibroRepository(app),
                lecturaRepository = NootBookDatabase.getLecturaRepository(app),
                sesionRepository = NootBookDatabase.getSesionRepository(app),
                notaRepository = notaRepository,
                notaActions = NotaActions(notaRepository)
            )
        }
    }
}

fun CreationExtras.NootBookApplication(): NootBookApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as NootBookApplication)
