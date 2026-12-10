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
            val notaRepository = NootBookDatabase.getNotaRepository(NootBookApplication())

            HomeViewModel(
                libroRepository = NootBookDatabase.getLibroRepository(NootBookApplication()),
                notaRepository = notaRepository,
                notaActions = NotaActions(notaRepository)
            )
        }

        // BibliotecaViewModel
        initializer {
            BibliotecaViewModel(
                libroRepository = NootBookDatabase.getLibroRepository(NootBookApplication())
            )
        }

        // NotasViewModel
        initializer {
            val notaRepository = NootBookDatabase.getNotaRepository(NootBookApplication())

            NotasViewModel(
                notaRepository = notaRepository,
                libroRepository = NootBookDatabase.getLibroRepository(NootBookApplication()),
                notaActions = NotaActions(notaRepository)
            )
        }

        // AddEditLibroViewModel
        initializer {
            AddEditLibroViewModel(
                savedStateHandle = createSavedStateHandle(),
                libroRepository = NootBookDatabase.getLibroRepository(NootBookApplication())
            )
        }

        // AddEditNotaViewModel
        initializer {
            AddEditNotaViewModel(
                savedStateHandle = createSavedStateHandle(),
                notaRepository = NootBookDatabase.getNotaRepository(NootBookApplication()),
                libroRepository = NootBookDatabase.getLibroRepository(NootBookApplication())
            )
        }

        // FichaLibroViewModel
        initializer {
            val notaRepository = NootBookDatabase.getNotaRepository(NootBookApplication())

            FichaLibroViewModel(
                savedStateHandle = createSavedStateHandle(),
                libroRepository = NootBookDatabase.getLibroRepository(NootBookApplication()),
                notaRepository = notaRepository,
                notaActions = NotaActions(notaRepository)
            )
        }
    }
}

fun CreationExtras.NootBookApplication(): NootBookApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as NootBookApplication)