package eus.julen.nootbook.ui.screens

import android.widget.Toast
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
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import eus.julen.nootbook.R
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import eus.julen.nootbook.data.local.entity.Libro
import eus.julen.nootbook.data.local.entity.TrackingMode
import eus.julen.nootbook.ui.components.EmptyStateCard
import eus.julen.nootbook.ui.components.HomeSquareCard
import eus.julen.nootbook.ui.components.LibroLeyendoCard
import eus.julen.nootbook.ui.components.NotaCard
import eus.julen.nootbook.ui.components.RegistrarSesionBottomSheet
import eus.julen.nootbook.ui.components.StreakCard
import eus.julen.nootbook.ui.components.TopBar
import eus.julen.nootbook.ui.components.TopBarType
import eus.julen.nootbook.ui.theme.EstadoPendiente
import eus.julen.nootbook.ui.theme.EstadoPendienteBg
import eus.julen.nootbook.ui.theme.NootBookBlue
import eus.julen.nootbook.ui.theme.NootBookGold
import eus.julen.nootbook.ui.theme.NootBookInk
import eus.julen.nootbook.ui.theme.NootBookLightBlue
import eus.julen.nootbook.ui.theme.NootBookMuted
import eus.julen.nootbook.ui.theme.NootBookPaper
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
    onLibroClick: (Int) -> Unit = {},
    onIrAPendientesClick: () -> Unit = {}
) {
    val notasConLibro by viewModel.notasUiState.collectAsStateWithLifecycle()
    val librosLeyendo by viewModel.librosLeyendoUiState.collectAsStateWithLifecycle()
    val todosLosLibros by viewModel.todosLosLibros.collectAsStateWithLifecycle()
    val rachaInfo by viewModel.rachaUiState.collectAsStateWithLifecycle()
    val totalPendientes by viewModel.totalPendientesCount.collectAsStateWithLifecycle()

    val idsLeyendo = remember(librosLeyendo) { librosLeyendo.map { it.libro.id }.toSet() }
    val librosDisponibles = remember(todosLosLibros, idsLeyendo) {
        todosLosLibros.filter { it.id !in idsLeyendo }
    }

    val pagerState = rememberPagerState(pageCount = { librosLeyendo.size })
    val itemActivo = librosLeyendo.getOrNull(pagerState.currentPage)
    val libroActivo = itemActivo?.libro

    val notasDelLibroActivo = remember(notasConLibro, libroActivo?.id) {
        if (libroActivo != null) {
            notasConLibro.filter { it.libro.id == libroActivo.id }
        } else {
            emptyList()
        }
    }

    var mostrarSelectorLibro by remember { mutableStateOf(false) }
    var libroParaSesion by remember { mutableStateOf<Libro?>(null) }
    var mostrarDialogoEnBuscaDe by remember { mutableStateOf(false) }

    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NootBookBlue)
            .verticalScroll(rememberScrollState())
    ) {
        // --- BLOQUE HERO AZUL SUPERIOR (INCLUYE TOPBAR Y CONTINUAR CON...) ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
        ) {
            TopBar(
                title = "NootBook",
                type = TopBarType.MAIN
            )

            Spacer(modifier = Modifier.height(4.dp))

            // CABECERA CONTINUAR CON...
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.home_continuar_con),
                    style = MaterialTheme.typography.labelLarge,
                    color = NootBookLightBlue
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
                            text = stringResource(R.string.home_anadir),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = NootBookWhite
                        )
                    }
                }
            }

            if (librosLeyendo.isEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                EmptyStateCard(
                    icon = Icons.Outlined.AutoStories,
                    title = stringResource(R.string.home_no_hay_libros_leyendo),
                    description = stringResource(R.string.home_desc_no_hay_leyendo),
                    buttonText = if (librosDisponibles.isNotEmpty()) stringResource(R.string.home_elegir_libro) else stringResource(R.string.home_anadir_libro),
                    onButtonClick = {
                        if (librosDisponibles.isNotEmpty()) {
                            mostrarSelectorLibro = true
                        } else {
                            onAddLibroClick()
                        }
                    },
                    isHeroTheme = true,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            } else {
                LaunchedEffect(librosLeyendo.firstOrNull()?.libro?.id) {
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
                    val item = librosLeyendo[page]
                    LibroLeyendoCard(
                        libro = item.libro,
                        lectura = item.lecturaActiva,
                        onLibroClick = { onLibroClick(item.libro.id) },
                        onRegistrarSesionClick = {
                            libroParaSesion = item.libro
                            onRegistrarSesionClick(item.libro)
                        },
                        onAddNotaClick = { onAddNotaLibroClick(item.libro.id) },
                        onEditarLibroClick = { onEditarLibroClick(item.libro.id) },
                        onPausarClick = { viewModel.pausarLibro(item.libro) }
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
                                        if (seleccionado) NootBookWhite
                                        else NootBookWhite.copy(alpha = 0.35f)
                                    )
                            )
                        }
                    }
                }
            }
        }

        // --- SECCIÓN INFERIOR CLARA (BORDES SUPERIORES REDONDEADOS 28.dp) ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(
                    RoundedCornerShape(
                        topStart = 28.dp,
                        topEnd = 28.dp,
                        bottomStart = 0.dp,
                        bottomEnd = 0.dp
                    )
                )
                .background(MaterialTheme.colorScheme.background)
                .padding(vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // NOTAS PREVIAS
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
                        text = stringResource(R.string.home_notas_previas),
                        style = MaterialTheme.typography.labelLarge,
                        color = NootBookMuted
                    )

                    if (notasDelLibroActivo.isNotEmpty() && libroActivo != null) {
                        Text(
                            text = stringResource(R.string.home_ver_todas),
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

                Spacer(modifier = Modifier.height(12.dp))

                if (libroActivo == null) {
                    EmptyStateCard(
                        icon = Icons.Outlined.AutoStories,
                        title = stringResource(R.string.home_sin_notas),
                        description = stringResource(R.string.home_desc_sin_notas),
                        buttonText = null,
                        onButtonClick = null,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else if (notasDelLibroActivo.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Outlined.AutoStories,
                        title = stringResource(R.string.home_aun_no_hay_notas),
                        description = stringResource(R.string.home_desc_aun_no_hay_notas),
                        buttonText = stringResource(R.string.home_escribir_nota),
                        onButtonClick = { onAddNotaLibroClick(libroActivo.id) },
                        modifier = Modifier.fillMaxWidth()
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

            // TARJETA DE RACHA DE LECTURA
            StreakCard(
                diasRacha = rachaInfo.diasRacha,
                leidoHoy = rachaInfo.leidoHoy,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            // TARJETAS CUADRADAS DE ACCESO RÁPIDO
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HomeSquareCard(
                    titulo = stringResource(R.string.home_esperando_leido),
                    subtitulo = when (totalPendientes) {
                        0 -> stringResource(R.string.home_sin_pendientes)
                        1 -> stringResource(R.string.home_un_pendiente)
                        else -> stringResource(R.string.home_varios_pendientes, totalPendientes)
                    },
                    icon = Icons.Outlined.Schedule,
                    iconBgColor = EstadoPendienteBg,
                    iconTint = EstadoPendiente,
                    onClick = onIrAPendientesClick,
                    modifier = Modifier.weight(1f)
                )

                HomeSquareCard(
                    titulo = stringResource(R.string.home_en_busca_de),
                    subtitulo = stringResource(R.string.home_lista_deseos),
                    icon = Icons.Outlined.Explore,
                    iconBgColor = NootBookGold.copy(alpha = 0.18f),
                    iconTint = NootBookGold,
                    onClick = { mostrarDialogoEnBuscaDe = true },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    // --- BOTTOM SHEET PARA SELECCIONAR LIBRO EXISTENTE Y MODO DE PROGRESO ---
    if (mostrarSelectorLibro) {
        var libroParaEmpezar by remember { mutableStateOf<Libro?>(null) }
        var tipoProgresoElegido by remember { mutableStateOf(TrackingMode.PAGES) }

        ModalBottomSheet(
            onDismissRequest = {
                mostrarSelectorLibro = false
                libroParaEmpezar = null
            },
            containerColor = MaterialTheme.colorScheme.surface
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
                        text = stringResource(R.string.home_dialog_elige_libro),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    librosDisponibles.forEach { libro ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.background)
                                .clickable {
                                    libroParaEmpezar = libro
                                    tipoProgresoElegido = TrackingMode.PAGES
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = libro.titulo,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                libro.autor?.let { autor ->
                                    Text(
                                        text = autor,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = stringResource(R.string.btn_elegir),
                                color = NootBookBlue,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.home_dialog_medir_progreso),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = libroSeleccionado.titulo,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        TextButton(onClick = { libroParaEmpezar = null }) {
                            Text(
                                text = stringResource(R.string.btn_cambiar),
                                color = NootBookBlue,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    val opcionesProgreso = listOf(
                        Triple(
                            TrackingMode.PAGES,
                            stringResource(R.string.home_dialog_por_paginas),
                            "Hasta ${libroSeleccionado.totalPaginas ?: 0} págs."
                        ),
                        Triple(
                            TrackingMode.CHAPTERS,
                            stringResource(R.string.home_dialog_por_capitulos),
                            "Hasta ${libroSeleccionado.totalCapitulos ?: 0} caps."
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
                                        if (seleccionado) NootBookBlue.copy(alpha = 0.15f)
                                        else MaterialTheme.colorScheme.background
                                    )
                                    .border(
                                        width = if (seleccionado) 1.5.dp else 1.dp,
                                        color = if (seleccionado) NootBookBlue else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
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
                                    color = if (seleccionado) NootBookBlue else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = detalle,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
                            text = stringResource(R.string.home_dialog_empezar_leer),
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
        val lecturaActiva = librosLeyendo.find { it.libro.id == libroSeleccionado.id }?.lecturaActiva
        RegistrarSesionBottomSheet(
            libro = libroSeleccionado,
            lectura = lecturaActiva,
            onDismiss = { libroParaSesion = null },
            onConfirmar = { nuevoProgreso, marcarTerminado ->
                viewModel.registrarSesion(
                    libro = libroSeleccionado,
                    nuevoProgreso = nuevoProgreso,
                    marcarTerminado = marcarTerminado
                )
                libroParaSesion = null
                Toast.makeText(context, "Sesión registrada", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // --- BOTTOM SHEET "EN BUSCA DE" (LISTA DE DESEOS) ---
    if (mostrarDialogoEnBuscaDe) {
        ModalBottomSheet(
            onDismissRequest = { mostrarDialogoEnBuscaDe = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .padding(bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = stringResource(R.string.home_en_busca_de).uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = NootBookMuted,
                    letterSpacing = 1.sp
                )

                Text(
                    text = stringResource(R.string.home_lista_deseos),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = stringResource(R.string.home_dialog_deseos_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Button(
                    onClick = { mostrarDialogoEnBuscaDe = false },
                    colors = ButtonDefaults.buttonColors(containerColor = NootBookBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.btn_entendido), color = NootBookWhite)
                }
            }
        }
    }
}
