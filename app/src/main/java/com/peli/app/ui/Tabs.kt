package com.peli.app.ui

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.peli.app.data.Entry
import com.peli.app.data.Match
import com.peli.app.data.OWNER_ME
import com.peli.app.data.RoomCodes
import com.peli.app.data.accepts
import kotlin.math.abs
import kotlin.math.sign
import com.peli.app.data.asUnmarked
import com.peli.app.ui.components.ActionButton
import com.peli.app.ui.components.CompactSpacing
import com.peli.app.ui.components.DiscoverSkeleton
import com.peli.app.ui.components.EmptyState
import com.peli.app.ui.components.ErrorState
import com.peli.app.ui.components.GlassCard
import com.peli.app.ui.components.GradientButton
import com.peli.app.ui.components.ItemSpacing
import com.peli.app.ui.components.MovieCard
import com.peli.app.ui.components.MovieCardSkeleton
import com.peli.app.ui.components.PeliFilterChip
import com.peli.app.ui.components.PeliTextField
import com.peli.app.ui.components.PosterImage
import com.peli.app.ui.components.PosterViewer
import com.peli.app.ui.components.ScreenHorizontalPadding
import com.peli.app.ui.components.SectionSpacing
import com.peli.app.ui.components.StatusChip
import com.peli.app.ui.components.TonalButton
import com.peli.app.ui.components.UpcomingChip
import com.peli.app.ui.components.entrance
import com.peli.app.ui.components.screenContentPadding
import com.peli.app.ui.theme.SheetShape
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch

@Composable
private fun <T : Enum<T>> ChipRow(
    values: List<T>,
    selected: T,
    label: (T) -> String,
    leading: @Composable () -> Unit = {},
    onSelect: (T) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(CompactSpacing),
    ) {
        leading()
        values.forEach { PeliFilterChip(label(it), it == selected, { onSelect(it) }) }
    }
}

/** Oculta el teclado y quita el foco del campo de texto. */
@Composable
private fun rememberDismissKeyboard(): () -> Unit {
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    return remember(focus, keyboard) {
        {
            keyboard?.hide()
            focus.clearFocus()
        }
    }
}

