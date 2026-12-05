package com.peli.app.data

/** Película candidata para ver en pareja. */
data class Match(val entry: Entry, val iWant: Boolean, val partnerWants: Boolean) {
    val both get() = iWant && partnerWants
}

/** Ya la vi: «la vi», pero también «me gustó» o una nota (por si una marca antigua quedó sin «la vi»). */
val Entry.hasSeen get() = seen || liked || myRating > 0

/**
 * Candidatas para ver juntos: a al menos una le interesa ("quiero verla"), ninguna la
 * vio ni la descartó. Primero las que les interesan a las dos.
 */
fun computeMatches(mine: List<Entry>, partner: List<Entry>): List<Match> {
    val m = mine.associateBy { it.movieId }
    val p = partner.associateBy { it.movieId }
    return (m.keys + p.keys).mapNotNull { id ->
        val me = m[id]
        val her = p[id]
        if (me?.hasSeen == true || her?.hasSeen == true) return@mapNotNull null
        if (me?.disliked == true || her?.disliked == true) return@mapNotNull null
        val iWant = me?.watchlist == true
        val herWant = her?.watchlist == true
        if (!iWant && !herWant) return@mapNotNull null
        Match((me ?: her)!!, iWant, herWant)
    }.sortedWith(compareByDescending<Match> { it.both }.thenBy { it.entry.title })
}

/** Las tres listas que se pueden exportar desde Ajustes. Son excluyentes: ninguna película sale en dos. */
enum class ExportList(val label: String) {
    Mine("Solo mías"), Partner("Solo de mi pareja"), Both("Matches"),

    /** Las que quiero tener en mi servidor (la haya visto o no): no salen de Juntos, sino de mi marca «Quiero tenerla». */
    Own("Quiero tenerlas"),

    /** Solo los nombres de todas las que alguien (yo o mi pareja) quiere ver y aún no están en el servidor. */
    Wanted("Por conseguir"),
}

/** Los matches que entran en cada lista, sin las que ya se marcaron como disponibles. */
fun exportMatches(kind: ExportList, matches: List<Match>, hidden: Set<Int>): List<Match> = matches.filter { m ->
    m.entry.movieId !in hidden && when (kind) {
        ExportList.Mine -> m.iWant && !m.partnerWants
        ExportList.Partner -> !m.iWant && m.partnerWants
        ExportList.Both -> m.both
        ExportList.Own, ExportList.Wanted -> false   // estas listas no salen de los matches: ver exportOwn / exportWanted
    }
}

/**
 * Todas las que alguien (yo o mi pareja) marcó «Quiero verla» y todavía no están disponibles, por título y sin repetidas.
 * Cuenta lo que cada persona quiere por sí misma: si mi pareja ya vio una que yo quiero, igual sale.
 */
fun exportWanted(mine: List<Entry>, partner: List<Entry>, hidden: Set<Int>): List<Entry> =
    (mine + partner)
        .filter { it.watchlist && !it.hasSeen && it.movieId !in hidden }
        .distinctBy { it.movieId }
        .sortedBy { it.title }

/** Las marcadas «Quiero tenerla», sin las que ya están disponibles (ya las tengo), por título. */
fun exportOwn(mine: List<Entry>, hidden: Set<Int>): List<Entry> =
    mine.filter { it.wantOwn && it.movieId !in hidden }.sortedBy { it.title }

/** Qué matches avisar (la animación de «¡Match!») y cuáles dar por vistos al conectar con alguien. */
object MatchAnnouncer {
    /** Los que ahora les interesan a las dos personas y todavía no se avisaron en este contexto. */
    fun fresh(matches: List<Match>, announced: Set<Int>): List<Entry> =
        matches.filter { it.both && it.entry.movieId !in announced }.map { it.entry }

    /** Hasta esta cantidad de coincidencias al conectar se celebran igual; más que eso sería una avalancha. */
    const val CELEBRATE_UP_TO = 3

    /**
     * Lo que ya coincidía en el momento de conectar con esa persona (amigo o sala). Si son muchas, se dan por
     * avisadas para no celebrar decenas de matches de golpe (se ven igual en «Juntos»); si son pocas, se avisan.
     * Debe llamarse cuando ya llegó la lista de la otra persona (con una lista vacía no hay nada que comparar).
     */
    fun baseline(mine: List<Entry>, partner: List<Entry>): List<Int> {
        val existing = computeMatches(mine, partner).filter { it.both }.map { it.entry.movieId }
        return if (existing.size > CELEBRATE_UP_TO) existing else emptyList()
    }
}
