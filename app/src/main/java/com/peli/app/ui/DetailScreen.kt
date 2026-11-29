package com.peli.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.filled.Share
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import android.content.Intent
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import android.net.Uri
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import com.peli.app.data.Trailers
import com.peli.app.log.AppLog
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.peli.app.data.Entry
import com.peli.app.ui.components.GlassCard
import com.peli.app.ui.components.GradientButton
import com.peli.app.ui.components.ItemSpacing
import com.peli.app.ui.components.PosterImage
import com.peli.app.ui.components.PosterViewer
import com.peli.app.ui.components.ScreenHorizontalPadding
import com.peli.app.ui.components.SectionSpacing
import com.peli.app.ui.components.StatusChip
import com.peli.app.ui.components.TonalButton
import com.peli.app.ui.components.UpcomingChip
import com.peli.app.ui.components.sharedPoster
import com.peli.app.ui.components.sharedTitle

@Composable
fun DetailScreen(entry: Entry, mine: Entry?, vm: MainViewModel, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val scheme = MaterialTheme.colorScheme
    val want = mine?.watchlist == true
    val liked = mine?.liked == true
    val seen = mine?.seen == true
    val wantOwn = mine?.wantOwn == true
    val disliked = mine?.disliked == true
    var zoomed by remember { mutableStateOf(false) }
    val sources by vm.detail.sources.collectAsState()
    val insights by vm.detail.insights.collectAsState()
    val partner by vm.partner.collectAsState()
    val partnerEntry = remember(partner, entry.movieId) { partner.firstOrNull { it.movieId == entry.movieId } }
    val friendList by vm.friends.collectAsState()
    val activeFriendId by vm.activeFriend.collectAsState()
    val partnerName = if (PartnerName.base != com.peli.app.data.PartnerText.DEFAULT) PartnerName.cap
        else friendList.firstOrNull { it.friend_id == activeFriendId }?.username ?: PartnerName.miCap
    LaunchedEffect(entry.movieId) { vm.detail.loadInsights(entry.movieId); vm.detail.loadFacts(entry.movieId) }
    val allFacts by vm.detail.facts.collectAsState()
    val trailers by vm.detail.trailers.collectAsState()
    val pager = rememberPagerState(pageCount = { 2 })
    // El tráiler se pide al deslizar el cartel (página 2) y se quita al volver, para que deje de sonar.
    LaunchedEffect(pager.currentPage) { if (pager.currentPage == 1) vm.detail.loadTrailer(entry.movieId) }

    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    // Con el tráiler a la vista el video queda fijo arriba (se lee la ficha mientras se sigue viendo); con el cartel, se va con el scroll.
    val trailerMode = pager.currentPage == 1

    BoxWithConstraints(Modifier.fillMaxSize()) {
        // Con el tráiler, el video queda debajo de la barra de estado (no se mezcla con la hora ni los íconos).
        val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val headerHeight by animateDpAsState(
            if (trailerMode) maxWidth * 9 / 16 + statusTop else maxWidth * 3 / 2,
            tween(250),
            label = "headerHeight",
        )
        Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
            Spacer(Modifier.height(headerHeight))
            Column(
                Modifier.padding(horizontal = ScreenHorizontalPadding, vertical = SectionSpacing),
                verticalArrangement = Arrangement.spacedBy(SectionSpacing),
            ) {
                GlassCard {
                    Text(entry.displayTitle, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.sharedTitle(entry.movieId))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (entry.dateLabel.isNotBlank()) StatusChip(entry.dateLabel)
                        if (entry.isUpcoming) UpcomingChip()
                    }
                    Text(
                        entry.overview.ifBlank { "Sin descripción" },
                        style = MaterialTheme.typography.bodyLarge,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = ItemSpacing),
                    )
                }
                RatingsSection(
                    state = insights[entry.movieId],
                    sources = sources,
                    tmdbFallback = entry.rating?.takeIf { it > 0 },
                    myRating = mine?.myRating ?: 0,
                    partnerName = partnerName,
                    partner = partnerEntry,
                    hasPartner = partner.isNotEmpty(),
                    omdbAvailable = vm.detail.omdbAvailable,
                    onRate = { vm.setMyRating(mine ?: entry, it) },
                    onRetry = { vm.detail.loadInsights(entry.movieId, force = true) },
                )
                val awardLines = remember(allFacts[entry.movieId]) { com.peli.app.data.Awards.summary(allFacts[entry.movieId]) }
                if (awardLines.isNotEmpty()) {
                    var showAwards by remember(entry.movieId) { mutableStateOf(false) }
                    GlassCard(onClick = {
                        showAwards = true
                        vm.awards.load(entry, allFacts[entry.movieId]?.imdbId)
                    }, onClickLabel = "Ver el detalle de premios y nominaciones") {
                        Text("Premios", style = MaterialTheme.typography.titleMedium)
                        awardLines.forEach {
                            Text(it, style = MaterialTheme.typography.bodyLarge, color = scheme.onSurfaceVariant)
                        }
                        Text("Toca para ver el detalle", style = MaterialTheme.typography.labelMedium, color = scheme.primary, modifier = Modifier.padding(top = 4.dp))
                    }
                    if (showAwards) AwardsDialog(entry, vm, awardLines) { showAwards = false }
                }
                GlassCard {
                    Text("Chuba y Pepa opinan", style = MaterialTheme.typography.titleMedium)
                    com.peli.app.data.Pet.entries.forEach { pet ->
                        val v = remember(entry.movieId, pet, allFacts[entry.movieId]) { com.peli.app.data.PetTaste.score(pet, entry, allFacts[entry.movieId]?.keywords.orEmpty()) }
                        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            val pics = Stickers.of(pet)
                            androidx.compose.foundation.Image(
                                painter = androidx.compose.ui.res.painterResource(pics[Math.floorMod(entry.movieId, pics.size)]),
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                            )
                            Column(Modifier.padding(start = 12.dp)) {
                                Text("${pet.label} · ${v.score}/10", style = MaterialTheme.typography.titleSmall)
                                Text(v.reason, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                ReviewsSection(insights[entry.movieId], sources)
                allFacts[entry.movieId]?.let { f ->
                    if (f.director != null || f.actors.isNotEmpty()) {
                        GlassCard {
                            f.director?.let { d ->
                                Text("Dirección", style = MaterialTheme.typography.titleMedium)
                                Text(d, style = MaterialTheme.typography.bodyLarge, color = scheme.onSurfaceVariant)
                            }
                            if (f.actors.isNotEmpty()) {
                                Text(
                                    "Reparto",
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(top = if (f.director != null) ItemSpacing else 0.dp),
                                )
                                Text(f.actors.joinToString(", "), style = MaterialTheme.typography.bodyLarge, color = scheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(ItemSpacing)) {
                    val availableAll by vm.availability.all.collectAsState()
                    val serverIds by vm.server.ids.collectAsState()
                    val sharedIds by vm.server.shared.collectAsState()
                    if (entry.movieId in availableAll) {
                        // Dice de dónde viene lo de «disponible» y, si está en tu servidor, con qué nombre lo tiene Jellyfin.
                        val serverNames by vm.server.names.collectAsState()
                        com.peli.app.ui.components.StatusChip(
                            when {
                                entry.movieId in serverIds ->
                                    serverNames[entry.movieId]?.takeIf { it.isNotBlank() }?.let { "En tu servidor como «$it»" } ?: "En tu servidor"
                                entry.movieId in sharedIds -> "En la biblioteca compartida de tu amigo"
                                else -> "Marcada como disponible"
                            },
                            accent = scheme.secondary,
                        )
                    }
                    GradientButton(
                        if (want) "En mi lista para ver" else "Quiero verla",
                        { vm.toggleWant(mine ?: entry) },
                        Modifier.fillMaxWidth(),
                        icon = if (want) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                    )
                    // Para conseguirla y guardarla en el servidor: no depende de si ya la vi. Si ya está disponible no hace falta.
                    if (wantOwn || entry.movieId !in availableAll) {
                        TonalButton(
                            if (wantOwn) "En mi lista para tener" else "Quiero tenerla",
                            { vm.toggleOwn(mine ?: entry) },
                            Modifier.fillMaxWidth(),
                            icon = Icons.Default.Download,
                        )
                    }
                    TonalButton(
                        if (liked) "La vi y me gustó" else "Ya la vi y me gustó",
                        { vm.toggleLiked(mine ?: entry) },
                        Modifier.fillMaxWidth(),
                        icon = Icons.Default.ThumbUp,
                    )
                    if (!liked) {
                        TonalButton(
                            if (seen) "La vi (sin opinión)" else "Ya la vi, sin opinión",
                            { vm.toggleSeen(mine ?: entry) },
                            Modifier.fillMaxWidth(),
                            icon = Icons.Default.Check,
                        )
                    }
                    TonalButton(
                        if (disliked) "Marcada como no me gusta" else "No me gusta",
                        { vm.toggleDislike(mine ?: entry) },
                        Modifier.fillMaxWidth(),
                        icon = Icons.Default.ThumbDown,
                    )
                    val searchTemplate by vm.links.template.collectAsState()
                    // Se busca por el título en inglés (de TMDB); mientras no llega, el original o el que se muestra. Con el año si el enlace lo pide.
                    val englishTitles by vm.links.englishTitles.collectAsState()
                    LaunchedEffect(entry.movieId) { vm.links.loadEnglish(entry.movieId) }
                    val searchTitle = englishTitles[entry.movieId]
                        ?: (entry.originalTitle ?: mine?.originalTitle)?.takeIf { it.isNotBlank() } ?: entry.title
                    val searchUrl = remember(searchTemplate, searchTitle, entry.year) { com.peli.app.data.SearchLink.build(searchTemplate, searchTitle, entry.year) }
                    if (searchUrl != null) {
                        val ctx = LocalContext.current
                        TonalButton(
                            "Buscar en ${com.peli.app.data.SearchLink.host(searchTemplate) ?: "el enlace"}",
                            { runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(searchUrl)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } },
                            Modifier.fillMaxWidth(),
                            icon = Icons.Default.Search,
                        )
                    }
                    TonalButton(
                        "Recomendar a un amigo",
                        { vm.requestRecommend(entry) },
                        Modifier.fillMaxWidth(),
                        icon = Icons.Default.Share,
                    )
                }
                Box(Modifier.height(32.dp))
            }
        }
        // Encabezado (cartel / tráiler): va encima del contenido; solo con el tráiler se queda fijo.
        Box(
            Modifier
                .fillMaxWidth()
                .height(headerHeight)
                .graphicsLayer { translationY = if (trailerMode) 0f else -scroll.value.toFloat() }
                .draggable(
                    orientation = Orientation.Vertical,
                    state = rememberDraggableState { delta -> scope.launch { scroll.scrollBy(-delta) } },
                )
                .sharedPoster(entry.movieId),
        ) {
            HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
                if (page == 0) {
                    PosterImage(
                        path = entry.posterPath,
                        contentDescription = "Carátula de ${entry.title}",
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
                        onClick = { zoomed = true },
                    )
                } else {
                    TrailerPage(
                        state = trailers[entry.movieId],
                        active = pager.currentPage == 1,
                        topInset = statusTop,
                        onRetry = { vm.detail.loadTrailer(entry.movieId, force = true) },
                    )
                }
            }
            // Puntos de página (arriba con el tráiler, para no tapar sus controles) y pista de que se puede deslizar.
            Column(
                Modifier.align(if (trailerMode) Alignment.TopCenter else Alignment.BottomCenter).padding(vertical = if (trailerMode) 10.dp else 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (pager.currentPage == 0) {
                    Surface(shape = RoundedCornerShape(50), color = Color.Black.copy(alpha = 0.55f)) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Text("Desliza para ver el tráiler", style = MaterialTheme.typography.labelMedium, color = Color.White)
                        }
                    }
                    Box(Modifier.height(8.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(2) { i ->
                        Box(
                            Modifier.size(7.dp).clip(CircleShape)
                                .background(if (i == pager.currentPage) Color.White else Color.White.copy(alpha = 0.4f)),
                        )
                    }
                }
            }
        }
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .statusBarsPadding()
                .padding(12.dp)
                .clip(CircleShape)
                .background(scheme.surface.copy(alpha = 0.6f))
                .align(Alignment.TopStart),
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
        }
        if (zoomed) PosterViewer(entry.posterPath, entry.title) { zoomed = false }
    }
}

/** Página del tráiler: se reproduce aquí mismo (reproductor de YouTube incrustado). */
@Composable
private fun TrailerPage(state: com.peli.app.ui.features.TrailerState?, active: Boolean, topInset: androidx.compose.ui.unit.Dp, onRetry: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(Color.Black).padding(top = topInset),
        contentAlignment = Alignment.Center,
    ) {
        when (state) {
            null, com.peli.app.ui.features.TrailerState.Loading -> CircularProgressIndicator(color = Color.White)
            com.peli.app.ui.features.TrailerState.None -> Text(
                "Esta película no tiene tráiler disponible.",
                color = Color.White,
                modifier = Modifier.padding(24.dp),
            )
            is com.peli.app.ui.features.TrailerState.Failed -> Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                Text("No se pudo cargar el tráiler.", color = Color.White)
                Box(Modifier.height(8.dp))
                TonalButton("Reintentar", onRetry)
            }
            is com.peli.app.ui.features.TrailerState.Ready -> {
                if (active) TrailerPlayer(state.key)
            }
        }
    }
}

/**
 * Reproductor de YouTube dentro de la app. Si YouTube no deja reproducir ese video aquí (el dueño lo prohíbe fuera de
 * YouTube), se explica y solo entonces se ofrece abrirlo en YouTube.
 */
@Composable
internal fun TrailerPlayer(key: String, startMuted: Boolean = false, soundToggle: Boolean = false, onProblem: (() -> Unit)? = null) {
    val context = LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    var problem by remember(key) { mutableStateOf<String?>(null) }
    LaunchedEffect(problem) { if (problem != null) onProblem?.invoke() }
    if (problem != null) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
            Text(problem.orEmpty(), color = Color.White)
            Box(Modifier.height(12.dp))
            TonalButton(
                "Abrir en YouTube",
                {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(Trailers.watchUrl(key))).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (e: Exception) {
                        AppLog.w("Tráiler", "no se pudo abrir YouTube", e)
                    }
                },
            )
        }
        return
    }
    // Sin controles de YouTube: solo el video. Un toque pausa o sigue; doble toque a los lados salta 10 s.
    var player by remember(key) { mutableStateOf<YouTubePlayer?>(null) }
    var playing by remember(key) { mutableStateOf(true) }
    var position by remember(key) { mutableStateOf(0f) }
    var duration by remember(key) { mutableStateOf(0f) }
    var hint by remember(key) { mutableStateOf<String?>(null) }
    var muted by remember(key) { mutableStateOf(startMuted) }
    LaunchedEffect(hint) { if (hint != null) { kotlinx.coroutines.delay(700); hint = null } }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
    AndroidView(
        modifier = Modifier.fillMaxWidth(),
        factory = { ctx ->
            YouTubePlayerView(ctx).apply {
                enableAutomaticInitialization = false
                lifecycleOwner.lifecycle.addObserver(this)
                // El botón de pantalla completa no está cableado: se oculta. El origen lo pone la biblioteca (el paquete de la app).
                val options = IFramePlayerOptions.Builder(ctx).controls(0).rel(0).fullscreen(0).ivLoadPolicy(3).ccLoadPolicy(0).build()
                initialize(
                    object : AbstractYouTubePlayerListener() {
                        override fun onReady(youTubePlayer: YouTubePlayer) {
                            player = youTubePlayer
                            if (startMuted) youTubePlayer.mute()
                            youTubePlayer.loadVideo(key, 0f)
                        }

                        override fun onStateChange(youTubePlayer: YouTubePlayer, state: PlayerConstants.PlayerState) {
                            when (state) {
                                PlayerConstants.PlayerState.PLAYING -> playing = true
                                PlayerConstants.PlayerState.PAUSED, PlayerConstants.PlayerState.ENDED -> playing = false
                                else -> {}
                            }
                        }

                        override fun onCurrentSecond(youTubePlayer: YouTubePlayer, second: Float) { position = second }
                        override fun onVideoDuration(youTubePlayer: YouTubePlayer, duration0: Float) { duration = duration0 }

                        override fun onError(youTubePlayer: YouTubePlayer, error: PlayerConstants.PlayerError) {
                            AppLog.w("Tráiler", "YouTube no reprodujo $key: $error")
                            problem = when (error) {
                                PlayerConstants.PlayerError.VIDEO_NOT_PLAYABLE_IN_EMBEDDED_PLAYER ->
                                    "Su dueño no permite reproducir este tráiler fuera de YouTube."
                                PlayerConstants.PlayerError.VIDEO_NOT_FOUND -> "Este tráiler ya no existe en YouTube."
                                PlayerConstants.PlayerError.REQUEST_MISSING_HTTP_REFERER ->
                                    "YouTube rechazó la reproducción dentro de la app."
                                else -> "No se pudo reproducir el tráiler."
                            }
                        }
                    },
                    true,
                    options,
                )
            }
        },
        onRelease = { view ->
            lifecycleOwner.lifecycle.removeObserver(view)
            view.release()
        },
    )
    // Capa transparente que recibe los toques (solo toques: los deslizamientos siguen a la ficha y al carrusel).
    Box(
        Modifier.matchParentSize().pointerInput(key) {
            detectTapGestures(
                onTap = {
                    val p = player ?: return@detectTapGestures
                    if (playing) { p.pause(); hint = "Pausa" } else { p.play(); hint = "Reproducir" }
                },
                onDoubleTap = { at ->
                    val p = player ?: return@detectTapGestures
                    val back = at.x < size.width / 2f
                    val target = (position + if (back) -10f else 10f).coerceIn(0f, if (duration > 0f) duration - 1f else Float.MAX_VALUE)
                    p.seekTo(target)
                    position = target
                    hint = if (back) "−10 s" else "+10 s"
                },
            )
        },
    ) {}
    hint?.let {
        Text(it, color = Color.White, style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(12.dp)).padding(horizontal = 14.dp, vertical = 6.dp))
    }
    if (soundToggle) {
        IconButton(
            onClick = {
                val p = player ?: return@IconButton
                if (muted) p.unMute() else p.mute()
                muted = !muted
            },
            modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp).background(Color.Black.copy(alpha = 0.55f), CircleShape),
        ) {
            Icon(
                if (muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = if (muted) "Activar sonido" else "Silenciar",
                tint = Color.White,
            )
        }
    }
    }
}