// ---- Buscar ----------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchTab(vm: MainViewModel, listState: LazyListState, onOpen: (Entry) -> Unit) {
    // El texto vive en el ViewModel (sobrevive a cambiar de pestaña); aquí solo se refleja el campo.
    var text by remember { mutableStateOf(vm.searchQuery.value) }
    val filter by vm.searchFilter.collectAsState()
    val years by vm.searchYears.collectAsState()
    val movieFilters by vm.movieFilters.collectAsState()
    val loadingMore by vm.loadingMore.collectAsState()
    val feedEnd by vm.feedEnd.collectAsState()
    var showYears by rememberSaveable { mutableStateOf(false) }
    var showFilters by rememberSaveable { mutableStateOf(false) }
    var showDirectors by rememberSaveable { mutableStateOf(false) }
    val directors by vm.directors.collectAsState()
    val results by vm.results.collectAsState()
    val mine by vm.mine.collectAsState()
    val error by vm.searchError.collectAsState()
    val loading by vm.searchLoading.collectAsState()
    val refreshing by vm.refreshing.collectAsState()
    val byId = remember(mine) { mine.associateBy { it.movieId } }
    val feedMode = text.isBlank()
    val shown = remember(results, mine, byId, filter, feedMode, years) {
        if (feedMode && filter != SearchFilter.All && filter != SearchFilter.Unmarked) {
            // El feed solo trae películas sin marcar: para estos filtros se muestran tus marcas.
            mine.filter { filter.accepts(it) && years.accepts(it.year) }.orderedBy(MineSort.Recent)
        } else {
            results.filter { filter.accepts(byId[it.movieId]) && years.accepts(it.year) }
        }
    }
    val pullState = rememberPullToRefreshState()

    // Si un arrastre queda a medias (p. ej. lo toma otro desplazamiento), la flecha no debe quedar pegada.
    LaunchedEffect(pullState, refreshing, listState) {
        if (refreshing) return@LaunchedEffect
        snapshotFlow { listState.isScrollInProgress }.collect { moving ->
            if (!moving) {
                delay(250)
                if (!listState.isScrollInProgress && pullState.distanceFraction > 0f) pullState.animateToHidden()
            }
        }
    }
    val dismissKeyboard = rememberDismissKeyboard()
    val suggestions = feedMode && (filter == SearchFilter.All || filter == SearchFilter.Unmarked) && shown.isNotEmpty()

    // Al llegar cerca del final de las sugerencias se piden más: no hace falta volver arriba para actualizar.
    LaunchedEffect(listState, suggestions) {
        if (!suggestions) return@LaunchedEffect
        snapshotFlow {
            val info = listState.layoutInfo
            val last = info.visibleItemsInfo.lastOrNull()?.index ?: -1
            info.totalItemsCount > 0 && last >= info.totalItemsCount - 4
        }.distinctUntilChanged().filter { it }.collect { vm.loadMore() }
    }

    // Al empezar a desplazar la lista se oculta el teclado.
    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }.filter { it }.collect { dismissKeyboard() }
    }

    // Lo que llega a verse en pantalla se anota: sirve para decidir cuándo puede volver a salir.
    val shownIds by rememberUpdatedState(shown.map { it.movieId }.toSet())
    LaunchedEffect(listState, feedMode) {
        if (!feedMode) return@LaunchedEffect
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.mapNotNull { it.key as? Int } }
            .distinctUntilChanged()
            .collect { keys -> vm.markVisible(keys.filter { it in shownIds }) }
    }

    val quickBar = rememberQuickBar(listState)
    // Los mismos filtros arriba de la lista y en la barra que reaparece al deslizar hacia arriba.
    val searchFilterBar: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(CompactSpacing)) {
            RefineBar(
                years = years,
                filters = movieFilters,
                onFilters = { showFilters = true },
                onYears = { showYears = true },
                onDirectors = { vm.loadDirectors(); showDirectors = true },
                onClear = vm::clearFilters,
            )
            ChipRow(SearchFilter.entries, filter, { it.label }) { vm.setSearchFilter(it) }
        }
    }

    PullToRefreshBox(
        isRefreshing = refreshing,
        onRefresh = vm::refreshSearch,
        state = pullState,
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = pullState,
                isRefreshing = refreshing,
                modifier = Modifier.align(Alignment.TopCenter),
                containerColor = MaterialTheme.colorScheme.surface,
                color = MaterialTheme.colorScheme.primary,
            )
        },
    ) {
        LazyColumn(
            Modifier.fillMaxSize().nestedScroll(quickBar.connection),
            state = listState,
            contentPadding = screenContentPadding(),
            verticalArrangement = Arrangement.spacedBy(ItemSpacing),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(ItemSpacing)) {
                    PeliTextField(
                        value = text,
                        onValueChange = { text = it; vm.setSearchQuery(it) },
                        label = "Buscar película",
                        leadingIcon = Icons.Default.Search,
                        onClear = { text = ""; vm.setSearchQuery("") },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { vm.submitSearch(); dismissKeyboard() }),
                    )
                    searchFilterBar()
                }
            }
            if (feedMode && (filter == SearchFilter.All || filter == SearchFilter.Unmarked) && shown.isNotEmpty()) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Sugerencias para ti", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "Desliza hacia abajo para ver otras",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        SafePickChip(vm.safePick::open)
                    }
                }
            }
            when {
                loading && results.isEmpty() -> items(4) { MovieCardSkeleton() }
                error != null && results.isEmpty() -> item { ErrorState(error!!, onRetry = vm::submitSearch) }
                shown.isEmpty() -> item {
                    EmptyState(
                        title = "Sin resultados",
                        message = when {
                            movieFilters.isActive -> "Ninguna película cumple estos filtros. Prueba con otros o toca «Quitar filtros»."
                            years != null -> "No hay películas de ${years!!.label()} con estos filtros. Prueba con otro rango de años."
                            text.isBlank() -> "Aún no hay películas con este filtro."
                            else -> "No encontramos \"$text\". Prueba con otro título."
                        },
                        icon = Icons.Default.Search,
                    )
                }
                else -> itemsIndexed(shown, key = { _, e -> e.movieId }) { index, e ->
                    val m = byId[e.movieId]
                    MovieCard(
                        e, m, onOpen = { dismissKeyboard(); onOpen(e) },
                        onWant = { vm.toggleWant(m ?: e) },
                        onLiked = { vm.toggleLiked(m ?: e) },
                        onDislike = { vm.toggleDislike(m ?: e) },
                        onRecommend = { vm.requestRecommend(e) },
                        modifier = Modifier.animateItem().entrance(index, e.movieId),
                    )
                }
            }
            if (suggestions) {
                item(key = "footer") {
                    Box(Modifier.fillMaxWidth().padding(vertical = SectionSpacing), contentAlignment = Alignment.Center) {
                        when {
                            loadingMore -> CircularProgressIndicator()
                            feedEnd -> Text(
                                "No hay más sugerencias por ahora. Desliza hacia abajo para actualizar.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
        QuickBarOverlay(quickBar) { searchFilterBar() }
    }

    if (showYears) {
        YearFilterSheet(years, onApply = vm::setSearchYears, onDismiss = { showYears = false })
    }
    if (showFilters) {
        MovieFiltersSheet(
            current = movieFilters,
            omdbAvailable = vm.detail.omdbAvailable,
            onApply = vm::setMovieFilters,
            onClearAll = vm::clearFilters,
            onDismiss = { showFilters = false },
        )
    }
    if (showDirectors) {
        DirectorsSheet(
            directors = directors,
            selectedId = movieFilters.directorId,
            onPick = { vm.setDirector(it) },
            onClear = { vm.setDirector(null) },
            onDismiss = { showDirectors = false },
        )
    }
}

// ---- Descubrir -------------------------------------------------------------

@Composable
fun DiscoverTab(vm: MainViewModel) {
    val queue by vm.discoverQueue.collectAsState()
    val loading by vm.queueLoading.collectAsState()
    val error by vm.queueError.collectAsState()
    val partner by vm.partner.collectAsState()
    val partnerWants = remember(partner) { partner.filter { it.watchlist }.map { it.movieId }.toSet() }
    val years by vm.searchYears.collectAsState()
    val movieFilters by vm.movieFilters.collectAsState()
    var showYears by rememberSaveable { mutableStateOf(false) }
    var showFilters by rememberSaveable { mutableStateOf(false) }
    var showDirectors by rememberSaveable { mutableStateOf(false) }
    val directors by vm.directors.collectAsState()
    var zoomed by remember { mutableStateOf<Entry?>(null) }
    val current = queue.firstOrNull()
    val navInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val scroll = rememberScrollState()
    val videoOn by vm.detail.discoverVideo.collectAsState()
    val trailers by vm.detail.trailers.collectAsState()
    // El tráiler de la tarjeta de arriba se pide al mostrarla (el de la siguiente, apenas pasa a ser la de arriba).
    LaunchedEffect(current?.movieId, videoOn, trailers.isEmpty()) { if (videoOn) current?.let { vm.detail.loadTrailer(it.movieId) } }

    // La tarjeta de arriba cuenta como mostrada una vez por presentación (no la precargada ni una recomposición).
    LaunchedEffect(current?.movieId) { current?.let(vm::onDiscoverCardShown) }

    Column(Modifier.fillMaxSize()) {
        // Los mismos filtros que en Buscar (años, puntajes y premios): valen en las dos pantallas.
        Column(
            Modifier.padding(horizontal = ScreenHorizontalPadding),
            verticalArrangement = Arrangement.spacedBy(CompactSpacing),
        ) {
            RefineBar(
                years = years,
                filters = movieFilters,
                onFilters = { showFilters = true },
                onYears = { showYears = true },
                onDirectors = { vm.loadDirectors(); showDirectors = true },
                onClear = vm::clearFilters,
                leading = { SafePickChip(vm.safePick::open) },
            )
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (current != null) {
                BoxWithConstraints(Modifier.fillMaxSize()) {
                    // En horizontal o con poca altura la tarjeta no cabe junto a los botones: pasa a ser desplazable.
                    val compact = maxHeight < 520.dp
                    Column(
                        Modifier
                            .fillMaxSize()
                            .then(if (compact) Modifier.verticalScroll(scroll) else Modifier)
                            .padding(start = ScreenHorizontalPadding, end = ScreenHorizontalPadding, top = CompactSpacing)
                            .padding(bottom = 88.dp + navInset),
                        verticalArrangement = Arrangement.spacedBy(ItemSpacing),
                    ) {
                        AnimatedContent(
                            targetState = current,
                            contentKey = { it.movieId },
                            modifier = if (compact) Modifier.fillMaxWidth() else Modifier.weight(1f).fillMaxWidth(),
                            transitionSpec = {
                                (fadeIn(spring(Spring.DampingRatioMediumBouncy)) +
                                    slideInVertically(spring(Spring.DampingRatioMediumBouncy)) { it / 3 }) togetherWith
                                    fadeOut()
                            },
                            label = "discoverCard",
                        ) { e ->
                            GlassCard(
                                (if (compact) Modifier.fillMaxWidth() else Modifier.fillMaxSize())
                                    .swipeToSkip(e.movieId) { vm.answer(e, MainViewModel.Answer.Skip) },
                                contentPadding = PaddingValues(16.dp),
                            ) {
                                DiscoverCardBody(
                                    e = e,
                                    trailerKey = if (videoOn) (trailers[e.movieId] as? com.peli.app.ui.features.TrailerState.Ready)?.key else null,
                                    compact = compact,
                                    partnerWants = e.movieId in partnerWants,
                                    poster = if (compact) Modifier.fillMaxWidth().height(260.dp) else Modifier.fillMaxWidth().weight(1f),
                                    onZoom = { zoomed = e },
                                    onSkip = { vm.answer(e, MainViewModel.Answer.Skip) },
                                )
                            }
                        }
                        // "Ya la vi y me gustó" enseña tus gustos a la app; "Quiero verla" va a la lista que se comparte.
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(CompactSpacing)) {
                            ActionButton(
                                "No me interesa", Icons.Default.ThumbDown,
                                { vm.answer(current, MainViewModel.Answer.NotInterested) }, Modifier.weight(1f),
                            )
                            ActionButton(
                                "La vi y me gustó", Icons.Default.ThumbUp,
                                { vm.answer(current, MainViewModel.Answer.SeenLiked) }, Modifier.weight(1f),
                            )
                            ActionButton(
                                "Quiero verla", Icons.Default.Bookmark,
                                { vm.answer(current, MainViewModel.Answer.Want) }, Modifier.weight(1f), gradient = true,
                            )
                        }
                    }
                }
                zoomed?.let { PosterViewer(it.posterPath, it.title) { zoomed = null } }
            } else {
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(scroll)
                        .padding(screenContentPadding()),
                    verticalArrangement = Arrangement.spacedBy(SectionSpacing),
                ) {
                    when {
                        loading -> DiscoverSkeleton()
                        error != null -> ErrorState(error!!, onRetry = vm::refillQueue)
                        else -> EmptyState(
                            title = "No hay más sugerencias",
                            message = if (movieFilters.isActive || years != null) {
                                "Ninguna película cumple estos filtros por ahora. Prueba con otros o toca «Quitar filtros»."
                            } else "Responde algunas para que la app aprenda tus gustos.",
                            icon = Icons.Default.Explore,
                            actionLabel = "Cargar más",
                            onAction = vm::refillQueue,
                        )
                    }
                }
            }
        }
    }
    if (showYears) {
        YearFilterSheet(years, onApply = vm::setSearchYears, onDismiss = { showYears = false })
    }
    if (showFilters) {
        MovieFiltersSheet(
            current = movieFilters,
            omdbAvailable = vm.detail.omdbAvailable,
            onApply = vm::setMovieFilters,
            onClearAll = vm::clearFilters,
            onDismiss = { showFilters = false },
        )
    }
    if (showDirectors) {
        DirectorsSheet(
            directors = directors,
            selectedId = movieFilters.directorId,
            onPick = { vm.setDirector(it) },
            onClear = { vm.setDirector(null) },
            onDismiss = { showDirectors = false },
        )
    }
}

/** Deslizar la tarjeta hacia cualquier lado la omite; si se suelta antes de llegar lejos, vuelve a su lugar. */
@Composable
private fun Modifier.swipeToSkip(key: Any, onSkip: () -> Unit): Modifier {
    val offset = remember(key) { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val skip by rememberUpdatedState(onSkip)
    var width by remember(key) { mutableFloatStateOf(1f) }
    return this
        .onSizeChanged { width = it.width.toFloat().coerceAtLeast(1f) }
        .pointerInput(key) {
            detectHorizontalDragGestures(
                onDragEnd = {
                    scope.launch {
                        if (abs(offset.value) > width * 0.3f) {
                            offset.animateTo(sign(offset.value) * width * 1.2f, tween(160))
                            skip()
                        } else {
                            offset.animateTo(0f, spring(Spring.DampingRatioMediumBouncy))
                        }
                    }
                },
                onDragCancel = { scope.launch { offset.animateTo(0f) } },
            ) { change, drag ->
                change.consume()
                scope.launch { offset.snapTo(offset.value + drag) }
            }
        }
        .graphicsLayer {
            translationX = offset.value
            rotationZ = offset.value / width * 10f
            alpha = (1f - abs(offset.value) / (width * 1.5f)).coerceIn(0.3f, 1f)
        }
}

@Composable
private fun ColumnScope.DiscoverCardBody(
    e: Entry,
    trailerKey: String?,
    compact: Boolean,
    partnerWants: Boolean,
    poster: Modifier,
    onZoom: () -> Unit,
    onSkip: () -> Unit,
) {
    var videoFailed by remember(e.movieId) { mutableStateOf(false) }
    val showVideo = trailerKey != null && !videoFailed
    if (trailerKey != null && !videoFailed) {
        // El tráiler (en silencio) en lugar de la carátula; si YouTube no lo deja reproducir aquí, vuelve la carátula.
        // Ocupa lo que sobra de la tarjeta (en 16:9, centrado) para que el título y la sinopsis siempre se vean completos.
        val frame: @Composable (Modifier) -> Unit = { m ->
            Box(
                m.clip(MaterialTheme.shapes.large).background(androidx.compose.ui.graphics.Color.Black),
                contentAlignment = Alignment.Center,
            ) {
                TrailerPlayer(trailerKey, soundToggle = true, onProblem = { videoFailed = true })
                // Con video, las etiquetas van encima de él para dejarle el espacio de la tarjeta al video.
                Row(Modifier.align(Alignment.TopStart).padding(8.dp), horizontalArrangement = Arrangement.spacedBy(CompactSpacing)) {
                    if (e.dateLabel.isNotBlank()) StatusChip(e.dateLabel)
                    if (e.isUpcoming) UpcomingChip()
                    if (partnerWants) StatusChip("A ${PartnerName.tu} le interesa", accent = MaterialTheme.colorScheme.tertiary)
                }
            }
        }
        if (compact) {
            frame(Modifier.fillMaxWidth().aspectRatio(16f / 9f))
        } else {
            androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
                val w = minOf(maxWidth, maxHeight * (16f / 9f))
                frame(Modifier.align(Alignment.Center).width(w).aspectRatio(16f / 9f))
            }
        }
    } else {
        PosterImage(e.posterPath, "Carátula de ${e.title}", poster, contentScale = ContentScale.Fit, onClick = onZoom)
    }
    Spacer(Modifier.height(if (showVideo) 4.dp else 12.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            e.displayTitle,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onSkip) { Text("Omitir") }
    }
    if (!showVideo) {
        Row(Modifier.padding(vertical = CompactSpacing), horizontalArrangement = Arrangement.spacedBy(CompactSpacing)) {
            if (e.dateLabel.isNotBlank()) StatusChip(e.dateLabel)
            if (e.isUpcoming) UpcomingChip()
            if (partnerWants) StatusChip("A ${PartnerName.tu} le interesa", accent = MaterialTheme.colorScheme.tertiary)
        }
    }
    Text(
        e.overview,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = if (showVideo) 2 else 3,
        overflow = TextOverflow.Ellipsis,
    )
}

// ---- Mis pelis -------------------------------------------------------------

@Composable
fun MineTab(vm: MainViewModel, listState: LazyListState, onOpen: (Entry) -> Unit, onGoSearch: () -> Unit) {
    val filter by vm.mineFilter.collectAsState()
    val sort by vm.mineSort.collectAsState()
    val years by vm.mineYears.collectAsState()
    var showYears by rememberSaveable { mutableStateOf(false) }
    val mine by vm.mine.collectAsState()
    val shown = remember(mine, filter, sort, years) {
        mine.filter { filter.accepts(it) && years.accepts(it.year) }.orderedBy(sort)
    }
    var menuOpen by remember { mutableStateOf(false) }
    val quickBar = rememberQuickBar(listState)
    // Los mismos filtros arriba de la lista y en la barra que reaparece al deslizar hacia arriba.
    val mineChips: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(CompactSpacing)) {
            ChipRow(MineFilter.entries, filter, { it.label }) { vm.setMineFilter(it) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                RefineChip(years?.label() ?: "Años", years != null, Icons.Default.CalendarMonth) { showYears = true }
                if (years != null) {
                    TextButton(onClick = { vm.setMineYears(null) }) { Text("Limpiar") }
                }
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
    LazyColumn(
        Modifier.fillMaxSize().nestedScroll(quickBar.connection),
        state = listState,
        contentPadding = screenContentPadding(),
        verticalArrangement = Arrangement.spacedBy(ItemSpacing),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(CompactSpacing)) {
                mineChips()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${shown.size} " + if (shown.size == 1) "película" else "películas",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    androidx.compose.foundation.layout.Box {
                        TextButton(onClick = { menuOpen = true }) {
                            Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = null)
                            Spacer(Modifier.padding(horizontal = 4.dp))
                            Text("Orden: ${sort.label}")
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            MineSort.entries.forEach { s ->
                                DropdownMenuItem(
                                    text = { Text(s.label) },
                                    onClick = { vm.setMineSort(s); menuOpen = false },
                                    leadingIcon = if (s == sort) {
                                        { Icon(Icons.Default.Check, contentDescription = "Seleccionado") }
                                    } else null,
                                )
                            }
                        }
                    }
                }
            }
        }
        if (shown.isEmpty()) {
            item {
                EmptyState(
                    title = if (mine.isEmpty()) "Tu lista está vacía" else "Nada con este filtro",
                    message = if (mine.isEmpty()) {
                        "Marca las que quieres ver y las que ya viste y te gustaron: aparecerán aquí."
                    } else {
                        "Prueba con otro filtro para ver el resto de tu lista."
                    },
                    actionLabel = if (mine.isEmpty()) "Buscar películas" else null,
                    actionIcon = Icons.Default.Search,
                    onAction = if (mine.isEmpty()) onGoSearch else null,
                )
            }
        } else {
            itemsIndexed(shown, key = { _, e -> e.movieId }) { index, e ->
                MovieCard(
                    e, e, onOpen = { onOpen(e) },
                    onWant = { vm.toggleWant(e) },
                    onLiked = { vm.toggleLiked(e) },
                    onDislike = { vm.toggleDislike(e) },
                    onRecommend = { vm.requestRecommend(e) },
                    modifier = Modifier.animateItem().entrance(index, e.movieId),
                )
            }
        }
    }
    QuickBarOverlay(quickBar) { mineChips() }
    }

    if (showYears) {
        YearFilterSheet(years, onApply = vm::setMineYears, onDismiss = { showYears = false })
    }
}

