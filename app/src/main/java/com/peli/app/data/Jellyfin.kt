package com.peli.app.data

import java.net.URI

/** Parte pura de la conexión con un servidor Jellyfin: arma direcciones y lee los ids de TMDB de sus películas. */
object Jellyfin {
    const val PAGE = 500

    /** «192.168.1.5:8096» -> «http://192.168.1.5:8096»; sin barra final. null si no es una dirección válida. */
    fun baseUrl(raw: String): String? {
        var t = raw.trim()
        if (t.isEmpty()) return null
        if (!t.startsWith("http://", ignoreCase = true) && !t.startsWith("https://", ignoreCase = true)) t = "http://$t"
        t = t.trimEnd('/')
        return runCatching { URI(t).takeIf { it.host != null }?.toString()?.trimEnd('/') }.getOrNull()
    }

    /** Varias direcciones del mismo servidor (casa, Tailscale, hotspot…), una por línea o separadas por coma. */
    fun baseUrls(raw: String): List<String> =
        raw.split('\n', ',', ';', ' ', '\t').mapNotNull { if (it.isBlank()) null else baseUrl(it) }.distinct()

    /** Lo que responde un servidor Jellyfin al aviso «who is JellyfinServer?» (UDP 7359). */
    data class Discovered(val address: String?, val id: String?, val name: String?)

    private fun field(json: String, name: String): String? =
        Regex("\"$name\"\\s*:\\s*\"([^\"]*)\"").find(json)?.groupValues?.get(1)?.takeIf { it.isNotBlank() }

    fun parseDiscovery(json: String): Discovered? {
        val id = field(json, "Id")
        val address = field(json, "Address")
        if (id == null && address == null) return null
        return Discovered(address, id, field(json, "Name"))
    }

    /**
     * La dirección para conectar: la IP de quien respondió (la real en esa red) con el puerto que anuncia el servidor
     * (8096 si no dice). Lo que el servidor cree que es su dirección a veces es de Docker o de otra red.
     */
    fun addressFrom(sourceIp: String, announced: String?): String {
        val port = announced?.let { runCatching { URI(it).port }.getOrNull() }?.takeIf { it > 0 } ?: 8096
        val host = sourceIp.substringBefore('%')
        return if (host.contains(':')) "http://[$host]:$port" else "http://$host:$port"
    }

    /** Qué pasó al conectar, en palabras: [type] es el nombre corto del error y [httpCode] el código si el servidor respondió. */
    fun reason(type: String, httpCode: Int?): String = when {
        httpCode == 401 || httpCode == 403 -> "la clave de API fue rechazada ($httpCode)"
        httpCode == 404 -> "ahí no está Jellyfin (404): revisa el puerto"
        httpCode != null -> "el servidor respondió con error $httpCode"
        type.contains("UnknownHost") -> "no se encontró ese nombre (¿VPN apagada?)"
        type.contains("Timeout") || type.contains("Connect") || type.contains("NoRoute") -> "no responde (¿otra red, VPN apagada o puerto equivocado?)"
        type.contains("SSL") || type.contains("Certificate") -> "problema con el certificado https (prueba con http y el puerto 8096)"
        type.contains("Json") || type.contains("Malformed") || type.contains("EOF") -> "respondió algo que no es Jellyfin (¿puerto equivocado?)"
        else -> "falló ($type)"
    }

    /** «hace un momento», «hace 5 min», «hace 3 h», «hace 2 días»; «nunca» si no hay fecha. */
    fun ago(nowMs: Long, thenMs: Long): String {
        if (thenMs <= 0L) return "nunca"
        val min = ((nowMs - thenMs).coerceAtLeast(0L)) / 60_000L
        return when {
            min < 1 -> "hace un momento"
            min < 60 -> "hace $min min"
            min < 24 * 60 -> "hace ${min / 60} h"
            else -> "hace ${min / (24 * 60)} ${if (min / (24 * 60) == 1L) "día" else "días"}"
        }
    }

    /** Una página de películas con sus ids externos (TMDB, IMDb…). */
    fun pageUrl(base: String, start: Int): String =
        "$base/Items?Recursive=true&IncludeItemTypes=Movie&Fields=ProviderIds&EnableTotalRecordCount=false&StartIndex=$start&Limit=$PAGE"

    /** Película del servidor sin número de TMDB: se busca por título y año. */
    data class Unmatched(val name: String, val year: Int?)

    private val trailingYear = Regex("""\s*\((\d{4})\)\s*$""")

    /** Las películas del servidor que no traen número de TMDB (nombre limpio y año; un «(2026)» al final del nombre cuenta como año). */
    fun unmatched(items: List<Triple<String?, Int?, Map<String, String>?>>): List<Unmatched> =
        items.mapNotNull { (rawName, year, ids) ->
            if (tmdbIds(listOf(ids)).isNotEmpty()) return@mapNotNull null
            val raw = rawName?.trim().orEmpty()
            if (raw.isEmpty()) return@mapNotNull null
            val m = trailingYear.find(raw)
            val name = (if (m != null) raw.removeRange(m.range) else raw).trim()
            if (name.isEmpty()) return@mapNotNull null
            Unmatched(name, year ?: m?.groupValues?.get(1)?.toIntOrNull())
        }.distinct()

    fun titleKey(u: Unmatched) = "${u.name}|${u.year ?: 0}"

    private fun norm(s: String?): String =
        java.text.Normalizer.normalize(s.orEmpty(), java.text.Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "").lowercase().filter { it.isLetterOrDigit() }

    /**
     * Cuál de los resultados de TMDB es esa película: la que se llama igual (título o título original) con un año
     * a ±1; si ninguna, el primer resultado solo si su año coincide exactamente (TMDB también busca por títulos alternativos).
     */
    fun pickByTitle(u: Unmatched, results: List<TmdbMovie>): Int? {
        val want = norm(u.name)
        fun year(r: TmdbMovie) = r.release_date.orEmpty().take(4).toIntOrNull()
        val near = results.filter { r -> val y = year(r); u.year == null || y == null || kotlin.math.abs(y - u.year) <= 1 }
        near.firstOrNull { norm(it.title) == want || norm(it.original_title) == want }?.let { return it.id }
        val first = results.firstOrNull() ?: return null
        return if (u.year != null && year(first) == u.year) first.id else null
    }

    /** Id de TMDB → nombre con el que está en tu servidor (para mostrar «en tu servidor como …»). */
    fun tmdbNames(items: List<Pair<String?, Map<String, String>?>>): Map<Int, String> {
        val out = LinkedHashMap<Int, String>()
        for ((name, ids) in items) {
            val id = tmdbIds(listOf(ids)).firstOrNull() ?: continue
            out.putIfAbsent(id, name?.trim().orEmpty())
        }
        return out
    }

    /** Los ids de TMDB que traen las películas del servidor (la clave puede venir como Tmdb, tmdb…). */
    fun tmdbIds(providerIds: List<Map<String, String>?>): Set<Int> =
        providerIds.mapNotNull { m -> m?.entries?.firstOrNull { it.key.equals("tmdb", ignoreCase = true) }?.value?.trim()?.toIntOrNull() }.toSet()
}
