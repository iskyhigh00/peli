package com.peli.app.data

import com.peli.app.entry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WantedListTest {
    private fun hers(id: Int, title: String = "T$id", watchlist: Boolean = true, seen: Boolean = false) =
        entry(id, owner = OWNER_PARTNER, title = title, watchlist = watchlist, seen = seen)

    @Test fun includesWhatAnyoneWantsAndIsNotOnTheServer() {
        val mine = listOf(entry(1, title = "B", watchlist = true), entry(2, title = "X"))
        val partner = listOf(hers(3, "A"), hers(4, "C", watchlist = false))
        assertEquals(listOf(3, 1), exportWanted(mine, partner, hidden = emptySet()).map { it.movieId })   // por título: A, B
    }

    @Test fun leavesOutWhatIsAlreadyAvailable() {
        val mine = listOf(entry(1, watchlist = true), entry(2, watchlist = true))
        assertEquals(listOf(2), exportWanted(mine, emptyList(), hidden = setOf(1)).map { it.movieId })
    }

    @Test fun aMovieBothWantAppearsOnlyOnce() {
        val mine = listOf(entry(1, title = "Misma", watchlist = true))
        val partner = listOf(hers(1, "Misma"))
        assertEquals(1, exportWanted(mine, partner, emptySet()).size)
    }

    @Test fun whatOnePersonWantsCountsEvenIfTheOtherAlreadySawIt() {
        val mine = listOf(entry(1, watchlist = true))
        val partner = listOf(hers(1, watchlist = false, seen = true))
        assertEquals(listOf(1), exportWanted(mine, partner, emptySet()).map { it.movieId })
    }

    @Test fun seenLikedOrRatedNeverCountsAsWanted() {
        val mine = listOf(entry(1, watchlist = true, seen = true), entry(2, watchlist = true, liked = true), entry(3, watchlist = true, myRating = 7))
        assertTrue(exportWanted(mine, emptyList(), emptySet()).isEmpty())
    }

    @Test fun itIsNotMadeOfMatches() {
        val ms = listOf(Match(entry(1, watchlist = true), iWant = true, partnerWants = true))
        assertTrue(exportMatches(ExportList.Wanted, ms, emptySet()).isEmpty())
    }
}
