package com.peli.app.update

import android.content.Context
import com.peli.app.APP_VERSION

/** Novedades por versión (orden ascendente). Agregar una entrada por cada versión nueva. */
object Changelog {
    val entries: Map<String, List<String>> = linkedMapOf(
        "1.0.0" to listOf(
            "Rediseño completo con Material 3 Expressive.",
        ),
        "1.0.1" to listOf(
            "La app se actualiza sola desde GitHub.",
            "Versionado simple: un dígito por campo (hasta 9.9.9).",
        ),
        "1.0.2" to listOf(
            "Las películas que aún no se estrenan muestran \"Próximo estreno\" y su fecha.",
        ),
        "1.0.3" to listOf(
            "Botón \"No me gusta\" en cada película, con filtro para verlas.",
        ),
        "1.0.4" to listOf(
            "Firma fija: las actualizaciones se instalan encima sin desinstalar.",
            "Descubrir: los botones Sí / No quedan siempre visibles, sin scroll.",
        ),
        "1.0.5" to listOf(
            "Las carátulas se ven completas, sin recortes.",
        ),
        "1.0.6" to listOf(
            "Estados claros: \"Quiero verla\" (se comparte con tu pareja) y \"La vi y me gustó\" (la app aprende).",
            "Recomendaciones inteligentes según los géneros que te gustan, lo reciente y la nota de TMDB.",
        ),
        "1.0.7" to listOf(
            "Salas con tu pareja: cuando a los dos les interesa la misma película aparece un match.",
            "En Descubrir, lo que le interesa a tu pareja aparece primero.",
        ),
        "1.0.8" to listOf(
            "Arreglo: los textos de tarjetas y ventanas se veían negros sobre fondo oscuro.",
        ),
        "1.0.9" to listOf(
            "Toca una carátula para verla en grande, con zoom y arrastre.",
        ),
        "1.1.0" to listOf(
            "Desliza hacia abajo para actualizar la lista.",
            "Al volver de una película, la lista queda donde estaba.",
        ),
        "1.1.1" to listOf(
            "La lista principal ahora es un feed de sugerencias para ti: al deslizar trae otras distintas.",
            "Buscar, filtros y pestañas conservan su estado; Atrás sube a la primera pestaña antes de salir.",
            "Mis pelis se puede ordenar; confirmación al salir de la sala; deshacer en Descubrir.",
            "Mejoras de teclado, rotación y búsquedas más rápidas y sin resultados viejos.",
        ),
        "1.1.2" to listOf(
            "Descubrir ya no muestra películas que marcaste en otra pantalla, ni las que omites.",
        ),
        "1.1.3" to listOf(
            "Arreglo: al deslizar para actualizar a veces salía «Comparison method violates its general contract».",
        ),
        "1.1.4" to listOf(
            "Filtro por años en Buscar y en Mis pelis: rango, décadas, clásicas y próximos estrenos.",
        ),
        "1.1.5" to listOf(
            "Se quitó el desenfoque de las tarjetas, que en algunos teléfonos cerraba la app al marcar «Quiero verla».",
            "Si la app se cierra, al abrirla muestra el informe del error para poder corregirlo.",
            "El detalle de una película ya no se cierra solo al quitarle la marca.",
        ),
        "1.1.6" to listOf(
            "Valoraciones en el detalle: TMDB, IMDb, Rotten Tomatoes y Metacritic, más reseñas de usuarios.",
            "Tu nota de 1 a 10 (también mejora tus recomendaciones) y la nota de tu pareja.",
            "Ajustes: elige de qué fuentes quieres ver valoraciones y reseñas.",
        ),
        "1.1.7" to listOf(
            "Registro completo de la app: Ajustes → Registro (ver, copiar, compartir o borrar).",
            "Anota pantallas, marcas, búsquedas, red, memoria y errores, sin claves ni códigos de sala.",
        ),
        "1.1.8" to listOf(
            "Activada la clave de OMDb: ahora se ven las notas de IMDb, Rotten Tomatoes y Metacritic.",
        ),
        "1.1.9" to listOf(
            "Compatible con las claves nuevas de Supabase (sb_publishable_…) para sincronizar con tu pareja.",
        ),
        "1.2.0" to listOf(
            "Al marcar «La vi y me gustó» te pide al tiro una nota de 1 a 10 para afinar tus recomendaciones (puedes omitirla).",
            "Sincronización con tu pareja activada (Supabase).",
        ),
        "1.2.1" to listOf(
            "Entra con Google, elige tu nombre de usuario y recibe un ID de amigo para que te agreguen.",
            "Agrega amigos por ID o @usuario, acepta solicitudes y elige con quién comparar listas.",
        ),
        "1.2.2" to listOf(
            "Activado el inicio de sesión con Google: entra en «Juntos» y crea tu usuario e ID de amigo.",
        ),
        "1.2.3" to listOf(
            "Arreglado el inicio de sesión con Google (la dirección del servidor se armaba mal).",
        ),
        "1.2.4" to listOf(
            "El botón 10 del panel de nota ya no se corta.",
        ),
        "1.2.6" to listOf(
            "Al actualizar la lista principal salen películas nuevas: se recuerdan las que ya viste pasar (hasta ~800) y solo después de muchas actualizaciones se repiten.",
            "Más variedad en las sugerencias: se sortean tus películas y géneros favoritos y se exploran más páginas.",
        ),
        "1.2.7" to listOf(
            "Recomendador nuevo: cada película cuenta una sola vez (la nota manda), «la vi» sin nota no cambia tu gusto y un «no me interesa» ya no anula lo que te gusta.",
            "La calidad se pondera por la cantidad de votos y los próximos estrenos no pasan del 10% de la lista.",
            "Más variedad: se evita juntar películas casi iguales y siempre hay un cupo de exploración fuera de tus géneros favoritos.",
            "Memoria de lo mostrado por rondas y días: lo que viste tarda semanas en volver, lo que omites mucho más.",
            "Descubrir aprende con cada respuesta y recuerda lo omitido aunque cierres la app.",
        ),
        "1.2.8" to listOf(
            "Arreglado un cierre inesperado de la app (error de Compose «Placement happened before lookahead»): se quitó la animación compartida de la carátula al abrir el detalle, que lo provocaba.",
        ),
        "1.2.9" to listOf(
            "Al pulsar «Quiero verla» en una película que ya tenía otra persona, ahora se guarda tu marca (antes podía quedar vacía).",
            "Una película pendiente ya no conserva una nota antigua; los estados incoherentes se reparan al importarlos.",
            "Si falla la red al actualizar la lista principal, se conserva lo que ya se veía y se avisa en vez de mostrar «sin resultados».",
        ),
        "1.3.0" to listOf(
            "Tus marcas se guardan y se envían con una cola durable: lo que cambies sin conexión (incluso quitar una marca) se envía cuando vuelva la red.",
            "Cada cuenta tiene sus propias películas en el teléfono. Al iniciar sesión se te pregunta si las películas sin cuenta pasan a esa cuenta; nunca se suben solas.",
            "Si cambias de amigo, sales de una sala o cierras sesión mientras se carga algo, lo que llegue tarde se descarta.",
            "Las listas largas de tus amigos se descargan completas por páginas antes de reemplazar la anterior.",
            "Deshacer y el aprendizaje de Descubrir ya no esperan a la red.",
        ),
        "1.3.1" to listOf(
            "Descubrir anota cada tarjeta que de verdad se ve y vuelve a validar la cola contra lo entregado en la lista principal.",
            "Los plazos para repetir una película ya no se relajan solos: primero salen las nunca mostradas y, si no alcanzan, se buscan más fuentes o la lista queda más corta con un aviso.",
            "Más cobertura: cada consulta a TMDB recuerda su página (no repite), rota orden y décadas, comparte sobrantes entre pantallas y limita las peticiones a la vez.",
            "Las películas sin carátula o sin sinopsis ya no se descartan: solo bajan un poco en la lista.",
            "Descubrir usa la misma selección con diversidad que la lista principal y los próximos estrenos tienen un tope estricto (salvo que filtres años futuros).",
        ),
        "1.3.2" to listOf(
            "La app ya no lleva ninguna credencial de actualización: descarga solo desde el repositorio público.",
            "El actualizador baja exactamente la versión anunciada, no la última que aparezca.",
            "Los datos de sesión y vinculación quedan fuera de las copias de seguridad del teléfono.",
            "Al importar una lista se validan tamaño, identificadores y campos antes de guardar.",
        ),
        "1.3.3" to listOf(
            "La lista principal sigue cargando sugerencias al llegar al final: ya no hay que volver arriba para actualizar.",
            "Nuevos filtros: nota mínima en TMDB, IMDb, Rotten Tomatoes y Metacritic, Oscar (nominada o ganadora), premios ganados y nominaciones.",
            "Los filtros (y el de años) se guardan aunque cierres la app y siguen activos hasta que toques «Quitar filtros».",
            "Los datos de cada película (palabras clave, director, reparto, puntajes y premios) se piden una sola vez y se guardan en el teléfono.",
        ),
        "1.3.4" to listOf(
            "Las sugerencias ahora también consideran palabras clave, director y reparto de lo que te gusta (además de géneros y época).",
            "Esos datos se completan solos en segundo plano y se guardan en el teléfono: cada película se consulta una sola vez.",
        ),
        "1.3.6" to listOf(
            "Descubrir ahora tiene los mismos filtros que Buscar (años, puntajes, Oscar, premios y «Quitar filtros»); valen en las dos pantallas.",
            "En Descubrir puedes deslizar la tarjeta hacia un lado para omitirla.",
        ),
        "1.3.7" to listOf(
            "Nuevo botón «Película segura» (en Buscar y Descubrir): propone la película que más probablemente te guste según tus notas, con los motivos.",
            "Puedes marcarla «Ya la vi» (te pide la nota para aprender), «Quiero verla», «No me interesa» o pedir otra opción.",
            "Necesita al menos 5 películas con nota o «La vi y me gustó» para empezar. Es una estimación, no una garantía.",
        ),
        "1.3.8" to listOf(
            "Los títulos salen en su idioma original con la traducción entre paréntesis, por ejemplo «Spirited Away (El viaje de Chihiro)». Si coinciden, se muestra uno solo.",
            "Las películas que ya tenías marcadas completan su título original solas, en segundo plano.",
        ),
        "1.3.9" to listOf(
            "Compartir mi lista ya no falla con listas largas: el código ahora va comprimido (unas 10 veces más corto) y, si aun así fuera enorme, se envía como archivo.",
            "Si compartir falla por otro motivo, la app lo avisa y lo deja en el registro en vez de no hacer nada.",
            "El código de versiones anteriores sigue pudiéndose importar.",
        ),
        "1.4.1" to listOf(
            "En Buscar y Mis pelis, los filtros reaparecen arriba al instante cuando deslizas la lista hacia arriba, aunque estés lejos del principio; se esconden al seguir bajando.",
            "Desde esa barra se pueden editar los filtros sin volver al inicio de la lista.",
        ),
        "1.4.2" to listOf(
            "Compartir mi lista abre más rápido: avisa al instante, el código se arma sin congelar la pantalla y es unas 3 veces más corto (sin sinopsis).",
        ),
        "1.4.3" to listOf(
            "Compartir (en Mis pelis) ahora envía solo un ID, no la lista entera: tu ID de amigo si tienes cuenta, o el código de una sala (si no hay ninguna, crea una con tu lista). La lista ya está en el servidor.",
            "El código largo con toda la lista queda solo para cuando la app no tiene servidor.",
        ),
        "1.4.4" to listOf(
            "Se quitó el icono de actualizar de la barra de arriba: «Buscar actualización» sigue en Ajustes.",
        ),
        "1.4.5" to listOf(
            "En el detalle de una película, al deslizar el cartel hacia un lado aparece el tráiler (reproductor de YouTube; si no carga, hay botón para abrirlo en YouTube).",
            "Abajo del detalle ahora se ven el director y el reparto.",
        ),
        "1.4.6" to listOf(
            "Nuevo filtro «Directores» (en Buscar y Descubrir): lista los directores con 3 o más películas conocidas por Pelis, primero los de más películas y más premios.",
            "Al elegir un director se ven sus películas (con los demás filtros aplicados). Se guarda como los otros filtros hasta tocar «Quitar filtros».",
            "La lista de directores crece a medida que marcas y exploras películas.",
        ),
        "1.4.7" to listOf(
            "El tráiler ahora se reproduce dentro de la app con un reproductor de YouTube (sin botón para salir a YouTube).",
            "Solo si YouTube no permite ese video fuera de su app, se explica el motivo y se ofrece abrirlo en YouTube.",
        ),
        "1.4.8" to listOf(
            "Los filtros de IMDb, Rotten Tomatoes, Metacritic y premios gastan menos consultas de OMDb: se descartan sin consultar las películas cuya nota de TMDB casi seguro no cumpliría.",
            "El aviso de límite de OMDb solo sale cuando OMDb de verdad dejó de responder (antes también salía al alcanzar el tope de cada carga) e indica cuándo se renueva.",
            "El límite diario de OMDb se renueva a medianoche UTC; la app espera hasta esa hora en vez de un tiempo fijo.",
        ),
        "1.4.9" to listOf(
            "Filtros ordenados: siempre Filtros, Años y Director (con íconos y su valor cuando están activos), «Limpiar» al final y debajo un resumen de lo activo. Las categorías (Quiero ver, Vistas…) van en su propia fila.",
            "«Película segura» ahora se ve como una acción aparte: junto a «Sugerencias para ti» y al inicio de la fila en Descubrir.",
            "Matches con otra persona: al conectarse ya no se celebran de golpe muchas coincidencias que existían (si son 3 o menos, sí se avisan), y la «foto inicial» se toma cuando de verdad llegó su lista.",
            "Más fluida: la memoria de lo ya mostrado se guarda en lote al desplazar la lista y abrir una película ya no gasta consultas de OMDb repetidas.",
        ),
        "1.5.0" to listOf(
            "Película segura respeta tus filtros de años y de nota TMDB.",
            "Además solo propone películas de la época de lo que te gusta: si nunca calificaste alto algo anterior al 2000, no te ofrecerá una de 1985 (si te gustan clásicos, sí los incluye).",
        ),
        "1.5.2" to listOf(
            "Con el tráiler a la vista, el video queda fijo arriba mientras te desplazas por la ficha: puedes leer y seguir viéndolo. Con el cartel, todo se desplaza como antes.",
            "El tráiler que se elige sigue tu preferencia de idioma: español latino, luego inglés (primero con subtítulos, después sin ellos) y al final español de España.",
        ),
        "1.5.3" to listOf(
            "El título ya no repite el nombre original entre paréntesis (\"The Art of Travel (El arte de viajar)\").",
            "Con el tráiler, el video queda debajo de la barra de estado, sin tapar la hora ni los íconos.",
            "Corregido: si una ficha guardada ya no existía, las tarjetas dejaban de abrir al tocarlas.",
        ),
        "1.5.4" to listOf(
            "Avisos de estreno: una notificación cuando se acerca el estreno de una película de \"Quiero verla\" (a una semana, el día anterior y el mismo día). Se pueden desactivar en Ajustes.",
            "La fecha de estreno de esas películas se revisa en segundo plano, porque suele cambiar.",
        ),
        "1.5.5" to listOf(
            "Corregido: la flecha de \"arrastrar para actualizar\" ya no queda pegada sobre el buscador.",
        ),
        "1.5.6" to listOf(
            "El tráiler se ve limpio, sin los controles ni el título de YouTube. Un toque pausa o reanuda; doble toque a la izquierda retrocede 10 s y a la derecha adelanta 10 s.",
        ),
        "1.5.7" to listOf(
            "El botón verde de Buscar ahora sirve para volver arriba (aparece al bajar por la lista). Descubrir queda solo en la barra de abajo.",
        ),
        "1.5.8" to listOf(
            "\"Buscar actualización\" responde dentro de Ajustes (al día, versión nueva con su botón de actualizar, o el error). La franja de la pantalla principal queda solo para cuando la app detecta sola una versión nueva al abrirse.",
        ),
        "1.5.9" to listOf(
            "La barra de filtros ya no salta completa por un roce hacia arriba: aparece poco a poco mientras sigues deslizando, y se esconde igual al bajar.",
        ),
        "1.6.0" to listOf(
            "Atrás con la lista desplazada: vuelve al comienzo y se recarga (como Instagram). Con un segundo Atrás se sale de la app.",
        ),
        "1.6.1" to listOf(
            "Recomendar una película a un amigo: botón \"Recomendar a un amigo\" en el detalle. A tu amigo le aparece en Juntos (\"Te recomendaron\") con \"Quiero verla\" y \"Descartar\", y le llega una notificación. Requiere cuenta y ejecutar recommendations.sql en Supabase.",
        ),
        "1.6.3" to listOf(
            "En Valoraciones, la fila de tu pareja (o amigo) usa su nombre y aparece siempre que su lista esté cargada: su nota, o si le gustó, la vio, la quiere ver o aún no la marca.",
        ),
        "1.6.4" to listOf(
            "Foto de ustedes en la app: de fondo en los matches (con colores cálidos) y arriba en la pestaña Juntos.",
        ),
        "1.6.5" to listOf(
            "Match: la foto ocupa toda la pantalla y es lo principal; la película queda abajo con sus botones.",
            "La cuenta, el ID y los amigos pasaron de Juntos a Ajustes. Juntos queda solo con la foto, las recomendaciones y los matches.",
        ),
        "1.6.7" to listOf(
            "Nuevo ícono de la app: los dos perritos con las palomitas, sin fondo propio, sobre un azul noche con un resplandor cálido. También como ícono adaptable y de color único (temas de Android 13).",
        ),
        "1.6.8" to listOf(
            "Ícono sin fondo: solo los perritos y las palomitas. En algunos teléfonos el lanzador puede ponerle un fondo propio detrás.",
        ),
        "1.6.9" to listOf(
            "Botón de recomendar en cada película de las listas, junto a guardar, me gusta y no me gusta. Con un solo amigo se envía directo; con varios, eliges a quién.",
        ),
        "1.7.0" to listOf(
            "Ahora puedes marcar una película como \"Quiero verla\" y también \"Ya la vi\", \"Me gustó\" o con nota, a la vez (para volver a verla). Solo \"No me gusta\" sigue siendo incompatible con \"Quiero verla\".",
        ),
        "1.7.1" to listOf(
            "Sección \"Premios\" en el detalle de la película, bajo las valoraciones: Óscares ganados o nominaciones, y el total de premios y nominaciones (solo si los tiene).",
        ),
        "1.7.2" to listOf(
            "El ícono de la app aparece arriba a la izquierda, pequeño y discreto.",
        ),
        "1.7.3" to listOf(
            "Calcomanía de los perritos, 3 veces más grande, a la derecha del encabezado (con borde blanco). Se va con la barra al desplazar. Se quitó el ícono pequeño de la barra, que hacía raro el desplazamiento.",
        ),
        "1.7.4" to listOf(
            "Juntos: se quitó el texto \"Ver pelis juntos\" sobre la foto; queda solo la foto.",
        ),
        "1.7.5" to listOf(
            "Chuba y Pepa tienen cada una su gusto fijo por las películas (Chuba: dulce y familiar; Pepa: oscuro y tenso). En Juntos, \"Cine con Chuba y Pepa\" muestra las que le gustan a cada una, con su nota y el motivo; \"Ver otras\" trae más.",
            "En el detalle de cada película, \"Chuba y Pepa opinan\": su nota de 1 a 10 y por qué. La misma película siempre recibe la misma nota.",
        ),
        "1.7.6" to listOf(
            "Chuba y Pepa con su verdadera personalidad: Chuba (inquieta, siempre con hambre) prefiere acción y aventuras; Pepa (tranquila, huye del ruido y del peligro) prefiere drama, romance y lo calmado.",
        ),
        "1.7.7" to listOf(
            "Las 20 calcomanías de Chuba y Pepa: aparecen de una en una en el encabezado (cambian cada 20 s y al cambiar de pestaña), en el perfil de cada una en Juntos y en su opinión de cada película.",
            "Perfil de Chuba y de Pepa en Juntos, con cómo es cada una; al tocarlo se ven las películas que le gustan.",
        ),
        "1.7.8" to listOf(
            "Avisos para preparar las películas del fin de semana: 2 el miércoles (12:00 y 19:30), 4 el jueves (9:00, 12:30, 17:00 y 20:00) y 1 el viernes en la mañana (9:00). Vienen apagados: cada persona los activa en Ajustes, en \"Fin de semana\".",
        ),
        "1.7.9" to listOf(
            "Los avisos de fin de semana ahora vienen apagados: se activan en Ajustes, en \"Fin de semana\", solo en el teléfono de quien los quiera.",
        ),
        "1.8.0" to listOf(
            "Solo el aviso de estrenos en el cine viene activado para todos. Las recomendaciones de amigos y los avisos de fin de semana vienen apagados: cada persona los activa en Ajustes.",
        ),
        "1.8.1" to listOf(
            "Los avisos de estreno y de recomendaciones de amigos vuelven a venir activados; solo los de fin de semana vienen apagados. Cada uno se puede cambiar en Ajustes.",
        ),
        "1.8.2" to listOf(
            "Se quitaron las 2 calcomanías de \"Estreno\" de Pepa, que tenían un error (le salían patas de más). Quedan 18.",
        ),
        "1.8.3" to listOf(
            "En Juntos, al elegir a Chuba o a Pepa y bajar por su lista, sus calcomanías se quedan fijas arriba (con un botón para ocultarlas).",
            "Los motivos de las notas de Chuba y Pepa ahora varían de una película a otra en vez de repetir la misma frase.",
        ),
        "1.8.4" to listOf(
            "Al recomendar una película a un amigo, la app siempre muestra a quién se la envías (aunque tengas un solo amigo) antes de enviarla.",
            "Chuba y Pepa recomiendan: unos 3 días a la semana, al azar, una de las dos te recomienda una película según su gusto, con nota y explicación (aviso y tarjeta en Juntos). Viene apagado: se activa en Ajustes, en \"Chuba y Pepa recomiendan\".",
        ),
        "1.8.5" to listOf(
            "Títulos y sinopsis en español de Latinoamérica (antes se pedían en español de España, con títulos como \"Resacón\" en vez de \"¿Qué pasó ayer?\"). En Ajustes puedes elegir Latinoamérica, Chile o España. Lo que ya tenías marcado se actualiza solo, de a poco.",
        ),
        "1.8.6" to listOf(
            "Botón \"Actualizar títulos de mis películas\" en Ajustes: vuelve a descargar ahora el título y la sinopsis de lo que ya tienes marcado, en el idioma elegido.",
        ),
        "1.8.7" to listOf(
            "20 calcomanías nuevas de Chuba y Pepa (cámara, astronauta, detective, pirata, magas, vaquera, princesa y más): ahora hay 38 que van rotando, en otro orden cada vez que abres la app.",
        ),
        "1.8.8" to listOf(
            "Las listas de Chuba y Pepa ahora cambian solas: cada 6 horas piden otras películas y otro orden (y \"Ver otras\" trae más al instante), en vez de mostrar siempre las mismas.",
        ),
        "1.8.9" to listOf(
            "El comienzo de las listas de Chuba y Pepa también cambia: las de nota 9 y 10 se mezclan entre sí en cada ronda, en vez de quedar siempre las mismas arriba.",
        ),
        "1.9.0" to listOf(
            "El gusto de Chuba y Pepa ahora también mira las palabras clave de cada película: la violencia, las peleas y el ruido bajan la nota de Pepa (aunque el género diga drama, como El club de la pelea), y los perros suben la de las dos.",
        ),
        "1.9.1" to listOf(
            "Al marcar «La vi y me gustó» dentro de una película, la nota se pide ahí mismo, sin tener que salir.",
        ),
        "1.9.2" to listOf(
            "Los comentarios de Chuba y Pepa ahora hablan en primera persona y según el género de cada película (Chuba con la comida y las persecuciones, Pepa con el ruido, los sustos y su rincón).",
        ),
        "1.9.3" to listOf(
            "Chuba y Pepa opinan con más de sus manías: Chuba persigue perros y ladra primero; Pepa mira de lejos, se esconde con el ruido, se queda en la cabecera y se va relajando de a poco.",
        ),
        "1.9.4" to listOf(
            "Las tarjetas de las listas muestran un broche diminuto sobre la carátula: trofeo dorado si la película ganó premios, verde si solo tiene nominaciones (cuando ya se conocen sus premios).",
        ),
        "1.9.5" to listOf(
            "Los avisos llevan una calcomanía distinta de Chuba y Pepa cada vez (la recomendación semanal usa la de la perrita que recomienda).",
        ),
        "1.9.6" to listOf(
            "Los botones «Quiero verla» y «Descartar» de las recomendaciones ya no se cortan: van uno bajo el otro, con el texto completo.",
        ),
        "1.9.7" to listOf(
            "Nuevo botón de búsqueda al final de cada película. Su enlace se configura en Ajustes (con {titulo} donde va el nombre) y por defecto busca en JustWatch.",
        ),
        "1.9.8" to listOf(
            "El botón de búsqueda usa el título original de la película, no el traducido.",
        ),
        "1.9.9" to listOf(
            "En Ajustes, «Generar enlaces de los matches» arma la lista de enlaces de búsqueda de todos los matches que aún no tienes disponibles (para copiar o compartir).",
            "En Juntos, cada película tiene un botón para marcarla «Disponible» (arrendada, comprada o en una plataforma).",
        ),
        "2.0.0" to listOf(
            "Corrige la compilación de la versión 1.9.9: incluye la lista de enlaces de los matches (Ajustes) y la marca «Disponible» en Juntos.",
        ),
        "2.0.1" to listOf(
            "Ajustes ahora exporta tres listas de enlaces: los matches, solo las tuyas y solo las de tu pareja (cada película sale en una sola, sin las marcadas como Disponible).",
        ),
        "2.0.2" to listOf(
            "Al tocar la tarjeta de Premios se ve el detalle: a qué categoría fue nominada o qué ganó, quién (película o persona) y el año. Los datos vienen de Wikidata.",
        ),
        "2.0.3" to listOf(
            "Película segura: los motivos ahora son más claros y detallados (géneros y temas que se repiten en tus favoritas, y aclara que «parecida» viene de las recomendaciones de TMDB). Ya no dice «creemos»: explica que lo calcula la propia app.",
            "Mensaje de bienvenida: un texto que aparece animado unos segundos al abrir la app. Se escribe en Ajustes.",
        ),
        "2.0.4" to listOf(
            "El mensaje de bienvenida se comparte con tu amigo o pareja: lo que guardas lo ve ella al abrir la app y lo que ella guarda lo ves tú (requiere ejecutar welcome.sql en Supabase).",
        ),
        "2.0.5" to listOf(
            "Descubrir muestra el tráiler (en silencio, con botón para activar el sonido) en vez de la carátula. Se puede apagar en Ajustes para gastar menos datos.",
        ),
        "2.0.6" to listOf(
            "Descubrir: el video se ajusta al espacio de la tarjeta y ya no corta el título, las etiquetas ni la sinopsis.",
        ),
        "2.0.7" to listOf(
            "Ajustes ahora se abre a pantalla completa, con botón para cerrar: se acabó el problema de que no avanzara al desplazarse o se cerrara solo al intentar subir.",
        ),
        "2.0.8" to listOf(
            "Los enlaces de búsqueda (botón y listas de Ajustes) usan el título en inglés.",
            "El enlace puede llevar el año de la película: pon {anio} donde lo quieras (p. ej. https://sitio.com/buscar/{titulo}/{anio}).",
        ),
        "2.0.9" to listOf(
            "Descubrir: el video es más grande. Las etiquetas (año, «a tu pareja le interesa») pasan encima del video y la sinopsis se acorta a dos líneas para dejarle espacio.",
        ),
        "2.1.0" to listOf(
            "«Quiero verla» está solo hasta que se ve: al marcar «la vi», «me gustó» o ponerle nota, sale de «quiero verla» y queda solo con su evaluación (también limpia las que ya estaban así). Una película ya vista no se puede volver a marcar como «quiero verla».",
            "Las listas de enlaces de Ajustes salen numeradas (1., 2., 3.…) al copiar o compartir.",
        ),
        "2.1.1" to listOf(
            "Conexión con tu servidor Jellyfin (Ajustes > Mi servidor Jellyfin): las películas que ya tienes ahí aparecen como «Disponible» solas, en todas las listas y en el detalle, y no salen en las listas de enlaces.",
        ),
        "2.1.2" to listOf(
            "Servidor Jellyfin con varias direcciones (casa, Tailscale, hotspot…): la app prueba todas a la vez y usa la que responda. Se actualiza al abrir, al volver a la app, al cambiar de red y cada 2 minutos.",
        ),
        "2.1.3" to listOf(
            "La app detecta sola tu servidor Jellyfin en la red en que estés (casa, hotspot, trabajo…) y actualiza su IP; solo necesita la clave de API. Las direcciones escritas a mano quedan para redes como Tailscale.",
        ),
        "2.1.4" to listOf(
            "Servidor Jellyfin: si no conecta, ahora dice por qué en cada dirección (clave rechazada, puerto equivocado, VPN apagada, certificado…).",
        ),
        "2.1.5" to listOf(
            "Juntos separa las películas en tres listas: Match, Me gustan a mí y Le gustan a mi pareja. Se eligen con las pestañas de arriba (o Todas, con las tres separadas).",
        ),
        "2.1.6" to listOf(
            "Juntos ordenado en dos pantallas: «Nosotros» (conexión, recomendaciones de amigos y las listas Match / Me gustan a mí / Le gustan a mi pareja) y «Chuba y Pepa» (sus recomendaciones y la lista de la que elijas, sin nada más debajo).",
        ),
        "2.1.7" to listOf(
            "Apodo de la pareja: en Ajustes puedes poner cómo le dices (p. ej. «princesa») y los textos de la app dicen «tu princesa», «mi princesa» en vez de «tu pareja», «mi pareja». Se guarda por persona.",
        ),
        "2.1.8" to listOf(
            "Corrige la compilación de la versión 2.1.7: incluye el apodo de la pareja en los textos (Ajustes > Cómo le dices).",
        ),
        "2.1.9" to listOf(
            "Descubrir: el tráiler suena desde el inicio, con botón para silenciarlo.",
            "Juntos: las listas se llaman «Las queremos ver los dos», «Las quiero ver yo» y «Las quiere ver…» (según el apodo).",
            "Ajustes: sin los párrafos de explicación, con botones más cortos y la hora de la última actualización con tu servidor Jellyfin.",
            "Por dentro: el código quedó ordenado en módulos (servidor, enlaces, mensaje de bienvenida, apodo, premios, detalle, película segura y actualizaciones) y la compilación revisa que se mantenga así.",
        ),
        "2.2.0" to listOf(
            "Ajustes ordenado por temas: Cuenta y pareja, Avisos, Películas, Mi servidor y enlaces, y La app.",
        ),
        "2.2.1" to listOf(
            "Ajustes > Películas: idioma de los tráilers a elección (inglés o español latino). Es una preferencia de cada teléfono y solo cambia los videos.",
        ),
        "2.2.2" to listOf(
            "La biblioteca de tu servidor Jellyfin se comparte con tu amigo o pareja: quien tiene la clave sube la lista (solo números de TMDB) y el otro la usa para marcar «Disponible» sin acceder al servidor. Requiere ejecutar library.sql en Supabase.",
        ),
        "2.2.3" to listOf(
            "Biblioteca compartida: en el teléfono con acceso al servidor ahora se ve si la lista se subió bien (y ya no dice que la pareja «todavía no comparte», que solo importa en el teléfono sin clave).",
        ),
        "2.2.4" to listOf(
            "Biblioteca compartida: el teléfono sin clave ahora baja la lista de todos sus amigos aceptados (ya no depende de cuál esté «activo») y, si no puede, dice por qué (sin sesión, sin amigos, o el amigo aún no la comparte).",
        ),
        "2.2.5" to listOf(
            "Biblioteca compartida automática: el teléfono sin clave la baja solo al abrir la app, apenas llega la lista de amigos y en cada ronda (cada 2 minutos), sin buscar un servidor que no puede usar.",
        ),
        "2.2.6" to listOf(
            "Arreglo: ya se puede compartir tu lista del servidor con tus amigos (fallaba al subirla).",
        ),
        "2.2.8" to listOf(
            "Icono adaptativo para mejorar la compatibilidad con lanzadores de Android.",
        ),
        "2.2.9" to listOf(
            "Nuevo «Ver una peli» en Juntos: elige el mood (tranqui, reírnos, acción, terror…) y propone, de sus candidatas, las que ya tienes disponibles y encajan. También puede elegir una al azar, o ampliar a todas.",
        ),
        "2.3.0" to listOf(
            "Chuba y Pepa suenan más a ellas: comentarios nuevos, más cortos y variados, que hablan de la película en vez de repetir sus manías en cada frase. También se renovó la descripción de su perfil.",
        ),
        "2.3.1" to listOf(
            "Perfil de Pepa con una frase más natural («La que va a su ritmo»).",
        ),
        "2.3.2" to listOf(
            "Ajustes más ordenado: cada grupo (Cuenta y pareja, Avisos, Películas, Servidor y enlaces, La app) se abre y se cierra, y cerrado muestra un resumen de lo configurado. La conexión al servidor y el registro de uso quedan plegados.",
        ),
        "2.3.3" to listOf(
            "Ajustes: los resúmenes de cada grupo son más detallados (sesión y amigos, avisos activos, idiomas y fuentes, servidor y búsqueda) y ya no muestran el apodo.",
        ),
        "2.3.4" to listOf(
            "Las películas que ya viste, con «me gustó» o con nota, ya no pueden aparecer como pendientes en Juntos ni en las listas de enlaces, aunque quedara una marca antigua de «quiero verla».",
            "Ajustes: el «hace 6 h» del resumen del servidor ya no se corta entre dos líneas.",
        ),
        "2.3.5" to listOf(
            "Nueva marca «Quiero tenerla» en el detalle de cada película: sirve para lo que quieres conseguir y guardar en tu servidor, la hayas visto o no. Es independiente de «Quiero verla» y solo queda en tu teléfono.",
            "En Ajustes > Mi servidor y enlaces hay un cuarto listado, «Las que quiero tener», con los enlaces de búsqueda numerados. Las que ya están en tu servidor salen solas de la lista.",
            "Al ponerle nota a una película que te gustó, aparece la opción «Quiero tenerla para verla de nuevo».",
        ),
        "2.3.6" to listOf(
            "Al poner la nota, la opción «Quiero tenerla para verla de nuevo» ahora está arriba de los números, bien visible y con interruptor (antes quedaba abajo y la hoja se cerraba al elegir la nota).",
        ),
        "2.3.7" to listOf(
            "«Ver una peli» ahora también ofrece las películas que ya tienes en tu servidor (o marcadas como disponibles) aunque nadie las haya marcado para ver. Quedan fuera las que ya viste, te gustaron, calificaste o descartaste, tú o tu pareja.",
            "El interruptor apagado de «Quiero tenerla para verla de nuevo» ahora se distingue mejor.",
        ),
        "2.3.8" to listOf(
            "«Ver una peli»: los documentales ya no aparecen en los moods de ficción (acción, terror, misterio, reírnos, romántica, animada). Siguen en «Para pensar», «Tranqui» y «Cualquiera».",
        ),
        "2.3.9" to listOf(
            "En el detalle de una película, el aviso de disponibilidad ahora dice de dónde viene: «En tu servidor como …» (con el nombre que tiene en Jellyfin), «En la biblioteca compartida de tu amigo» o «Marcada como disponible». El nombre aparece después de la próxima actualización del servidor.",
        ),
        "2.4.0" to listOf(
            "Servidor: las películas de Jellyfin que no traen número de TMDB ahora se reconocen por título y año (se busca una sola vez y queda guardado). Antes solo contaban las que traían el número, así que muchas de tu servidor salían como no disponibles. Al actualizar el servidor se muestra cuántas se reconocieron por título.",
        ),
        "2.4.1" to listOf(
            "Arreglo: si al abrir la app llegaba un match, tapaba el mensaje de bienvenida antes de poder leerlo. Ahora el match espera a que termine el mensaje.",
        ),
        "2.4.2" to listOf(
            "La app cambia de nombre: de Peli a Pelis. Se actualiza encima de la anterior sin perder nada (tus películas, marcas y ajustes siguen igual).",
        ),
        "2.4.3" to listOf(
            "En Ajustes > Mi servidor y enlaces hay un quinto listado, «Por conseguir (solo nombres)»: todas las películas que tú o tu pareja marcaron «Quiero verla» y que no están en el servidor, numeradas y solo con el nombre (en inglés, con el año), para copiar o compartir.",
        ),
    )

    private const val PREFS = "peli_prefs"
    private const val KEY_LAST_SEEN = "last_seen_version"

    /**
     * Novedades posteriores a la última versión vista, hasta la instalada. Guarda la versión
     * actual como vista. En la primera instalación no muestra nada.
     */
    fun takeUnseen(context: Context): List<Pair<String, List<String>>> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val last = prefs.getString(KEY_LAST_SEEN, null)
        prefs.edit().putString(KEY_LAST_SEEN, APP_VERSION).apply()
        if (last == null) return emptyList()
        return entries.entries
            .filter { Updater.isNewer(it.key, last) && !Updater.isNewer(it.key, APP_VERSION) }
            .map { it.key to it.value }
            .reversed()
    }
}
