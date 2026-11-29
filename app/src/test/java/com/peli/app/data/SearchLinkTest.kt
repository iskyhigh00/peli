package com.peli.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SearchLinkTest {
    @Test fun `arma la direccion con el titulo codificado`() {
        assertEquals(
            "https://example.org/browse/harry%20potter/all",
            SearchLink.build("https://example.org/browse/{titulo}/all", "harry potter"),
        )
    }

    @Test fun `codifica tildes y signos`() {
        assertEquals("https://x.org/s?q=Am%C3%A9lie%20%26%20co", SearchLink.build("https://x.org/s?q={titulo}", "Amélie & co"))
    }

    @Test fun `sin marcador usa la direccion tal cual`() {
        assertEquals("https://x.org/", SearchLink.build("https://x.org/", "algo"))
    }

    @Test fun `plantilla vacia o invalida no arma boton`() {
        assertNull(SearchLink.build("", "algo"))
        assertNull(SearchLink.build("ftp://x.org/{titulo}", "algo"))
        assertNull(SearchLink.build("javascript:alert({titulo})", "algo"))
        assertNull(SearchLink.build("https://x.org/{titulo}", "   "))
    }

    @Test fun `el anio se pone donde el usuario lo indica`() {
        assertEquals("https://x.org/s?q=Heat&y=1995", SearchLink.build("https://x.org/s?q={titulo}&y={anio}", "Heat", "1995"))
        assertEquals("https://x.org/Heat-1995/", SearchLink.build("https://x.org/{titulo}-{year}/", "Heat", "1995-12-15"))
        assertEquals("https://x.org/Heat/", SearchLink.build("https://x.org/{titulo}/{año}", "Heat", null))
        assertEquals(listOf("https://x.org/Up/2009"), SearchLink.listWithYears("https://x.org/{titulo}/{anio}", listOf("Up" to "2009", "Up" to "2009")))
        assertEquals("x.org", SearchLink.host("https://x.org/{titulo}/{anio}"))
    }

    @Test fun `lista de enlaces sin repetidos`() {
        val l = SearchLink.list("https://x.org/{titulo}/ok", listOf("Up", "Heat", "Up", " "))
        assertEquals(listOf("https://x.org/Up/ok", "https://x.org/Heat/ok"), l)
    }

    @Test fun `las tres listas no se repiten y respetan las disponibles`() {
        fun e(id: Int) = Entry(movieId = id, owner = "x", title = "T$id", overview = "", posterPath = null, year = "2000")
        val ms = listOf(Match(e(1), iWant = true, partnerWants = true), Match(e(2), true, false), Match(e(3), false, true), Match(e(4), false, true))
        fun ids(k: ExportList, hidden: Set<Int> = emptySet()) = exportMatches(k, ms, hidden).map { it.entry.movieId }
        assertEquals(listOf(1), ids(ExportList.Both))
        assertEquals(listOf(2), ids(ExportList.Mine))
        assertEquals(listOf(3, 4), ids(ExportList.Partner))
        assertEquals(listOf(4), ids(ExportList.Partner, setOf(3)))
    }

    @Test fun `la lista sale numerada`() {
        assertEquals("1. https://a.org/x\n2. https://a.org/y", SearchLink.numbered(listOf("https://a.org/x", "https://a.org/y")))
    }

    @Test fun `nombre corto del sitio`() {
        assertEquals("justwatch.com", SearchLink.host(SearchLink.DEFAULT))
        assertNull(SearchLink.host("no es una direccion"))
    }
}

class WelcomeMessageTest {
    @Test fun `separa palabras y el ritmo tiene tope`() {
        assertEquals(listOf("Hola", "mi", "amor"), WelcomeMessage.words("  Hola   mi\namor "))
        assertEquals(700, WelcomeMessage.revealMs(1))
        assertEquals(3000, WelcomeMessage.revealMs(40))
    }

    @Test fun `las palabras aparecen una tras otra`() {
        assertEquals(0f, WelcomeMessage.alpha(2, 1f))
        assertEquals(0.5f, WelcomeMessage.alpha(1, 1.5f))
        assertEquals(1f, WelcomeMessage.alpha(0, 3f))
    }
}

class AwardDetailsTest {
    @Test fun `la consulta solo acepta ids de IMDb`() {
        assertNull(AwardDetails.query("tt0137523\" } ; DROP"))
        assertNull(AwardDetails.query("0137523"))
        assert(AwardDetails.query("tt0137523")!!.contains("\"tt0137523\""))
    }

