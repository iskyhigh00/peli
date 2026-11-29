package com.peli.app.data

import com.peli.app.entry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TogetherSeenTest {
    private fun partner(id: Int, watchlist: Boolean = false) = entry(id, owner = OWNER_PARTNER, watchlist = watchlist)

    @Test fun aSeenMovieNeverIsACandidateEvenIfMarkedToWatch() {
        assertTrue(computeMatches(listOf(entry(1, watchlist = true, seen = true)), listOf(partner(1, watchlist = true))).isEmpty())
    }

    @Test fun likedOrRatedWithoutSeenCountsAsSeen() {
        // Marcas antiguas: «me gustó» o nota sin «la vi» y todavía en «quiero verla».
        assertTrue(computeMatches(listOf(entry(1, watchlist = true, liked = true)), emptyList()).isEmpty())
        assertTrue(computeMatches(listOf(entry(2, watchlist = true, myRating = 8)), emptyList()).isEmpty())
        assertTrue(computeMatches(emptyList(), listOf(entry(3, owner = OWNER_PARTNER, watchlist = true, liked = true))).isEmpty())
    }

    @Test fun anUnseenWantedMovieStillIsACandidate() {
        val r = computeMatches(listOf(entry(1, watchlist = true)), emptyList())
        assertEquals(listOf(1), r.map { it.entry.movieId })
    }
}
