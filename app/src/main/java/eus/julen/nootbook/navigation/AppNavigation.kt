package eus.julen.nootbook.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import eus.julen.nootbook.ui.components.AddOptionsPopup
import eus.julen.nootbook.ui.components.BottomNavBar
import eus.julen.nootbook.ui.components.NootBookTab
import eus.julen.nootbook.ui.components.TopBar
import eus.julen.nootbook.ui.components.TopBarType
import eus.julen.nootbook.ui.screens.AddEditLibroScreen
import eus.julen.nootbook.ui.screens.AddEditNotaScreen
import eus.julen.nootbook.ui.screens.BibliotecaScreen
import eus.julen.nootbook.ui.screens.FichaLibroScreen
import eus.julen.nootbook.ui.screens.HomeScreen
import eus.julen.nootbook.ui.screens.NotasScreen
import eus.julen.nootbook.ui.screens.PerfilScreen

object NootBookRoutes {
    const val HOME = "inicio"
    const val NOTAS = "notas"
    const val BIBLIOTECA = "biblioteca"
    const val PERFIL = "perfil"
    const val ADD_EDIT_LIBRO = "add_edit_libro"
    const val ADD_EDIT_NOTA = "add_edit_nota"
    const val FICHA_LIBRO = "ficha_libro"
}

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    isDarkMode: Boolean = false,
    onToggleDarkMode: () -> Unit = {}
) {
    var showAddMenu by remember { mutableStateOf(false) }
    var onSaveClickAction by remember { mutableStateOf<() -> Unit>({}) }

    val backStackEntry = navController.currentBackStackEntryAsState().value
    val currentRoute = backStackEntry?.destination?.route ?: NootBookRoutes.HOME

    val isMainScreen = currentRoute == NootBookRoutes.HOME ||
            currentRoute == NootBookRoutes.NOTAS ||
            currentRoute == NootBookRoutes.PERFIL ||
            currentRoute.startsWith(NootBookRoutes.BIBLIOTECA)

    val isAddEditScreen = currentRoute.startsWith(NootBookRoutes.ADD_EDIT_LIBRO) ||
            currentRoute.startsWith(NootBookRoutes.ADD_EDIT_NOTA)

    val isFichaLibroScreen = currentRoute.startsWith(NootBookRoutes.FICHA_LIBRO)

    val topBarType = when {
        isMainScreen -> TopBarType.MAIN
        isAddEditScreen -> TopBarType.EDITOR
        else -> TopBarType.SECONDARY
    }

    val selectedTab = when {
        currentRoute == NootBookRoutes.NOTAS -> NootBookTab.Notas
        currentRoute.startsWith(NootBookRoutes.BIBLIOTECA) -> NootBookTab.Biblioteca
        currentRoute == NootBookRoutes.PERFIL -> NootBookTab.Perfil
        else -> NootBookTab.Home
    }

    val editLibroId = backStackEntry?.arguments?.getInt("libroId") ?: -1
    val editNotaId = backStackEntry?.arguments?.getInt("notaId") ?: -1

    val title = when {
        currentRoute == NootBookRoutes.HOME -> "NootBook"
        currentRoute == NootBookRoutes.NOTAS -> "Notas"
        currentRoute.startsWith(NootBookRoutes.BIBLIOTECA) -> "Biblioteca"
        currentRoute == NootBookRoutes.PERFIL -> "Perfil"
        currentRoute.startsWith(NootBookRoutes.ADD_EDIT_LIBRO) ->
            if (editLibroId > 0) "Editar Libro" else "Nuevo Libro"
        currentRoute.startsWith(NootBookRoutes.ADD_EDIT_NOTA) ->
            if (editNotaId > 0) "Editar Nota" else "Nueva Nota"
        else -> ""
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            if (isAddEditScreen) {
                TopBar(
                    title = title,
                    type = topBarType,
                    isPerfilScreen = currentRoute == NootBookRoutes.PERFIL,
                    isDarkMode = isDarkMode,
                    onToggleDarkMode = onToggleDarkMode,
                    onEditarPerfilClick = { },
                    onBackClick = { navController.popBackStack() },
                    onCloseClick = { navController.popBackStack() },
                    onSaveClick = { onSaveClickAction() },
                    onMenuClick = { }
                )
            }
        },
        bottomBar = {
            if (isMainScreen) {
                BottomNavBar(
                    selectedTab = selectedTab,
                    onTabSelected = { tab ->
                        val route = when (tab) {
                            NootBookTab.Home -> NootBookRoutes.HOME
                            NootBookTab.Notas -> NootBookRoutes.NOTAS
                            NootBookTab.Biblioteca -> NootBookRoutes.BIBLIOTECA
                            NootBookTab.Perfil -> NootBookRoutes.PERFIL
                        }

                        navController.navigate(route) {
                            popUpTo(NootBookRoutes.HOME) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onAddClick = {
                        showAddMenu = !showAddMenu
                    }
                )

                if (showAddMenu) {
                    AddOptionsPopup(
                        onDismissRequest = { showAddMenu = false },
                        onAddLibroClick = {
                            showAddMenu = false
                            navController.navigate(NootBookRoutes.ADD_EDIT_LIBRO)
                        },
                        onAddNotaClick = {
                            showAddMenu = false
                            navController.navigate(NootBookRoutes.ADD_EDIT_NOTA)
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NootBookRoutes.HOME,
            modifier = Modifier.padding(
                top = if (isMainScreen || isFichaLibroScreen) 0.dp else innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding()
            )
        ) {
            composable(NootBookRoutes.HOME) {
                HomeScreen(
                    onVerTodasNotasClick = { _ ->
                        navController.navigate(NootBookRoutes.NOTAS) {
                            popUpTo(NootBookRoutes.HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onAddLibroClick = {
                        navController.navigate(NootBookRoutes.ADD_EDIT_LIBRO)
                    },
                    onAddNotaLibroClick = { libroId ->
                        navController.navigate("${NootBookRoutes.ADD_EDIT_NOTA}?libroId=$libroId")
                    },
                    onEditarLibroClick = { libroId ->
                        navController.navigate("${NootBookRoutes.ADD_EDIT_LIBRO}?libroId=$libroId")
                    },
                    onEditarNotaClick = { notaId ->
                        navController.navigate("${NootBookRoutes.ADD_EDIT_NOTA}?notaId=$notaId")
                    },
                    onLibroClick = { libroId ->
                        navController.navigate("${NootBookRoutes.FICHA_LIBRO}/$libroId")
                    },
                    onIrAPendientesClick = {
                        navController.navigate("${NootBookRoutes.BIBLIOTECA}?estado=PENDIENTE") {
                            popUpTo(NootBookRoutes.HOME) { saveState = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(NootBookRoutes.NOTAS) {
                NotasScreen(
                    onNotaClick = { notaId ->
                        navController.navigate("${NootBookRoutes.ADD_EDIT_NOTA}?notaId=$notaId")
                    },
                    onAddNotaClick = {
                        navController.navigate(NootBookRoutes.ADD_EDIT_NOTA)
                    },
                    onEditarNotaClick = { notaId ->
                        navController.navigate("${NootBookRoutes.ADD_EDIT_NOTA}?notaId=$notaId")
                    }
                )
            }

            composable(
                route = "${NootBookRoutes.BIBLIOTECA}?estado={estado}",
                arguments = listOf(
                    navArgument("estado") {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                )
            ) {
                BibliotecaScreen(
                    onLibroClick = { libroId ->
                        navController.navigate("${NootBookRoutes.FICHA_LIBRO}/$libroId")
                    },
                    onAddLibroClick = {
                        navController.navigate(NootBookRoutes.ADD_EDIT_LIBRO)
                    }
                )
            }

            composable(NootBookRoutes.PERFIL) {
                PerfilScreen(
                    isDarkMode = isDarkMode,
                    onToggleDarkMode = onToggleDarkMode,
                    onLibroClick = { libroId ->
                        navController.navigate("${NootBookRoutes.FICHA_LIBRO}/$libroId")
                    }
                )
            }

            // Detalle / Ficha de Libro
            composable(
                route = "${NootBookRoutes.FICHA_LIBRO}/{libroId}",
                arguments = listOf(
                    navArgument("libroId") { type = NavType.IntType }
                )
            ) {
                FichaLibroScreen(
                    onBackClick = { navController.popBackStack() },
                    onEditarLibroClick = { libroId ->
                        navController.navigate("${NootBookRoutes.ADD_EDIT_LIBRO}?libroId=$libroId")
                    },
                    onAddNotaLibroClick = { libroId ->
                        navController.navigate("${NootBookRoutes.ADD_EDIT_NOTA}?libroId=$libroId")
                    },
                    onEditarNotaClick = { notaId ->
                        navController.navigate("${NootBookRoutes.ADD_EDIT_NOTA}?notaId=$notaId")
                    }
                )
            }

            // Alta/Edición de Libro
            composable(
                route = "${NootBookRoutes.ADD_EDIT_LIBRO}?libroId={libroId}",
                arguments = listOf(
                    navArgument("libroId") {
                        type = NavType.IntType
                        defaultValue = -1
                    }
                )
            ) {
                AddEditLibroScreen(
                    onBackClick = { navController.popBackStack() },
                    onSaveActionReady = { action ->
                        onSaveClickAction = action
                    }
                )
            }

            // Alta/Edición de Nota
            composable(
                route = "${NootBookRoutes.ADD_EDIT_NOTA}?notaId={notaId}&libroId={libroId}",
                arguments = listOf(
                    navArgument("notaId") {
                        type = NavType.IntType
                        defaultValue = -1
                    },
                    navArgument("libroId") {
                        type = NavType.IntType
                        defaultValue = -1
                    }
                )
            ) {
                AddEditNotaScreen(
                    onBackClick = { navController.popBackStack() },
                    onSaveActionReady = { action ->
                        onSaveClickAction = action
                    }
                )
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = title)
    }
}