    @Test fun `limpia repetidos, etiquetas sin traducir y el nombre de la pelicula`() {
        val rows = listOf(
            AwardRow("Premio Óscar a la mejor película", false, "Fight Club", 2000),
            AwardRow("Premio Óscar a la mejor película", false, "Fight Club", 2000),
            AwardRow("Q12345", true, null, null),
            AwardRow("Premio BAFTA al mejor actor", true, "Edward Norton", 2000),
            AwardRow("Premio BAFTA al mejor actor", true, "Q99", 2000),
        )
        val c = AwardDetails.clean(rows, setOf("fight club"))
        assertEquals(3, c.size)
        assertNull(c[0].who)
        assertEquals("Edward Norton", c[1].who)
    }

    @Test fun `ordena ganados primero y lo mas reciente arriba`() {
        val s = AwardDetails.sorted(
            listOf(
                AwardRow("A", false, null, 2005), AwardRow("B", true, null, 1999), AwardRow("C", true, null, 2001),
            ),
        )
        assertEquals(listOf("C", "B", "A"), s.map { it.award })
    }

    @Test fun `linea con persona y anio`() {
        assertEquals("Mejor actor — Ana (2001)", AwardDetails.line(AwardRow("Mejor actor", true, "Ana", 2001)))
        assertEquals("Mejor película", AwardDetails.line(AwardRow("Mejor película", false, null, null)))
    }
}

class JellyfinTest {
    @Test fun `la direccion se completa y se limpia`() {
        assertEquals("http://100.64.0.5:8096", Jellyfin.baseUrl(" 100.64.0.5:8096/ "))
        assertEquals("https://mi.servidor.ts.net", Jellyfin.baseUrl("https://mi.servidor.ts.net/"))
        assertNull(Jellyfin.baseUrl("   "))
        assertNull(Jellyfin.baseUrl("http://"))
    }

    @Test fun `varias direcciones se separan y limpian`() {
        assertEquals(
            listOf("http://192.168.1.20:8096", "http://100.64.0.5:8096", "https://mi.ts.net"),
            Jellyfin.baseUrls("192.168.1.20:8096\n 100.64.0.5:8096/, https://mi.ts.net/ ;192.168.1.20:8096"),
        )
        assertEquals(emptyList<String>(), Jellyfin.baseUrls("  \n "))
    }

    @Test fun `lee la respuesta de deteccion del servidor`() {
        val d = Jellyfin.parseDiscovery("""{"Address":"http://172.17.0.2:8096","Id":"abc123","Name":"Mi servidor","EndpointAddress":null}""")!!
        assertEquals("abc123", d.id)
        assertEquals("Mi servidor", d.name)
        assertEquals("http://172.17.0.2:8096", d.address)
        assertNull(Jellyfin.parseDiscovery("hola"))
    }

    @Test fun `la direccion usa la IP de quien respondio y el puerto anunciado`() {
        assertEquals("http://192.168.1.20:8096", Jellyfin.addressFrom("192.168.1.20", "http://172.17.0.2:8096"))
        assertEquals("http://192.168.43.7:9000", Jellyfin.addressFrom("192.168.43.7", "http://x:9000"))
        assertEquals("http://10.0.0.5:8096", Jellyfin.addressFrom("10.0.0.5", null))
    }

    @Test fun `explica en palabras por que no conecto`() {
        assertEquals("la clave de API fue rechazada (401)", Jellyfin.reason("HttpException", 401))
        assertEquals(true, Jellyfin.reason("HttpException", 404).contains("puerto"))
        assertEquals(true, Jellyfin.reason("UnknownHostException", null).contains("VPN"))
        assertEquals(true, Jellyfin.reason("SocketTimeoutException", null).contains("no responde"))
        assertEquals(true, Jellyfin.reason("SSLHandshakeException", null).contains("certificado"))
        assertEquals("falló (Boom)", Jellyfin.reason("Boom", null))
    }

    @Test fun `dice hace cuanto fue la ultima actualizacion`() {
        val now = 10_000_000_000L
        assertEquals("nunca", Jellyfin.ago(now, 0))
        assertEquals("hace un momento", Jellyfin.ago(now, now - 20_000))
        assertEquals("hace 5 min", Jellyfin.ago(now, now - 5 * 60_000))
        assertEquals("hace 3 h", Jellyfin.ago(now, now - 3 * 3_600_000))
        assertEquals("hace 1 día", Jellyfin.ago(now, now - 25 * 3_600_000))
        assertEquals("hace 2 días", Jellyfin.ago(now, now - 49 * 3_600_000))
    }

