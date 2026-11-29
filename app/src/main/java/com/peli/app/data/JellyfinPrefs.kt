package com.peli.app.data

import android.content.Context

/** Dirección y clave de tu servidor Jellyfin, y las películas que tenía la última vez (no viaja en copias de seguridad). */
class JellyfinPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("peli_jellyfin", Context.MODE_PRIVATE)

    var url: String
        get() = prefs.getString("url", null).orEmpty()
        set(v) = prefs.edit().putString("url", v).apply()

    var key: String
        get() = prefs.getString("key", null).orEmpty()
        set(v) = prefs.edit().putString("key", v).apply()

    /** Última dirección en que se detectó el servidor en la red (se actualiza sola si cambia la IP). */
    var found: String
        get() = prefs.getString("found", null).orEmpty()
        set(v) = prefs.edit().putString("found", v).apply()

    /** Id del servidor detectado, para no confundirlo con otro Jellyfin de otra casa u oficina. */
    var serverId: String
        get() = prefs.getString("server_id", null).orEmpty()
        set(v) = prefs.edit().putString("server_id", v).apply()

    /** Cuándo se consultó el servidor con éxito por última vez (milisegundos; 0 = nunca). */
    var syncedAt: Long
        get() = prefs.getLong("synced_at", 0L)
        set(v) = prefs.edit().putLong("synced_at", v).apply()

    /** Lo que comparte mi amigo (ids de TMDB de su servidor) y cuándo lo bajé (milisegundos). */
    var sharedIds: Set<Int>
        get() = prefs.getStringSet("shared_ids", emptySet()).orEmpty().mapNotNull { it.toIntOrNull() }.toSet()
        set(v) = prefs.edit().putStringSet("shared_ids", v.map { it.toString() }.toSet()).apply()

    var sharedAt: Long
        get() = prefs.getLong("shared_at", 0L)
        set(v) = prefs.edit().putLong("shared_at", v).apply()

    /** Nombre con el que está cada película en tu servidor (id de TMDB → nombre); sirve para explicar por qué sale «Disponible». */
    var names: Map<Int, String>
        get() = prefs.getStringSet("names", emptySet()).orEmpty().mapNotNull { row ->
            val i = row.indexOf('\t')
            if (i <= 0) null else row.substring(0, i).toIntOrNull()?.let { it to row.substring(i + 1) }
        }.toMap()
        set(v) = prefs.edit().putStringSet("names", v.map { (id, name) -> "$id\t${name.replace('\t', ' ')}" }.toSet()).apply()

    /** Películas del servidor sin número de TMDB que ya se buscaron por título y año («nombre|año» → id de TMDB; 0 = no se encontró). */
    var titleMap: Map<String, Int>
        get() = prefs.getStringSet("title_map", emptySet()).orEmpty().mapNotNull { row ->
            val i = row.lastIndexOf('\t')
            if (i <= 0) null else row.substring(i + 1).toIntOrNull()?.let { row.substring(0, i) to it }
        }.toMap()
        set(v) = prefs.edit().putStringSet("title_map", v.map { (k, id) -> "${k.replace('\t', ' ')}\t$id" }.toSet()).apply()

    var ids: Set<Int>
        get() = prefs.getStringSet("ids", emptySet()).orEmpty().mapNotNull { it.toIntOrNull() }.toSet()
        set(v) = prefs.edit().putStringSet("ids", v.map { it.toString() }.toSet()).apply()
}