/** Detalle de premios y nominaciones: a qué categoría, quién y en qué año (datos de Wikidata). */
@Composable
private fun AwardsDialog(entry: Entry, vm: MainViewModel, summary: List<String>, onDismiss: () -> Unit) {
    val states by vm.awards.details.collectAsState()
    val allFacts by vm.detail.facts.collectAsState()
    val state = states[entry.movieId]
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Premios y nominaciones") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                summary.forEach { Text(it, style = MaterialTheme.typography.bodyMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold) }
                when (state) {
                    null, com.peli.app.ui.features.AwardsState.Loading -> Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text("  Buscando el detalle…", style = MaterialTheme.typography.bodyMedium)
                    }
                    is com.peli.app.ui.features.AwardsState.Failed -> {
                        Text(state.message, style = MaterialTheme.typography.bodyMedium)
                        androidx.compose.material3.TextButton(onClick = { vm.awards.load(entry, allFacts[entry.movieId]?.imdbId, force = true) }) { Text("Reintentar") }
                    }
                    is com.peli.app.ui.features.AwardsState.Ready -> {
                        if (state.rows.isEmpty()) {
                            Text("Wikidata no tiene el detalle de esta película.", style = MaterialTheme.typography.bodyMedium)
                        }
                        listOf(true to "Ganó", false to "Nominada").forEach { (won, label) ->
                            val rows = state.rows.filter { it.won == won }
                            if (rows.isNotEmpty()) {
                                Text("$label (${rows.size})", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
                                rows.forEach { Text("• " + com.peli.app.data.AwardDetails.line(it), style = MaterialTheme.typography.bodyMedium) }
                            }
                        }
                        Text(
                            "Fuente: Wikidata. Puede no incluir todos los premios de los totales de arriba.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }
        },
        confirmButton = { androidx.compose.material3.TextButton(onClick = onDismiss) { Text("Cerrar") } },
    )
}
