package pe.edu.unap.ayniquest.data

import pe.edu.unap.ayniquest.model.Mission
import pe.edu.unap.ayniquest.model.TouristPlace

import pe.edu.unap.ayniquest.model.MapPoint
import java.text.Normalizer

/** Conservamos los ID que ya guarda DataStore en V2. */
object PlaceCatalog {
    const val CENTRO = "Centro Histórico y Arquitectura"
    const val MIRADORES = "Miradores Panorámicos"
    const val MUSEOS = "Museos y Espacios Tradicionales"
    const val BAHIA = "Orilla del Lago y Bahía hasta los Uros"
    val categories = listOf(CENTRO, MIRADORES, MUSEOS, BAHIA)
    val places = listOf(
        TouristPlace(
            id = "plaza",
            name = "Plaza Mayor de Puno",
            category = CENTRO,
            point = MapPoint(-15.8405572, -70.0279392),
            subtitle = "Busca la figura de Bolognesi entre los jardines frente a la Catedral.",
            story = "La plaza reúne la vida cívica de Puno y las fachadas del centro histórico. Al oeste, las escalinatas de la Catedral ofrecen otra perspectiva del monumento y los caminos del jardín.",
            fact = "Antes del monumento a Francisco Bolognesi había una pileta circular de bronce. El cambio se realizó en 1925.",
            sourceUrl = "https://es.wikipedia.org/wiki/Puno#En_el_centro_histórico_de_Puno",
            locationSource = "https://www.openstreetmap.org/way/23782595",
            wikiTitle = "Puno",
            wikiSection = "Plaza Mayor de Puno",
            wikiNextSection = "Iglesia San Juan",
            aliases = "Plaza de Armas Bolognesi"
        ),
        TouristPlace(
            id = "catedral",
            name = "Catedral Basílica de San Carlos Borromeo",
            aliases = "Catedral de Puno Catedral de la Plaza Mayor",
            subtitle = "Busca las sirenas que tocan música en la portada de piedra.",
            category = CENTRO,
            point = MapPoint(-15.84111111, -70.02916667),
            story = "Al oeste de la Plaza Mayor, la Catedral de Puno combina la arquitectura " +
                "barroca con motivos andinos. Su portada de piedra incluye flores, aves y otros " +
                "elementos de la región. La fachada principal fue concluida por el alarife " +
                "Simón de Asto entre 1750 y 1757. Fue declarada Patrimonio Histórico Cultural " +
                "de la Nación en 1972.",
            sourceUrl = "https://consultasenlinea.mincetur.gob.pe/fichaInventario/index.aspx?cod_Ficha=408",
            wikiTitle = "Catedral de Puno",
            locationSource = "https://es.wikipedia.org/wiki/Catedral_de_Puno",
            mission = Mission(
                title = "Lee la piedra",
                question = "¿Qué estilo combina la Catedral con elementos y motivos andinos?",
                options = listOf("Gótico", "Barroco", "Art déco"),
                correctIndex = 1,
                explanation = "Su arquitectura es barroca y su portada integra motivos del mundo andino."
            )
        ),
        TouristPlace(
            id = "corregidor",
            name = "Casa del Corregidor",
            category = CENTRO,
            point = MapPoint(-15.8405085, -70.0288428),
            subtitle = "Tras el balcón azul se esconde una casona que reúne arte y memoria.",
            story = "Esta casona virreinal del siglo XVII está al costado de la Plaza Mayor. Sus ambientes han acogido exposiciones de arte puneño y actividades culturales.",
            fact = "El azul del balcón reaparece en la escalera interior. Compara ambos detalles en la galería.",
            sourceUrl = "https://es.wikipedia.org/wiki/Puno#En_el_centro_histórico_de_Puno",
            locationSource = "https://www.openstreetmap.org/node/3161800026",
            wikiTitle = "Puno",
            wikiSection = "La Casa del Corregidor",
            wikiNextSection = "La vieja casona del Glorioso Colegio Nacional de San Carlos"
        ),
        TouristPlace(
            id = "lemos",
            name = "Balcón del Conde de Lemos",
            category = CENTRO,
            point = MapPoint(-15.8407, -70.0291),
            subtitle = "Levanta la mirada para descubrir un balcón que abraza dos fachadas.",
            story = "La tradición local vincula esta casa con la estancia del virrey Pedro Antonio Fernández de Castro, conde de Lemos, durante los años fundacionales de la ciudad.",
            fact = "El balcón cerrado de madera se proyecta sobre las dos calles. Desde la esquina se aprecia cómo se unen sus paneles bajo el alero.",
            sourceUrl = "https://consultasenlinea.mincetur.gob.pe/fichaInventario/index.aspx?cod_Ficha=411",
            locationSource = "https://www.selvaexploraperu.com/atractivo/411-balcon-del-conde-de-lemos/",
            wikiTitle = "Puno",
            wikiSection = "Balcón del Conde de Lemos",
            wikiNextSection = "Museo Municipal Carlos Dreyer"
        ),
        TouristPlace(
            id = "lima",
            name = "Jirón Lima",
            category = CENTRO,
            point = MapPoint(-15.8395619, -70.0278896),
            subtitle = "Recorre a pie el paseo que conecta dos plazas de Puno.",
            story = "El tramo peatonal del jirón Lima une la Plaza Mayor con el parque Manuel Pino. A lo largo de unas pocas cuadras alternan balcones, tiendas y lugares de encuentro.",
            fact = "Desde el paseo puedes pasar del entorno de la Catedral al de San Juan Bautista sin salir del centro histórico.",
            sourceUrl = "https://es.wikipedia.org/wiki/Puno#En_el_centro_histórico_de_Puno",
            locationSource = "https://www.openstreetmap.org/way/175607735",
            wikiTitle = "Puno",
            wikiSection = "Jirón Lima",
            aliases = "Jr Lima peatonal"
        ),
        TouristPlace(
            id = "pino",
            name = "Parque Manuel Pino",
            category = CENTRO,
            point = MapPoint(-15.8377682, -70.0280244),
            subtitle = "Busca la figura de Manuel Pino frente al santuario de la Candelaria.",
            story = "El parque se abre en uno de los extremos del paseo peatonal del jirón Lima. A sus lados están la iglesia de San Juan Bautista y la antigua casona del Colegio San Carlos.",
            fact = "El monumento central recuerda a Manuel Pino, héroe de la guerra del Pacífico. El pueblo de Puno lo levantó en 1901.",
            sourceUrl = "https://es.wikipedia.org/wiki/Puno#En_el_centro_histórico_de_Puno",
            locationSource = "https://www.openstreetmap.org/way/23782585",
            wikiTitle = "Puno",
            wikiSection = "Parque Manuel Pino",
            wikiNextSection = "Busto de Bolívar en el parque Manuel Pino",
            aliases = "Parque Pino"
        ),
        TouristPlace(
            id = "sanjuan",
            name = "Santuario de la Virgen de la Candelaria",
            category = CENTRO,
            point = MapPoint(-15.8378911, -70.0288002),
            subtitle = "Descubre la iglesia San Juan Bautista y sus tres puertas frente al parque Pino.",
            story = "El templo guarda la imagen de la Virgen de la Candelaria, figura central de la celebración que reúne a músicos, danzantes y devotos en Puno cada febrero.",
            fact = "El templo comenzó como capilla. Observa los arcos apuntados de su portada y compáralos con la piedra tallada de la Catedral.",
            sourceUrl = "https://es.wikipedia.org/wiki/Puno#En_el_centro_histórico_de_Puno",
            locationSource = "https://www.openstreetmap.org/way/225903400",
            wikiTitle = "Puno",
            wikiSection = "Iglesia San Juan",
            wikiNextSection = "Parque Manuel Pino",
            aliases = "Iglesia San Juan Bautista Templo de San Juan"
        ),
        TouristPlace(
            id = "deustua",
            name = "Arco Deustua",
            subtitle = "Descubre las dos fechas talladas en el arco y sus glorietas.",
            category = CENTRO,
            point = MapPoint(-15.83469315, -70.02893418),
            story = "Este monumento de piedra labrada se encuentra en el barrio Independencia, " +
                "a tres cuadras del Parque Pino. Fue edificado bajo la dirección del general " +
                "Alejandro Deustua en 1847, año que aparece en la parte superior del arco. " +
                "Sus medias glorietas laterales señalan su culminación en 1849. Para su " +
                "construcción se utilizaron bloques de las canteras de Vilque.",
            sourceUrl = "https://consultasenlinea.mincetur.gob.pe/fichaInventario/index.aspx?cod_Ficha=954",
            wikiTitle = "Puno",
            wikiSection = "Arco Deustua",
            wikiNextSection = "Cerrito de Huajsapata",
            locationSource = "https://www.openstreetmap.org/node/10200314617",
            mission = Mission(
                title = "Una fecha en el arco",
                question = "¿Qué año de edificación aparece en la parte superior del Arco Deustua?",
                options = listOf("1821", "1910", "1847"),
                correctIndex = 2,
                explanation = "El arco lleva la fecha 1847; las glorietas laterales se culminaron en 1849."
            )
        ),
        TouristPlace(
            id = "huajsapata",
            name = "Cerrito de Huajsapata",
            subtitle = "Mira Puno y el Titicaca desde la cima junto a Manco Cápac.",
            category = MIRADORES,
            point = MapPoint(-15.84088889, -70.03133333),
            story = "Este mirador natural se levanta al oeste de la Plaza Mayor de Puno. " +
                "Desde sus senderos se observan la ciudad y el lago Titicaca. En su cima se " +
                "encuentra una escultura de Manco Cápac, ejecutada por la Municipalidad " +
                "Provincial de Puno entre 1980 y 1986 en reemplazo de una antigua talla de piedra. " +
                "El lugar forma parte de la historia y las tradiciones de la ciudad.",
            sourceUrl = "https://consultasenlinea.mincetur.gob.pe/fichaInventario/index.aspx?cod_Ficha=956",
            wikiTitle = "Puno",
            wikiSection = "Cerrito de Huajsapata",
            wikiNextSection = "La Casa del Corregidor",
            locationSource = "https://www.openstreetmap.org/way/524668506",
            mission = Mission(
                title = "El guardián del mirador",
                question = "¿A quién representa la escultura en la cima de Huajsapata?",
                options = listOf("Manco Cápac", "Simón Bolívar", "Túpac Amaru II"),
                correctIndex = 0,
                explanation = "La escultura representa a Manco Cápac, figura de la tradición fundacional inca."
            )
        ),
        TouristPlace(
            id = "kuntur",
            name = "Mirador Kuntur Wasi",
            category = MIRADORES,
            point = MapPoint(-15.8471749, -70.0299742),
            subtitle = "Una escalera en la ladera conduce a las alas abiertas del cóndor.",
            story = "Kuntur Wasi significa «casa del cóndor». Desde la parte alta se ven las calles de Puno, las colinas y el contorno de la bahía. La escultura de metal señala el punto de observación.",
            fact = "Las alas extendidas de la escultura miden unos once metros de extremo a extremo.",
            sourceUrl = "https://es.wikipedia.org/wiki/Puno#En_la_ciudad_de_Puno",
            locationSource = "https://www.openstreetmap.org/relation/5824037",
            wikiTitle = "Puno",
            wikiSection = "Mirador Kuntur Wasi",
            wikiNextSection = "Parque Mirador Puma Uta",
            aliases = "Casa del Cóndor Mirador El Cóndor Kunturwasi"
        ),
        TouristPlace(
            id = "puma",
            name = "Mirador Puma Uta",
            category = MIRADORES,
            point = MapPoint(-15.8202693, -70.0287285),
            subtitle = "En Alto Puno, un puma vigila la ciudad desde una fuente.",
            story = "Este parque mirador está al norte de la ciudad. Desde aquí se observa la bahía interior y el crecimiento de Puno sobre las laderas desde un ángulo distinto al de Kuntur Wasi.",
            fact = "La composición reúne al puma, representado como guardián de la ciudad, y una fuente que evoca las aguas del Titicaca.",
            sourceUrl = "https://es.wikipedia.org/wiki/Puno#En_la_ciudad_de_Puno",
            locationSource = "https://www.openstreetmap.org/node/3802652614",
            wikiTitle = "Puno",
            wikiSection = "Parque Mirador Puma Uta",
            wikiNextSection = "Malecón ecoturístico de la bahía de los Incas",
            aliases = "Puma Uta PumaUta Parque Mirador"
        ),
        TouristPlace(
            id = "milenario",
            name = "Mirador Puno Milenario",
            category = MIRADORES,
            point = MapPoint(-15.8203988, -70.028275),
            subtitle = "Observa cómo las laderas se abren hacia la bahía al entrar en Puno.",
            story = "La ficha del mirador lo sitúa en la vía 3S, a la altura del número 1675. La vista permite comparar el relieve de la ciudad con la superficie abierta del lago.",
            fact = "Para orientarte, busca el cambio entre la cuadrícula de calles del centro y las curvas que traza la carretera en las laderas.",
            sourceUrl = "https://au.trip.com/travel-guide/attraction/puno/mirador-puno-milenario-138333186?poiType=3",
            locationSource = "https://www.google.com/maps/search/?api=1&query=Mirador+Puno+Milenario&query_place_id=ChIJ7xz1gslpXZER2_75ZvxtBgU",
            wikiTitle = "Puno",
            photoContext = "Bahía de Puno vista desde un muelle. Foto de contexto, tomada fuera del mirador.",
            directionsNote = "Acceso por la carretera 3S, número 1675. Código de ubicación 5XHC+RM, Puno."
        ),
        TouristPlace(
            id = "dreyer",
            name = "Museo Municipal Carlos Dreyer",
            category = MUSEOS,
            point = MapPoint(-15.8407969, -70.0295443),
            subtitle = "Viaja por el altiplano a través de cerámicas, textiles y piezas de metal.",
            story = "La colección municipal reúne arte preincaico e incaico, esculturas de piedra, orfebrería y testimonios de la historia de Puno. La galería muestra una vitrina con vasos ceremoniales.",
            fact = "Además de objetos arqueológicos, el museo conserva monedas y documentos relacionados con la fundación española de Puno.",
            sourceUrl = "https://es.wikipedia.org/wiki/Puno#En_el_centro_histórico_de_Puno",
            locationSource = "https://www.openstreetmap.org/node/2524652382",
            wikiTitle = "Puno",
            wikiSection = "Museo Municipal Carlos Dreyer",
            wikiNextSection = "Arco Deustua"
        ),
        TouristPlace(
            id = "coca",
            name = "Museo de la Coca y Costumbres",
            category = MUSEOS,
            point = MapPoint(-15.8418816, -70.0292561),
            subtitle = "Conoce el lugar que ocupa la hoja de coca en las tradiciones andinas.",
            story = "El museo está en el jirón Ilave, detrás de la Catedral. Presenta usos tradicionales de la hoja de coca y prácticas rituales que forman parte de la memoria cultural andina.",
            fact = "En el recorrido se cruzan dos formas de conocer una planta, su aspecto botánico y el significado de sus hojas en las ceremonias.",
            sourceUrl = "https://consultasenlinea.mincetur.gob.pe/fichaInventario/index.aspx?cod_Ficha=11806",
            locationSource = "https://www.openstreetmap.org/node/4806275723",
            wikiTitle = "Puno",
            photoContext = "Hoja de coca fotografiada en Takiwasi, Perú. Imagen botánica de contexto, fuera del museo."
        ),
        TouristPlace(
            id = "royedi",
            name = "Museo de Fauna Royedi",
            category = MUSEOS,
            point = MapPoint(-15.8357125, -70.0152656),
            subtitle = "Acércate a la diversidad de aves y peces del entorno del Titicaca.",
            story = "En el sector del muelle, Royedi dedica su espacio a la fauna. La fotografía de contexto permite fijarse en el pico y el plumaje del zambullidor del Titicaca antes de observar las aves de la bahía.",
            fact = "En mayo de 2023, la Municipalidad Provincial de Puno reconoció al museo por el Día Internacional de los Museos mediante la resolución de alcaldía 237.",
            sourceUrl = "https://portal.munipuno.gob.pe/es/resoluciones-de-alcaldia-2023",
            locationSource = "https://www.google.com/maps/search/?api=1&query=Museo+de+Fauna+Royedi&query_place_id=ChIJFZwlWnhpXZERmbuQUb3ee-Q",
            wikiTitle = "Puno",
            photoContext = "Zambullidor del Titicaca en el agua. Foto de fauna local, fuera de la colección.",
            directionsNote = "Referencia del museo · código de ubicación 5X7M+PV9, Puno."
        ),
        TouristPlace(
            id = "laykakota",
            name = "Mercado Laykakota",
            category = MUSEOS,
            point = MapPoint(-15.8465155, -70.0207419),
            subtitle = "Descubre un espacio de intercambio cotidiano en el sur de Puno.",
            story = "El mercado se ubica en el entorno de la avenida El Sol. Su historia forma parte del crecimiento de los barrios del sur de la ciudad y de sus redes de abastecimiento.",
            fact = "La publicación municipal Apuntes históricos de Puno lo identifica junto con Bellavista y el Mercado Central entre los mercados tradicionales de la ciudad.",
            sourceUrl = "https://portal.munipuno.gob.pe/sites/default/files/archivos-mpp-2022/APUNTES-HistoricosPuno-c.pdf#page=61",
            locationSource = "https://www.openstreetmap.org/way/844868600",
            wikiTitle = "Mercado Laykakota",
            aliases = "Laikakota Laykacota",
            photoContext = "Escena de mercado en Puno. La ubicación exacta de la fotografía no está confirmada como Laykakota."
        ),
        TouristPlace(
            id = "puerto",
            name = "Puerto Muelle de Puno",
            category = BAHIA,
            point = MapPoint(-15.8352577, -70.0147647),
            subtitle = "Entre embarcaciones y totorales comienza la ruta hacia las islas.",
            story = "El puerto ha sido un punto de intercambio entre las orillas peruana y boliviana del Titicaca. Desde el sector del muelle turístico se aprecia el tránsito entre la ciudad y el lago.",
            fact = "El faro de franjas rojas y blancas es una referencia visual del puerto. Puedes buscarlo al ampliar las vistas del muelle.",
            sourceUrl = "https://es.wikipedia.org/wiki/Puno#En_la_ciudad_de_Puno",
            locationSource = "https://www.openstreetmap.org/way/375792899",
            wikiTitle = "Puno",
            wikiSection = "Puerto de Puno",
            wikiNextSection = "Isla Esteves",
            aliases = "Puerto de Puno muelle turístico embarcadero"
        ),
        TouristPlace(
            id = "malecon",
            name = "Malecón Ecoturístico Bahía de los Incas",
            category = BAHIA,
            point = MapPoint(-15.8317631, -70.0163498),
            subtitle = "Sigue el paseo que separa la laguna interior de la bahía.",
            story = "El malecón se apoya en un dique artificial. Desde su recorrido se pueden comparar las aguas junto a la ciudad y los espacios abiertos del Titicaca. Las imágenes muestran los motivos pintados sobre el paseo.",
            fact = "El dique permite caminar alrededor de un kilómetro junto al lago, a más de 3 800 metros sobre el nivel del mar.",
            sourceUrl = "https://es.wikipedia.org/wiki/Puno#En_la_ciudad_de_Puno",
            locationSource = "https://www.openstreetmap.org/way/676434046",
            wikiTitle = "Puno",
            wikiSection = "Malecón ecoturístico de la bahía de los Incas",
            wikiNextSection = "Puerto de Puno",
            aliases = "Malecón de Puno malecón Titicaca"
        ),
        TouristPlace(
            id = "yavari",
            name = "Buque Museo Yavarí",
            category = BAHIA,
            point = MapPoint(-15.8234284, -70.0054119),
            subtitle = "Sube a bordo de la historia de la navegación en el Titicaca.",
            story = "El Yavarí conserva la memoria de la flota que navegó el lago entre el siglo XIX y comienzos del XX. Su casco de hierro y sus instrumentos ayudan a imaginar la vida a bordo.",
            fact = "La maquinaria incluye un motor sueco Bolinder instalado en 1914. Amplía la fotografía de la sala de máquinas para ver sus piezas.",
            sourceUrl = "https://museos.cultura.pe/sites/default/files/publicaciones/pdf/Gu%C3%ADa%20de%20Museos%202023%20%28preliminar%29_0.pdf#page=396",
            locationSource = "https://www.openstreetmap.org/node/6094333286",
            wikiTitle = "Puno",
            aliases = "Barco Yavari",
            directionsNote = "Punto de amarre de referencia. Confirma con el museo la ubicación del barco antes de ir."
        ),
        TouristPlace(
            id = "esteves",
            name = "Isla Esteves",
            category = BAHIA,
            point = MapPoint(-15.82722222, -69.9925),
            subtitle = "Busca la silueta de la isla frente al litoral de Puno.",
            story = "La isla está en la bahía interior del lago Titicaca. El edificio que ocupa la parte alta se reconoce desde el agua y ayuda a orientarse entre la ribera urbana y los totorales.",
            fact = "La vista desde el lago permite distinguir el perfil rocoso de Esteves y compararlo con las superficies de totora de las islas flotantes.",
            sourceUrl = "https://es.wikipedia.org/wiki/Isla_Esteves",
            locationSource = "https://www.openstreetmap.org/way/226747510",
            wikiTitle = "Isla Esteves",
            aliases = "Isla Estevez"
        ),
        TouristPlace(
            id = "uros",
            name = "Islas Flotantes de los Uros",
            category = BAHIA,
            point = MapPoint(-15.8163443, -69.9719069),
            subtitle = "Descubre cómo la totora da forma al suelo, las viviendas y las embarcaciones.",
            story = "Las familias de los Uros construyen y mantienen islas artificiales en la bahía de Puno. Sobre una base de raíces y totora colocan sucesivas capas de tallos. La vida en el lago exige renovar esa superficie.",
            fact = "La totora cumple varias funciones a la vez. Se ve bajo los pies, en las paredes tejidas de las casas y en las balsas.",
            sourceUrl = "https://es.wikipedia.org/wiki/Islas_flotantes_de_los_uros",
            locationSource = "https://www.openstreetmap.org/node/1764388330",
            wikiTitle = "Islas flotantes de los uros",
            aliases = "Islas flotantes Uru totorales",
            directionsNote = "El marcador representa el conjunto de islas. Las indicaciones a pie llegan al muelle de Puno. Desde allí se continúa en embarcación."
        )
    )
    val missions = places.filter { it.mission != null }
    val totalPoints = missions.sumOf { requireNotNull(it.mission).points }
    fun find(id: String) = places.find { it.id == id }

    // Se puede escribir "yavari" y "condor" sin tildes.
    private fun normalize(text: String) = Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")

    fun search(query: String, category: String? = null): List<TouristPlace> {
        val terms = normalize(query.trim()).split(Regex("\\s+"))
        return places.filter { place ->
            val text = normalize(place.name + " " + place.aliases)
            (category == null || category == place.category) && terms.all { it in text }
        }
    }
}