// ---- Juntos ----------------------------------------------------------------

private enum class TogetherSheet { None, Import, Join }

/** Qué lista de Juntos se ve: todas por separado, o solo una. */
private enum class TogetherView { All, Match, Mine, Partner }

/** Dos pantallas separadas dentro de Juntos: lo de ustedes y lo de Chuba y Pepa. */
private enum class TogetherSection(val label: String) { Us("Nosotros"), Pets("Chuba y Pepa") }
private enum class Confirm { None, Leave, ClearPartner }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TogetherTab(vm: MainViewModel, listState: LazyListState, onOpen: (Entry) -> Unit) {
    val matches by vm.matches.collectAsState()
    val partner by vm.partner.collectAsState()
    val mine by vm.mine.collectAsState()
    val room by vm.room.collectAsState()
    val profile by vm.profile.collectAsState()
    val syncError by vm.syncError.collectAsState()
    val hasProfile = profile != null
    val connected = room != null || hasProfile
    val availableIds by vm.availability.all.collectAsState()
    val byId = remember(mine) { mine.associateBy { it.movieId } }
    var sheet by rememberSaveable { mutableStateOf(TogetherSheet.None) }
    var showMood by rememberSaveable { mutableStateOf(false) }
    var confirm by rememberSaveable { mutableStateOf(Confirm.None) }
    val context = LocalContext.current
    val refreshing by vm.refreshing.collectAsState()
    val pullState = rememberPullToRefreshState()

