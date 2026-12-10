package eus.julen.nootbook.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import eus.julen.nootbook.data.local.entity.Libro
import eus.julen.nootbook.ui.components.EmptyStateCard
import eus.julen.nootbook.ui.components.LibroLeyendoCard
import eus.julen.nootbook.ui.components.NotaCard
import eus.julen.nootbook.ui.components.RegistrarSesionBottomSheet
import eus.julen.nootbook.ui.theme.NootBookBlue
import eus.julen.nootbook.ui.theme.NootBookInk
import eus.julen.nootbook.ui.theme.NootBookMuted
import eus.julen.nootbook.ui.theme.NootBookPaper
import eus.julen.nootbook.ui.theme.NootBookSage
import eus.julen.nootbook.ui.theme.NootBookWhite
import eus.julen.nootbook.ui.viewmodels.AppViewModelProvider
import eus.julen.nootbook.ui.viewmodels.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory),
    onVerTodasNotasClick: (Int) -> Unit = {},
    onAddLibroClick: () -> Unit = {},
    onAddNotaLibroClick: (Int) -> Unit = {},
    onRegistrarSesionClick: (Libro) -> Unit = {},
    onEditarLibroClick: (Int) -> Unit = {},
    onEditarNotaClick: (Int) -> Unit = {},
    onLibroClick: (Int) -> Unit = {}
) {
    val notasConLibro by viewModel.notasUiState.collectAsStateWithLifecycle()
    val librosLeyendo by viewModel.librosLeyendoUiState.collectAsStateWithLifecycle()
    val todosLosLibros by viewModel.todosLosLibros.collectAsStateWithLifecycle()

    val librosDisponibles = remember(todosLosLibros) {
        todosLosLibros.filter { !it.estado.equals("LEYENDO", ignoreCase = true) }
    }

    val pagerState = rememberPagerState(pageCount = { librosLeyendo.size })
    val libroActivo = librosLeyendo.getOrNull(pagerState.currentPage)

    val notasDelLibroActivo = remember(notasConLibro, libroActivo?.id) {
        if (libroActivo != null) {
            notasConLibro.filter { it.libro.id == libroActivo.id }
        } else {
            emptyList()
        }
    }

    var mostrarSelectorLibro by remember { mutableStateOf(false) }
    var libroParaSesion by remember { mutableStateOf<Libro?>(null) }

    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NootBookPaper)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // --- CABECERA CONTINUAR CON... ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 28.dp, end = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "CONTINUAR CON...",
                style = MaterialTheme.typography.labelLarge,
                color = NootBookMuted
            )

            if (librosLeyendo.isNotEmpty()) {
                TextButton(
                    onClick = {
                        if (librosDisponibles.isNotEmpty()) {
                            mostrarSelectorLibro = true
                        } else {
                            onAddLibroClick()
                        }
                    }
                ) {
                    Text(
                        text = "+ Añadir",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = NootBookBlue
                    )
                }
            }
        }

        if (librosLeyendo.isEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            EmptyStateCard(
                icon = Icons.Outlined.AutoStories,
                title = "No hay libros leyendo",
                description = "Añade un libro o elige uno de tu biblioteca para verlo aquí.",
                buttonText = if (librosDisponibles.isNotEmpty()) "Elegir libro" else "Añadir libro",
                onButtonClick = {
                    if (librosDisponibles.isNotEmpty()) {
                        mostrarSelectorLibro = true
                    } else {
                        onAddLibroClick()
                    }
                },
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        } else {
            LaunchedEffect(librosLeyendo.firstOrNull()?.id) {
                if (librosLeyendo.isNotEmpty() && pagerState.currentPage != 0) {
                    pagerState.scrollToPage(0)
                }
            }

            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = 20.dp),
                pageSpacing = 12.dp,
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                val libro = librosLeyendo[page]
                LibroLeyendoCard(
                    libro = libro,
                    onLibroClick = { onLibroClick(libro.id) },
                    onRegistrarSesionClick = {
                        libroParaSesion = libro
                        onRegistrarSesionClick(libro)
                    },
                    onAddNotaClick = { onAddNotaLibroClick(libro.id) },
                    onEditarLibroClick = { onEditarLibroClick(libro.id) },
                    onPausarClick = { viewModel.pausarLibro(libro) }
                )
            }

            if (librosLeyendo.size > 1) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(librosLeyendo.size) { index ->
                        val seleccionado = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .size(if (seleccionado) 8.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (seleccionado) NootBookBlue
                                    else NootBookMuted.copy(alpha = 0.35f)
                                )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- NOTAS PREVIAS (FILTRADAS POR EL LIBRO ACTIVO DEL CARRUSEL) ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "NOTAS PREVIAS",
                    style = MaterialTheme.typography.labelLarge,
                    color = NootBookMuted
                )

                if (notasDelLibroActivo.isNotEmpty() && libroActivo != null) {
                    Text(
                        text = "Ver todas",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = NootBookBlue,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onVerTodasNotasClick(libroActivo.id) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (notasDelLibroActivo.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Outlined.Edit,
                    title = "Aún no hay notas",
                    description = if (libroActivo != null) {
                        "Lo que escribas sobre \"${libroActivo.titulo}\" aparecerá aquí."
                    } else {
                        "Lo que escribas sobre tus lecturas aparecerá aquí."
                    },
                    buttonText = "Escribir nota",
                    isOutlinedButton = true,
                    onButtonClick = {
                        if (libroActivo != null) {
                            onAddNotaLibroClick(libroActivo.id)
                        } else {
                            Toast.makeText(
                                context,
                                "No hay libros activos",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                )
            } else {
                notasDelLibroActivo.take(3).forEach { item ->
                    key(item.nota.id) {
                        NotaCard(
                            notaConLibro = item,
                            onTickClick = { viewModel.incrementarLecturas(item) },
                            onFavoritoClick = { viewModel.alternarFavorito(item) },
                            onEditClick = { onEditarNotaClick(item.nota.id) },
                            onDeleteClick = { viewModel.borrarNota(item.nota.id) },
                            onResetLecturasClick = { viewModel.restablecerLecturas(item) }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // --- BOTTOM SHEET PARA SELECCIONAR LIBRO EXISTENTE Y MODO DE PROGRESO ---
    if (mostrarSelectorLibro) {
        var libroParaEmpezar by remember { mutableStateOf<Libro?>(null) }
        var tipoProgresoElegido by remember { mutableStateOf("PAGINAS") }

        ModalBottomSheet(
            onDismissRequest = {
                mostrarSelectorLibro = false
                libroParaEmpezar = null
            },
            containerColor = NootBookWhite
        ) {
            val libroSeleccionado = libroParaEmpezar

            if (libroSeleccionado == null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Elige qué libro vas a leer",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = NootBookInk
                    )

                    librosDisponibles.forEach { libro ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(NootBookPaper)
                                .clickable {
                                    libroParaEmpezar = libro
                                    tipoProgresoElegido = libro.tipoProgreso.ifBlank { "PAGINAS" }
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = libro.titulo,
                                    fontWeight = FontWeight.Bold,
                                    color = NootBookInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                libro.autor?.let { autor ->
                                    Text(
                                        text = autor,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NootBookMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = libro.estado,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = NootBookBlue
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            mostrarSelectorLibro = false
                            libroParaEmpezar = null
                            onAddLibroClick()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 16.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, NootBookBlue.copy(alpha = 0.4f))
                    ) {
                        Text(text = "+ Crear nuevo libro", color = NootBookBlue)
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "¿Cómo quieres medir el progreso?",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = NootBookInk
                            )
                            Text(
                                text = libroSeleccionado.titulo,
                                style = MaterialTheme.typography.bodySmall,
                                color = NootBookMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        TextButton(onClick = { libroParaEmpezar = null }) {
                            Text(
                                text = "Cambiar",
                                color = NootBookBlue,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    val opcionesProgreso = listOf(
                        Triple(
                            "PAGINAS",
                            "Por Páginas",
                            "${libroSeleccionado.paginaActual} de ${libroSeleccionado.totalPaginas ?: 0} págs."
                        ),
                        Triple(
                            "CAPITULOS",
                            "Por Capítulos",
                            "${libroSeleccionado.capituloActual} de ${libroSeleccionado.totalCapitulos ?: 0} caps."
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        opcionesProgreso.forEach { (clave, tituloOpcion, detalle) ->
                            val seleccionado = tipoProgresoElegido == clave
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (seleccionado) NootBookBlue.copy(alpha = 0.1f)
                                        else NootBookPaper
                                    )
                                    .border(
                                        width = if (seleccionado) 1.5.dp else 1.dp,
                                        color = if (seleccionado) NootBookBlue else NootBookMuted.copy(alpha = 0.3f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { tipoProgresoElegido = clave }
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = tituloOpcion,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (seleccionado) NootBookBlue else NootBookInk
                                )
                                Text(
                                    text = detalle,
                                    fontSize = 12.sp,
                                    color = NootBookMuted
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            viewModel.seleccionarLibroParaLeer(libroSeleccionado, tipoProgresoElegido)
                            mostrarSelectorLibro = false
                            libroParaEmpezar = null
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NootBookBlue,
                            contentColor = NootBookWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = "Empezar a leer",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }

    // --- BOTTOM SHEET PARA REGISTRAR SESIÓN ---
    libroParaSesion?.let { libroSeleccionado ->
        RegistrarSesionBottomSheet(
            libro = libroSeleccionado,
            onDismiss = { libroParaSesion = null },
            onConfirmar = { nuevoProgreso, marcarTerminado ->
                viewModel.registrarSesion(
                    libro = libroSeleccionado,
                    nuevoProgreso = nuevoProgreso,
                    marcarTerminado = marcarTerminado
                )
                libroParaSesion = null
            }
        )
    }
}

@Composable
private fun StreakCard(
    diasRacha: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = NootBookWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocalFireDepartment,
                    contentDescription = null,
                    tint = NootBookMuted,
                    modifier = Modifier.size(28.dp)
                )

                Column {
                    Text(
                        text = "$diasRacha días",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = NootBookInk
                    )
                    Text(
                        text = "Racha diaria · empieza hoy",
                        style = MaterialTheme.typography.bodySmall,
                        color = NootBookMuted
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(7) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .border(
                                width = 1.5.dp,
                                color = NootBookSage,
                                shape = CircleShape
                            )
                    )
                }
            }
        }
    }
}