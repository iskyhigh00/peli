package com.peli.app.data

import com.peli.app.entry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WantOwnTest {
    @Test fun wantingToOwnIsIndependentOfBeingSeen() {
        val seen = entry(1, seen = true, liked = true, myRating = 9)
        val own = seen.toggleOwn()
        assertTrue(own.wantOwn)
        assertTrue(own.seen && own.liked && own.myRating == 9)
        assertFalse(own.watchlist)
        assertFalse(own.toggleOwn().wantOwn)
    }

    @Test fun otherMarksDoNotTouchWantOwn() {
        val e = entry(1).toggleOwn()
        assertTrue(e.toggleLiked().wantOwn)
        assertTrue(e.toggleSeen().wantOwn)
        assertTrue(e.toggleWatch().wantOwn)
        assertTrue(e.toggleDisliked().wantOwn)
    }

    @Test fun aMovieOnlyWantedToOwnIsNotEmptyAndIsKept() {
        assertTrue(entry(1).isEmpty)
        assertFalse(entry(1).toggleOwn().isEmpty)
    }

    @Test fun startingFromSomeoneElsesEntryNeverInheritsIt() {
        assertFalse(entry(1).toggleOwn().asUnmarked(OWNER_ME).wantOwn)
    }

    @Test fun theOwnListKeepsSeenOnesAndDropsAvailableOnes() {
        val mine = listOf(
            entry(1, title = "B", seen = true).toggleOwn(),
            entry(2, title = "A").toggleOwn(),
            entry(3, title = "C").toggleOwn(),
            entry(4, title = "D", watchlist = true),
        )
        assertEquals(listOf(2, 1), exportOwn(mine, hidden = setOf(3)).map { it.movieId })
    }

    @Test fun theOwnListIsNotMadeOfMatches() {
        val ms = listOf(Match(entry(1, watchlist = true), iWant = true, partnerWants = true))
        assertTrue(exportMatches(ExportList.Own, ms, emptySet()).isEmpty())
    }
}
