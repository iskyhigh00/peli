package com.peli.app.ui.features

import com.peli.app.data.Jellyfin
import com.peli.app.data.JellyfinClient
import com.peli.app.data.JellyfinDiscovery
import com.peli.app.data.JellyfinException
import com.peli.app.data.Repository
import com.peli.app.data.accountMessage
import com.peli.app.data.attempt
import com.peli.app.log.AppLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow

/** Tu servidor Jellyfin: lo que ya tienes ahí cuenta como «disponible». Se busca solo en la red y se actualiza al cambiar de red. */
class ServerFeature(
    private val env: VmEnv,
    private val repo: Repository,
    private val hasSession: () -> Boolean,
    /** Mis amigos aceptados: (id, nombre de usuario). */
    private val friends: () -> List<Pair<String, String>>,
) {
    private val prefs get() = env.peli.jellyfinPrefs

    val url = MutableStateFlow(prefs.url)
    val key = MutableStateFlow(prefs.key)
    val ids = MutableStateFlow(prefs.ids)
    val names = MutableStateFlow(prefs.names)
    val status = MutableStateFlow<String?>(null)

    /** Cuándo se actualizó con el servidor por última vez (milisegundos; 0 = nunca). */
    val lastSync = MutableStateFlow(prefs.syncedAt)

    /** Lo que comparte mi amigo (su servidor): me sirve aunque yo no tenga acceso. */
    val shared = MutableStateFlow(prefs.sharedIds)
    val sharedAt = MutableStateFlow(prefs.sharedAt)
    val sharedStatus = MutableStateFlow<String?>(null)

    /** Resultado de subir mi lista (solo si tengo acceso al servidor). */
    val uploadStatus = MutableStateFlow<String?>(null)

    /** Sube mi lista a mi amigo (solo ids de TMDB). */
    private suspend fun pushShared(mine: Set<Int>) {
        if (!hasSession()) return
        try {
            repo.setLibrary(mine.toList())
            val hora = java.text.SimpleDateFormat("dd/MM HH:mm", java.util.Locale("es")).format(java.util.Date())
            uploadStatus.value = "Tu lista (${mine.size} películas) está compartida con tus amigos. Subida $hora."
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLog.w("Jellyfin", "no se pudo compartir la lista", e)
            uploadStatus.value = "No se pudo compartir tu lista: ${e.accountMessage()}"
        }
    }

    /** Baja las listas de los servidores de mis amigos aceptados (no depende de cuál esté «activo»). */
    private suspend fun pullShared(quietIfEmpty: Boolean = false) {
        if (!hasSession()) {
            if (!quietIfEmpty) sharedStatus.value = "Inicia sesión (Cuenta y pareja) para recibir la biblioteca de tu amigo."
            return
        }
        val mine = friends()
        if (mine.isEmpty()) {
            if (!quietIfEmpty) sharedStatus.value = "No hay amigos aceptados todavía: agrégalo en Cuenta y pareja."
            return
        }
        try {
            val all = HashSet<Int>()
            val names = ArrayList<String>()
            for ((id, name) in mine) {
                val row = repo.library(id)
                if (row != null && row.tmdb_ids.isNotEmpty()) {
                    all += row.tmdb_ids
                    names += "@$name"
                }
            }
            if (all.isNotEmpty()) {
                shared.value = all
                prefs.sharedIds = all
                val now = System.currentTimeMillis()
                sharedAt.value = now
                prefs.sharedAt = now
                sharedStatus.value = "Biblioteca de ${names.joinToString(", ")}: ${all.size} películas."
            } else {
                sharedStatus.value = if (quietIfEmpty) null else "${mine.joinToString(", ") { "@" + it.second }} todavía no comparte su biblioteca."
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLog.w("Jellyfin", "no se pudo traer la lista compartida", e)
            sharedStatus.value = "No se pudo traer la biblioteca compartida: ${e.accountMessage()}"
        }
    }

    private var pulling = false

    /**
     * Baja ya la biblioteca de mis amigos, sin buscar el servidor: es lo único que necesita el teléfono sin clave.
     * Se llama al abrir la app, cuando llega la lista de amigos y en cada ronda automática.
     */
    fun pullSharedAuto() {
        if (pulling) return
        pulling = true
        env.launch(Dispatchers.IO) {
            try { pullShared(quietIfEmpty = true) } finally { pulling = false }
        }
    }

    fun setUrl(v: String) { url.value = v; prefs.url = v }
    fun setKey(v: String) { key.value = v; prefs.key = v }

    private var busy = false
    private var lastTry = 0L

    /**
     * Busca el servidor solo en la red actual (aviso UDP de Jellyfin) y lo consulta, probando también las direcciones
     * escritas a mano (Tailscale, otras redes). Con [manual] avisa del resultado; si no hay conexión deja lo último que supo.
     */
    fun refresh(manual: Boolean) {
        val typed = Jellyfin.baseUrls(url.value)
        val apiKey = key.value.trim()
        if (busy) {
            if (manual) env.message.value = "Ya está conectando…"
            return
        }
        busy = true
        lastTry = System.currentTimeMillis()
        status.value = "Buscando en la red…"
        env.launch(Dispatchers.IO) {
            try {
                // Sin clave no hay nada que buscar en la red: solo se baja lo que comparte mi amigo.
                if (apiKey.isEmpty() && !manual) {
                    status.value = null
                    pullShared(quietIfEmpty = true)
                    return@launch
                }
                // 1) ¿Está en esta red? Si el servidor cambió de IP, se actualiza sola.
                val knownId = prefs.serverId
                val seen = JellyfinDiscovery.find().firstOrNull { knownId.isEmpty() || it.id == null || it.id == knownId }
                if (seen != null) {
                    prefs.found = seen.address
                    if (!seen.id.isNullOrEmpty()) prefs.serverId = seen.id
                    AppLog.i("Jellyfin", "servidor detectado en la red: ${seen.name} ${seen.address}")
                }
                if (apiKey.isEmpty()) {
                    pullShared()
                    if (shared.value.isNotEmpty()) {
                        status.value = "Sin clave de API: se usa la biblioteca de tu amigo."
                        if (manual) env.message.value = "Biblioteca compartida actualizada: ${shared.value.size} películas."
                        return@launch
                    }
                    status.value = if (seen != null) "Servidor detectado: ${seen.name ?: "Jellyfin"} (${seen.address.substringAfter("://")}). Falta la clave de API." else "Sin clave de API."
                    if (manual) env.message.value = sharedStatus.value ?: (if (seen != null) "Encontré tu servidor. Falta la clave de API." else "Sin clave de API.")
                    return@launch
                }
                val bases = (listOf(prefs.found).filter { it.isNotEmpty() } + typed).distinct()
                if (bases.isEmpty()) {
                    pullShared()
                    status.value = "No encontré el servidor en esta red y no hay direcciones guardadas. Se usa lo último que se supo."
                    if (manual) env.message.value = "No encontré tu servidor en esta red."
                    return@launch
                }
                // 2) Se consultan todas las direcciones a la vez y se usa la que responda.
                status.value = "Conectando…"
                val r = attempt { JellyfinClient.items(bases, apiKey) }
                val ok = r.getOrNull()
                if (ok != null) {
                    val (base, items) = ok
                    val byId = Jellyfin.tmdbNames(items.map { it.Name to it.ProviderIds })
                    // Las que no traen número de TMDB se buscan por título y año (una sola vez; queda guardado).
                    val pending = Jellyfin.unmatched(items.map { Triple(it.Name, it.ProductionYear, it.ProviderIds) })
                    val cache = prefs.titleMap.toMutableMap()
                    val toAsk = pending.filter { Jellyfin.titleKey(it) !in cache }
                    if (toAsk.isNotEmpty()) {
                        status.value = "Reconociendo ${toAsk.size} películas por título…"
                        cache.putAll(repo.resolveByTitle(toAsk))
                        prefs.titleMap = cache
                    }
                    val foundNames = LinkedHashMap<Int, String>(byId)
                    for (u in pending) cache[Jellyfin.titleKey(u)]?.takeIf { it > 0 }?.let { foundNames.putIfAbsent(it, u.name) }
                    val found = foundNames.keys.toSet()
                    ids.value = found
                    prefs.ids = found
                    names.value = foundNames
                    prefs.names = foundNames
                    val now = System.currentTimeMillis()
                    prefs.syncedAt = now
                    lastSync.value = now
                    val via = if (base == prefs.found && seen != null) " (detectado en la red)" else ""
                    val byTitle = found.size - byId.size
                    status.value = "Conectado por ${base.substringAfter("://")}$via: ${found.size} películas" +
                        if (byTitle > 0) " (${byId.size} con ID de TMDB y $byTitle reconocidas por título)." else " con ID de TMDB."
                    if (manual) env.message.value = "Servidor conectado: ${found.size} películas."
                    pushShared(found)
                    pullShared(quietIfEmpty = true)
                } else {
                    pullShared(quietIfEmpty = true)
                    AppLog.w("Jellyfin", "no se pudo consultar el servidor", r.exceptionOrNull())
                    val why = (r.exceptionOrNull() as? JellyfinException)?.details
                        ?.joinToString("\n") { (b, reason) -> "• ${b.substringAfter("://")}: $reason" }
                    status.value = "No se pudo conectar. Se usa lo último que se supo." + (why?.let { "\n$it" } ?: "")
                    if (manual) env.message.value = "No se pudo conectar con tu servidor."
                }
            } finally {
                busy = false
            }
        }
    }

    /** Intento automático (al abrir, al volver a la app, cada pocos minutos o al cambiar de red); no insiste si hubo uno hace poco. */
    fun refreshAuto(minGapMs: Long = 20_000) {
        pullSharedAuto()
        if (System.currentTimeMillis() - lastTry < minGapMs) return
        refresh(false)
    }

    private var watching = false
    private val callback = object : android.net.ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: android.net.Network) { refreshAuto(5_000) }
    }

    /** Cuando el teléfono cambia de red (wifi de casa, hotspot, datos…) vuelve a buscar el servidor. */
    fun watchNetwork() {
        if (watching) return
        watching = true
        runCatching {
            env.app.getSystemService(android.net.ConnectivityManager::class.java).registerDefaultNetworkCallback(callback)
        }
    }

    fun release() {
        runCatching {
            if (watching) env.app.getSystemService(android.net.ConnectivityManager::class.java).unregisterNetworkCallback(callback)
        }
    }
}