    @Test fun `la pagina pide peliculas con sus ids externos`() {
        val u = Jellyfin.pageUrl("http://h:8096", 500)
        assertEquals(true, u.startsWith("http://h:8096/Items?") && u.contains("StartIndex=500") && u.contains("Fields=ProviderIds") && u.contains("IncludeItemTypes=Movie"))
    }

    @Test fun `saca los ids de TMDB aunque cambie la mayuscula o falten`() {
        val ids = Jellyfin.tmdbIds(listOf(mapOf("Tmdb" to "550"), mapOf("tmdb" to " 13 "), mapOf("Imdb" to "tt1"), null, mapOf("Tmdb" to "x")))
        assertEquals(setOf(550, 13), ids)
    }

    @Test fun jellyfinNamesMapTmdbIdsToTheNameOnTheServer() {
        val m = Jellyfin.tmdbNames(
            listOf(
                "The Rage" to mapOf("Tmdb" to "123", "Imdb" to "tt1"),
                "Sin id" to mapOf("Imdb" to "tt2"),
                " Otra " to mapOf("tmdb" to "456"),
                "Repetida" to mapOf("Tmdb" to "123"),
                null to null,
            ),
        )
        assertEquals(mapOf(123 to "The Rage", 456 to "Otra"), m)
    }

    private fun tm(id: Int, title: String, original: String? = null, date: String) =
        TmdbMovie(id = id, title = title, original_title = original, overview = null, poster_path = null, release_date = date)

    @Test fun jellyfinOnlyAsksForTheMoviesWithoutATmdbId() {
        val u = Jellyfin.unmatched(
            listOf(
                Triple("Con id", 2020, mapOf("Tmdb" to "5")),
                Triple("The Rage", 2026, mapOf("Imdb" to "tt9")),
                Triple("Hocus Pocus 2 (2022)", null, null),
                Triple("The Rage", 2026, null),
                Triple("  ", 2020, null),
                Triple(null, 2020, null),
            ),
        )
        assertEquals(listOf(Jellyfin.Unmatched("The Rage", 2026), Jellyfin.Unmatched("Hocus Pocus 2", 2022)), u)
        assertEquals("The Rage|2026", Jellyfin.titleKey(u[0]))
    }

    @Test fun jellyfinPicksTheResultWithTheSameTitleAndNearYear() {
        val rs = listOf(tm(1, "The Rage", date = "1990-01-01"), tm(2, "The Rage", date = "2026-03-01"), tm(3, "Otra", date = "2026-01-01"))
        assertEquals(2, Jellyfin.pickByTitle(Jellyfin.Unmatched("The Rage", 2026), rs))
        assertEquals(2, Jellyfin.pickByTitle(Jellyfin.Unmatched("the  rage!", 2025), rs))   // sin signos y año a ±1
    }

    @Test fun jellyfinAcceptsTheFirstResultOnlyIfTheYearMatchesExactly() {
        // TMDB también busca por títulos alternativos: «The Rage» puede devolver la película con otro título.
        val rs = listOf(tm(7, "The Uprising", date = "2026-06-13"), tm(8, "Rage", date = "2010-01-01"))
        assertEquals(7, Jellyfin.pickByTitle(Jellyfin.Unmatched("The Rage", 2026), rs))
        assertNull(Jellyfin.pickByTitle(Jellyfin.Unmatched("The Rage", 2020), rs))
        assertNull(Jellyfin.pickByTitle(Jellyfin.Unmatched("The Rage", null), rs))
        assertNull(Jellyfin.pickByTitle(Jellyfin.Unmatched("The Rage", 2026), emptyList()))
    }
}

class PartnerTextTest {
    @Test fun `el apodo se limpia`() {
        assertEquals("princesa", PartnerText.clean("  mi   princesa "))
        assertEquals("Ri", PartnerText.clean("Tu Ri"))
        assertEquals("pareja", PartnerText.clean("   "))
        assertEquals("pareja", PartnerText.clean("mi "))
        assertEquals(20, PartnerText.clean("a".repeat(50)).length)
    }

    @Test fun `las frases usan el apodo`() {
        assertEquals("tu princesa", PartnerText.tu("princesa"))
        assertEquals("mi Ri", PartnerText.mi("Ri"))
        assertEquals("Mi pareja", PartnerText.cap(PartnerText.mi("pareja")))
    }
}