    // Si un arrastre queda a medias (p. ej. lo toma otro desplazamiento), la flecha no debe quedar pegada.
    LaunchedEffect(pullState, refreshing, listState) {
        if (refreshing) return@LaunchedEffect
        snapshotFlow { listState.isScrollInProgress }.collect { moving ->
            if (!moving) {
                delay(250)
                if (!listState.isScrollInProgress && pullState.distanceFraction > 0f) pullState.animateToHidden()
            }
        }
    }

    val recs by vm.recommendations.collectAsState()
    var petShown by rememberSaveable { mutableStateOf("") }
    val petSelected = com.peli.app.data.Pet.entries.firstOrNull { it.name == petShown }
    val petMap by vm.petPicks.collectAsState()
    val petLoading by vm.petLoading.collectAsState()
    val petList = petSelected?.let { petMap[it] }.orEmpty()
    val petRecList by vm.petRecs.collectAsState()
    LaunchedEffect(Unit) { vm.refreshPetRecs() }
    val both = remember(matches) { matches.filter { it.both } }
    val onlyMine = remember(matches) { matches.filter { !it.both && it.iWant } }
    val onlyPartner = remember(matches) { matches.filter { !it.both && !it.iWant } }
    var view by rememberSaveable { mutableStateOf(TogetherView.All) }
    var section by rememberSaveable { mutableStateOf(TogetherSection.Us) }
    // Al entrar a «Chuba y Pepa» siempre hay una elegida (su lista y su perfil van juntos).
    LaunchedEffect(section) {
        if (section == TogetherSection.Pets && petShown.isEmpty()) {
            petShown = com.peli.app.data.Pet.Chuba.name
            vm.loadPetPicks(com.peli.app.data.Pet.Chuba)
        }
    }
    fun mineOrNew(m: Match) = byId[m.entry.movieId] ?: m.entry.asUnmarked(OWNER_ME)

    PullToRefreshBox(
        isRefreshing = refreshing,
        onRefresh = vm::refreshSync,
        state = pullState,
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = pullState,
                isRefreshing = refreshing,
                modifier = Modifier.align(Alignment.TopCenter),
                containerColor = MaterialTheme.colorScheme.surface,
                color = MaterialTheme.colorScheme.primary,
            )
        },
    ) {
        LazyColumn(
            Modifier.fillMaxSize(),
            state = listState,
            contentPadding = screenContentPadding(),
            verticalArrangement = Arrangement.spacedBy(ItemSpacing),
        ) {
            item(key = "foto") {
                Box(Modifier.fillMaxWidth().height(190.dp).clip(MaterialTheme.shapes.extraLarge)) {
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(com.peli.app.R.drawable.foto_sofa),
                        contentDescription = null,
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            item(key = "seccion") {
                ChipRow(TogetherSection.entries, section, { it.label }) { section = it }
            }
            if (section == TogetherSection.Pets) {
            // Recomendaciones al azar de Chuba y Pepa durante la semana.
            if (petRecList.isNotEmpty()) item(key = "pet-recs") {
                Column(verticalArrangement = Arrangement.spacedBy(ItemSpacing)) {
                    Text("Te recomiendan Chuba y Pepa", style = MaterialTheme.typography.titleLarge)
                    petRecList.take(3).forEach { r ->
                        val pet = r.petEnum
                        GlassCard(onClick = { onOpen(r.toEntry()) }, onClickLabel = "Ver ${r.title}") {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val pics = Stickers.of(pet)
                                androidx.compose.foundation.Image(
                                    painter = androidx.compose.ui.res.painterResource(pics[Math.floorMod(r.movieId, pics.size)]),
                                    contentDescription = null,
                                    modifier = Modifier.size(88.dp),
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("${pet.label} te recomienda", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                    Text(r.title, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${r.score}/10 · ${r.reason}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    androidx.compose.foundation.layout.Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                                        GradientButton("Quiero verla", { vm.toggleWant(byId[r.movieId] ?: r.toEntry()); vm.dismissPetRec(r) }, Modifier.fillMaxWidth())
                                        TonalButton("Descartar", { vm.dismissPetRec(r) }, Modifier.fillMaxWidth())
                                    }
                                }
                            }
                        }
                    }
                }
            }
            // Gustos de Chuba y Pepa: para cuando las películas propias aburren. Una elegida a la vez.
            item(key = "mascotas") {
                Column(verticalArrangement = Arrangement.spacedBy(ItemSpacing)) {
                    Text("Cine con Chuba y Pepa", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Lo que verían si ellas eligieran.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    ChipRow(com.peli.app.data.Pet.entries, petSelected ?: com.peli.app.data.Pet.Chuba, { it.label }) { p ->
                        petShown = p.name
                        vm.loadPetPicks(p)
                    }
                    PetProfileCard(petSelected ?: com.peli.app.data.Pet.Chuba, open = true, onClick = {})
                }
            }
            petSelected?.let { pet ->
                if (petLoading && petList.isEmpty()) item(key = "mascota-carga") {
                    Box(Modifier.fillMaxWidth().padding(vertical = SectionSpacing), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                }
                itemsIndexed(petList, key = { _, pv -> "mascota-${pet.name}-${pv.first.movieId}" }) { index, pv ->
                    val e = pv.first
                    MovieCard(
                        e, byId[e.movieId], onOpen = { onOpen(e) },
                        onWant = { vm.toggleWant(byId[e.movieId] ?: e) },
                        onLiked = { vm.toggleLiked(byId[e.movieId] ?: e) },
                        onDislike = { vm.toggleDislike(byId[e.movieId] ?: e) },
                        badge = "${pet.label}: ${pv.second.score}/10 · ${pv.second.reason}",
                        onRecommend = { vm.requestRecommend(e) },
                        modifier = Modifier.animateItem().entrance(index, e.movieId),
                    )
                }
                if (petList.isNotEmpty()) item(key = "mascota-mas") {
                    TonalButton("Ver otras de ${pet.label}", { vm.loadPetPicks(pet, more = true) }, Modifier.fillMaxWidth())
                }
            }
            }
            if (section == TogetherSection.Us) {
            item(key = "ver-una-peli") {
                GradientButton("Ver una peli", { showMood = true }, Modifier.fillMaxWidth(), icon = Icons.Default.Movie)
            }
            // La cuenta, el ID y los amigos viven en Ajustes; aquí solo se avisa dónde.
            if (vm.googleAvailable && !hasProfile) item {
                Text(
                    "Para conectar con amigos usando tu cuenta, entra a Ajustes (arriba a la derecha).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (recs.isNotEmpty()) item(key = "recomendaciones") {
                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(ItemSpacing)) {
                        Text("Te recomendaron", style = MaterialTheme.typography.titleMedium)
                        recs.forEach { r ->
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    "${r.from_name} te recomendó «${r.title}»" + if (r.year.isNotBlank()) " (${r.year})" else "",
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                                androidx.compose.foundation.layout.Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GradientButton("Quiero verla", { vm.wantRecommended(r) }, Modifier.fillMaxWidth())
                                    TonalButton("Descartar", { vm.dismissRecommendation(r) }, Modifier.fillMaxWidth())
                                }
                            }
                        }
                    }
                }
            }
            if (!vm.googleAvailable || !hasProfile) item {
                GlassCard {
                    when {
                        !vm.cloudAvailable -> {
                            Text("Lista de ${PartnerName.tu}", style = MaterialTheme.typography.titleMedium)
                            Text(
                                if (partner.isEmpty()) "Aún no la importas." else "${partner.size} películas importadas.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(ItemSpacing))
                            Row(horizontalArrangement = Arrangement.spacedBy(CompactSpacing)) {
                                GradientButton("Importar lista", { sheet = TogetherSheet.Import }, Modifier.weight(1f), icon = Icons.Default.Download)
                                if (partner.isNotEmpty()) TonalButton("Borrar", { confirm = Confirm.ClearPartner })
                            }
                        }
                        room == null -> {
                            Text("Conecta con ${PartnerName.tu}", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Creen una sala o únanse con un código. Cuando a los dos les interese la misma película, será un match.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(ItemSpacing))
                            Row(horizontalArrangement = Arrangement.spacedBy(CompactSpacing)) {
                                GradientButton("Crear sala", vm::createRoom, Modifier.weight(1f), icon = Icons.Default.Group)
                                TonalButton("Tengo un código", { sheet = TogetherSheet.Join }, Modifier.weight(1f))
                            }
                        }
                        else -> {
                            Text("Sala ${RoomCodes.format(room!!)}", style = MaterialTheme.typography.titleMedium)
                            Text(
                                when {
                                    syncError != null -> "No se pudo sincronizar: $syncError"
                                    partner.isEmpty() -> "Esperando a ${PartnerName.tu}… compárteles el código."
                                    else -> "Conectados · ${PartnerName.tu} tiene ${partner.size} películas marcadas."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (syncError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(ItemSpacing))
                            Row(horizontalArrangement = Arrangement.spacedBy(CompactSpacing)) {
                                GradientButton(
                                    "Compartir código",
                                    {
                                        val send = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, vm.roomShareText())
                                        }
                                        context.startActivity(Intent.createChooser(send, "Invitar a ${PartnerName.tu}"))
                                    },
                                    Modifier.weight(1f),
                                    icon = Icons.Default.Share,
                                )
                                TonalButton("Salir", { confirm = Confirm.Leave })
                            }
                        }
                    }
                }
            }
            when {
                matches.isEmpty() -> item {
                    EmptyState(
                        title = if (connected && partner.isEmpty()) "Esperando a ${PartnerName.tu}" else "Aún no hay matches",
                        message = if (connected) {
                            "Cuando los dos marquen «Quiero verla» en la misma película, aparecerá aquí con un match."
                        } else {
                            "Conéctate con ${PartnerName.tu} y marquen películas con «Quiero verla»."
                        },
                        icon = Icons.Default.Group,
                    )
                }
                else -> {
                    item(key = "vista") {
                        ChipRow(TogetherView.entries, view, { v ->
                            when (v) {
                                TogetherView.All -> "Todas (${matches.size})"
                                TogetherView.Match -> "Match (${both.size})"
                                TogetherView.Mine -> "Yo quiero (${onlyMine.size})"
                                TogetherView.Partner -> "Quiere ${PartnerName.cap} (${onlyPartner.size})"
                            }
                        }) { view = it }
                    }
                    fun LazyListScope.cards(list: List<Match>, badge: (Match) -> String) {
                        itemsIndexed(list, key = { _, m -> m.entry.movieId }) { index, m ->
                            MovieCard(
                                m.entry, byId[m.entry.movieId], onOpen = { onOpen(m.entry) },
                                onWant = { vm.toggleWant(mineOrNew(m)) },
                                onLiked = { vm.toggleLiked(mineOrNew(m)) },
                                onDislike = { vm.toggleDislike(mineOrNew(m)) },
                                badge = badge(m),
                                onRecommend = { vm.requestRecommend(m.entry) },
                                available = m.entry.movieId in availableIds,
                                onAvailable = { vm.availability.toggle(m.entry.movieId) },
                                modifier = Modifier.animateItem().entrance(index, m.entry.movieId),
                            )
                        }
                    }
                    val sections = listOf(
                        Triple(TogetherView.Match, "Las queremos ver los dos (${both.size})", both),
                        Triple(TogetherView.Mine, "Las quiero ver yo (${onlyMine.size})", onlyMine),
                        Triple(TogetherView.Partner, "Las quiere ver ${PartnerName.tu} (${onlyPartner.size})", onlyPartner),
                    )
                    val shown = sections.filter { (kind, _, list) -> list.isNotEmpty() && (view == TogetherView.All || view == kind) }
                    if (shown.isEmpty()) {
                        item(key = "vacio") {
                            EmptyState(
                                title = "Aquí no hay nada todavía",
                                message = when (view) {
                                    TogetherView.Match -> "Cuando los dos marquen «Quiero verla» en la misma película, aparecerá aquí."
                                    TogetherView.Mine -> "Las que tú quieres ver y ${PartnerName.tu} no (o ya vio) aparecen aquí."
                                    else -> "Las que quiere ver ${PartnerName.tu} y tú no (o ya viste) aparecen aquí."
                                },
                                icon = Icons.Default.Group,
                            )
                        }
                    }
                    shown.forEach { (kind, title, list) ->
                        item(key = "titulo-${kind.name}") { Text(title, style = MaterialTheme.typography.titleLarge) }
                        cards(list) {
                            when (kind) {
                                TogetherView.Match -> "Les interesa a las dos"
                                TogetherView.Mine -> "Te interesa a ti"
                                else -> "Le interesa a ${PartnerName.tu}"
                            }
                        }
                    }
                }
            }
            }
        }
        // Con una perrita elegida, al bajar por su lista sus calcomanías se quedan arriba.
        val pinPet by remember {
            derivedStateOf { listState.layoutInfo.visibleItemsInfo.none { it.key == "mascotas" } && listState.firstVisibleItemIndex > 0 }
        }
        androidx.compose.animation.AnimatedVisibility(
            visible = section == TogetherSection.Pets && petSelected != null && pinPet,
            modifier = Modifier.align(Alignment.TopCenter),
            enter = androidx.compose.animation.slideInVertically { -it } + androidx.compose.animation.fadeIn(),
            exit = androidx.compose.animation.slideOutVertically { -it } + androidx.compose.animation.fadeOut(),
        ) {
            val pinned = petSelected ?: com.peli.app.data.Pet.Chuba
            androidx.compose.material3.Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RotatingSticker(Stickers.of(pinned), Modifier.size(84.dp), periodMs = 9_000, offset = 1)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(pinned.label, style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Lo que le gusta a ${pinned.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }

    if (showMood) {
        val moodLibrary by vm.mood.library.collectAsState()
        val moodLoading by vm.mood.loading.collectAsState()
        androidx.compose.runtime.LaunchedEffect(Unit) { vm.mood.load() }
        // Además de las candidatas de Juntos, las que ya tengo en el servidor aunque nadie las haya marcado.
        val extras = remember(moodLibrary, mine, partner, matches) { com.peli.app.data.libraryExtras(moodLibrary, mine, partner, matches) }
        MoodSheet(matches + extras, availableIds, onOpen, loading = moodLoading, onDismiss = { showMood = false })
    }
    when (sheet) {
        TogetherSheet.Import -> CodeSheet(
            title = "Importar lista de ${PartnerName.tu}",
            help = "Pega el código que te compartió desde \"Mis pelis\".",
            field = "Código",
            action = "Importar",
            minLines = 3,
            keyboardOptions = KeyboardOptions.Default,
            onDismiss = { sheet = TogetherSheet.None },
            onSubmit = vm::importCode,
        )
        TogetherSheet.Join -> CodeSheet(
            title = "Unirme a la sala de ${PartnerName.mi}",
            help = "Escribe el código de 10 letras y números que te compartió.",
            field = "Código de sala",
            action = "Unirme",
            minLines = 1,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                keyboardType = KeyboardType.Ascii,
                imeAction = ImeAction.Done,
            ),
            onDismiss = { sheet = TogetherSheet.None },
            onSubmit = vm::joinRoom,
        )
        TogetherSheet.None -> Unit
    }

    when (confirm) {
        Confirm.Leave -> ConfirmDialog(
            title = "¿Salir de la sala?",
            text = "Dejarás de sincronizar con ${PartnerName.tu} y ya no verán los matches. Tus películas se conservan en este teléfono.",
            confirmLabel = "Salir",
            onConfirm = { confirm = Confirm.None; vm.leaveRoom() },
            onDismiss = { confirm = Confirm.None },
        )
        Confirm.ClearPartner -> ConfirmDialog(
            title = "¿Borrar la lista de ${PartnerName.tu}?",
            text = "Se quitará la lista importada y los matches con ella. Puedes volver a importarla cuando quieras.",
            confirmLabel = "Borrar",
            onConfirm = { confirm = Confirm.None; vm.clearPartner() },
            onDismiss = { confirm = Confirm.None },
        )
        Confirm.None -> Unit
    }
}

@Composable
private fun ConfirmDialog(
    title: String,
    text: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirmLabel, color = scheme.error) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
        containerColor = scheme.surface,
        titleContentColor = scheme.onSurface,
        textContentColor = scheme.onSurfaceVariant,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CodeSheet(
    title: String,
    help: String,
    field: String,
    action: String,
    minLines: Int,
    keyboardOptions: KeyboardOptions,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var code by rememberSaveable { mutableStateOf("") }
    fun submit() {
        if (code.isBlank()) return
        onSubmit(code)
        scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = SheetShape,
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            // imePadding: el campo y el botón suben con el teclado y no quedan tapados.
            Modifier.padding(horizontal = ScreenHorizontalPadding).padding(bottom = SectionSpacing).imePadding(),
            verticalArrangement = Arrangement.spacedBy(ItemSpacing),
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            Text(help, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            PeliTextField(
                code, { code = it }, field,
                singleLine = minLines == 1, minLines = minLines, onClear = { code = "" },
                keyboardOptions = keyboardOptions,
                keyboardActions = KeyboardActions(onDone = { submit() }),
            )
            GradientButton(action, { submit() }, Modifier.fillMaxWidth(), icon = Icons.Default.Download, enabled = code.isNotBlank())
        }
    }
}
