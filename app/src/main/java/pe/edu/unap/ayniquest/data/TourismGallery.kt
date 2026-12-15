package pe.edu.unap.ayniquest.data

import androidx.annotation.DrawableRes
import pe.edu.unap.ayniquest.R

/** El ID de Commons abre la ficha original aunque cambie el nombre del archivo. */
data class TourismPhoto(
    @DrawableRes val image: Int,
    val title: String,
    val date: String,
    val author: String,
    val license: String,
    val pageId: Int,
    val description: String,
    val archive: Boolean = false
) {
    val source get() = "https://commons.wikimedia.org/?curid=$pageId"
    val licenseUrl get() = when (license) {
        "CC BY-SA 2.0" -> "https://creativecommons.org/licenses/by-sa/2.0/"
        "CC BY-SA 4.0" -> "https://creativecommons.org/licenses/by-sa/4.0/"
        "CC BY 4.0" -> "https://creativecommons.org/licenses/by/4.0/"
        "CC BY-SA 3.0" -> "https://creativecommons.org/licenses/by-sa/3.0/"
        "CC BY 2.0" -> "https://creativecommons.org/licenses/by/2.0/"
        "CC0" -> "https://creativecommons.org/publicdomain/zero/1.0/"
        else -> source
    }
}

object TourismGallery {
    // La portada es la primera foto. Un recurso local sirve para la ficha, el mapa y la galería.
    private val cathedral = listOf(
        TourismPhoto(R.drawable.catedral, "Desde la Plaza Mayor", "2012",
            "Murray Foubister", "CC BY-SA 2.0", 51806471,
            "Las torres enmarcan la portada. Al pie de las gradas, el jardín y el monumento dibujan el eje de la plaza."),
        TourismPhoto(R.drawable.catedral_archivo, "La portada en el archivo", "Publicada en enero de 1926",
            "The West Coast Leader, Ltd. · Ciudad y Campo y Caminos, n.º 14 · Colección J. A. Barandiarán",
            "Dominio público", 184068821, "La publicación muestra la portada ya terminada. La fecha corresponde a la revista.", true),
        TourismPhoto(R.drawable.catedral_charango, "Música tallada en piedra", "2020",
            "Ciudades", "CC BY-SA 4.0", 88752871,
            "Busca la cola de la sirena entre las hojas y sigue sus brazos hasta el pequeño instrumento de cuerda."),
        TourismPhoto(R.drawable.catedral_tarde, "Las torres al anochecer", "2018",
            "Raul Padilla Montoya", "CC BY-SA 4.0", 72640872,
            "La iluminación destaca los campanarios y el relieve de la piedra al caer el sol.")
    )
    private val arch = listOf(
        TourismPhoto(R.drawable.deustua, "El arco de piedra", "2017",
            "Yoshua29.ydsr", "CC BY-SA 4.0", 62987589,
            "El pavimento conduce la mirada hasta el arco y las casas que se ven al otro lado."),
        TourismPhoto(R.drawable.arco_archivo, "El arco y la muralla", "Publicada en marzo–abril de 1925",
            "The West Coast Leader, Ltd. · Ciudad y Campo y Caminos, n.º 6", "Dominio público", 182769939,
            "En la imagen de archivo se distingue el muro lateral sobre el terreno abierto. La fecha es la de publicación.", true),
        TourismPhoto(R.drawable.arco_actual, "El arco en el barrio", "2022",
            "Abelchristian111", "CC BY-SA 4.0", 153417263,
            "Una vista amplia muestra cómo las fachadas y el adoquinado rodean hoy el monumento."),
        TourismPhoto(R.drawable.arco_plaza, "Bajo el arco", "2018",
            "Jordan Israel", "CC BY-SA 4.0", 73211469,
            "El contraste entre el cielo y la piedra deja ver los ornamentos en lo alto del arco.")
    )
    private val hill = listOf(
        TourismPhoto(R.drawable.huajsapata_cima, "Manco Cápac sobre Puno", "2025",
            "Charmander 31", "CC BY 4.0", 163984813,
            "La figura de Manco Cápac se alza sobre un pedestal blanco y azul, con la ciudad al fondo."),
        TourismPhoto(R.drawable.huajsapata_mirador, "Desde el mirador", "2023",
            "Ordzonhyd Rudyard Tarco Palomino", "CC BY 4.0", 143882060,
            "Desde detrás de la escultura se ve un arcoíris que parece tocar la ciudad."),
        TourismPhoto(R.drawable.huajsapata_panorama, "Puno desde lo alto", "2023",
            "Ordzonhyd Rudyard Tarco Palomino", "CC BY 4.0", 143882075,
            "La vista desde Huajsapata permite seguir el trazado de las calles hasta el lago Titicaca.")
    )

    fun photos(placeId: String) = when (placeId) {
        "catedral" -> cathedral
        "deustua" -> arch
        "huajsapata" -> hill
        "plaza" -> listOf(
            TourismPhoto(R.drawable.plaza, "La plaza en el Bicentenario", "2021",
                "Ciudades", "CC BY-SA 4.0", 147531737,
                "Un letrero de 2021 enmarca las torres de la Catedral."),
            TourismPhoto(R.drawable.plaza_dos, "Caminos del jardín", "2023",
                "Ordzonhyd Rudyard Tarco Palomino", "CC BY 4.0", 143882842,
                "Una mirada a la plaza desde el borde del jardín.")
        )
        "corregidor" -> listOf(
            TourismPhoto(R.drawable.corregidor_dos, "El balcón azul", "2025",
                "Omar Vega Ramos", "CC BY-SA 4.0", 167911273,
                "La fachada amarilla contrasta con la madera pintada."),
            TourismPhoto(R.drawable.corregidor, "Escalera interior", "2017",
                "BrunoLocatelli", "CC BY-SA 4.0", 62122766,
                "La escalera conduce la mirada hacia el patio.")
        )
        "lemos" -> listOf(
            TourismPhoto(R.drawable.balcon, "La esquina del conde", "2025",
                "Omar Vega Ramos", "CC BY-SA 4.0", 179692477,
                "El balcón se prolonga sobre las dos caras de la casa."),
            TourismPhoto(R.drawable.lemos_dos, "La casa desde la calle", "2025",
                "Omar Vega Ramos", "CC BY-SA 4.0", 179692480,
                "Observa la estructura de madera bajo el tejado.")
        )
        "lima" -> listOf(
            TourismPhoto(R.drawable.lima_dos, "Caminando por el centro", "2023",
                "Ordzonhyd Rudyard Tarco Palomino", "CC BY 4.0", 143883509,
                "Lámparas y banderines cruzan el paseo peatonal."),
            TourismPhoto(R.drawable.lima, "Señales del recorrido", "2023",
                "Ordzonhyd Rudyard Tarco Palomino", "CC BY 4.0", 143883502,
                "El parque Pino y el Arco Deustua comparten dirección en las señales.")
        )
        "pino" -> listOf(
            TourismPhoto(R.drawable.pino, "El parque al atardecer", "2025",
                "Omar Vega Ramos", "CC BY-SA 4.0", 174898232,
                "El frente del colegio acompaña al jardín central."),
            TourismPhoto(R.drawable.pino_dos, "Frente al santuario", "2023",
                "Ordzonhyd Rudyard Tarco Palomino", "CC BY 4.0", 143882353,
                "La iglesia se distingue al otro lado del parque.")
        )
        "sanjuan" -> listOf(
            TourismPhoto(R.drawable.templo, "Las puertas del templo", "2023",
                "Ordzonhyd Rudyard Tarco Palomino", "CC BY 4.0", 143882354,
                "Tres arcos marcan la entrada del santuario."),
            TourismPhoto(R.drawable.templo_dos, "Desde el parque", "2023",
                "Ordzonhyd Rudyard Tarco Palomino", "CC BY 4.0", 143882356,
                "Los remates de la portada se recortan contra el cielo.")
        )
        "kuntur" -> listOf(
            TourismPhoto(R.drawable.condor, "El cóndor y la ciudad", "2023",
                "Ordzonhyd Rudyard Tarco Palomino", "CC BY 4.0", 143883080,
                "Las alas extendidas se recortan sobre el lago."),
            TourismPhoto(R.drawable.condor_dos, "La bahía desde arriba", "2023",
                "Ordzonhyd Rudyard Tarco Palomino", "CC BY 4.0", 143883093,
                "Las calles descienden desde la ladera hasta el agua."),
            TourismPhoto(R.drawable.kuntur, "Puno al anochecer", "2025",
                "Beluiza", "CC BY 4.0", 201790056,
                "Una vista de las luces urbanas desde el mirador.")
        )
        "puma" -> listOf(
            TourismPhoto(R.drawable.puma, "El guardián de Alto Puno", "2010",
                "Santiagostucchi", "CC BY-SA 4.0", 62328222,
                "El puma domina la fuente desde lo alto de su pedestal.")
        )
        "milenario" -> listOf(
            TourismPhoto(R.drawable.paisaje, "Contexto · bahía de Puno", "2024",
                "Gato andino", "CC BY 4.0", 201796823,
                "Vista desde el segundo muelle. No corresponde a una toma desde Puno Milenario.")
        )
        "dreyer" -> listOf(
            TourismPhoto(R.drawable.dreyer, "La esquina del museo", "2025",
                "Omar Vega Ramos", "CC BY-SA 4.0", 164085400,
                "El nombre del museo aparece sobre el muro exterior."),
            TourismPhoto(R.drawable.dreyer_dos, "Keros en exposición", "2025",
                "Alvaro Aruquipa", "CC0", 163985215,
                "Vasos ceremoniales de la colección del Museo Carlos Dreyer.")
        )
        "coca" -> listOf(
            TourismPhoto(R.drawable.hojas, "Contexto · hoja de coca", "2014",
                "Maria Lentzou/Archivo Centro Takiwasi", "CC BY-SA 4.0", 111873713,
                "Estudio botánico realizado en Takiwasi, Perú. No muestra las salas del museo.")
        )
        "royedi" -> listOf(
            TourismPhoto(R.drawable.fauna, "Contexto · zambullidor del Titicaca", "2024",
                "CLAUDIOLD", "CC BY-SA 4.0", 160609944,
                "Ave fotografiada en el agua. La imagen ilustra la fauna del lago y no una pieza de Royedi.")
        )
        "laykakota" -> listOf(
            TourismPhoto(R.drawable.feria_dos, "Contexto · mercados de Puno", "2021",
                "JoshelinAgar", "CC BY-SA 4.0", 113931132,
                "Pétalos alrededor de puestos de un mercado puneño. No se ha confirmado el recinto."),
            TourismPhoto(R.drawable.feria, "Contexto · un puesto en Puno", "2025",
                "Codas", "CC BY-SA 4.0", 171766625,
                "Fotografía de comercio tradicional en Puno, sin identificación del mercado específico.")
        )
        "puerto" -> listOf(
            TourismPhoto(R.drawable.puerto, "Embarcaciones del puerto", "2023",
                "Ordzonhyd Rudyard Tarco Palomino", "CC BY 4.0", 143883902,
                "Una vista de la ribera y las embarcaciones amarradas."),
            TourismPhoto(R.drawable.puerto_tres, "El faro de Puno", "2023",
                "Ordzonhyd Rudyard Tarco Palomino", "CC BY 4.0", 143883913,
                "Las franjas rojas y blancas destacan sobre el muelle.")
        )
        "malecon" -> listOf(
            TourismPhoto(R.drawable.malecon, "El paseo de colores", "2023",
                "Ordzonhyd Rudyard Tarco Palomino", "CC BY 4.0", 143881713,
                "Los dibujos del pavimento acompañan el recorrido a orillas del agua."),
            TourismPhoto(R.drawable.malecon_dos, "Mirando hacia las laderas", "2023",
                "Ordzonhyd Rudyard Tarco Palomino", "CC BY 4.0", 143881743,
                "La curva del paseo sigue el contorno de la bahía.")
        )
        "yavari" -> listOf(
            TourismPhoto(R.drawable.yavari, "Perfil del Yavarí", "2003",
                "Gusjer", "CC BY 2.0", 11638811,
                "Vista del casco del buque entre los totorales."),
            TourismPhoto(R.drawable.navio, "Junto al embarcadero", "2010",
                "Nils Öberg", "CC0", 178630902,
                "El acceso al barco visto desde el muelle en 2010."),
            TourismPhoto(R.drawable.yavari_dos, "Sala de máquinas", "2010",
                "Nils Öberg", "CC0", 178630903,
                "El motor Bolinder visto desde el interior de la nave.")
        )
        "esteves" -> listOf(
            TourismPhoto(R.drawable.esteves_dos, "La isla desde el agua", "Fecha de toma no documentada",
                "Dr. Eugen Lehle", "CC BY-SA 3.0", 5462383,
                "La silueta de la isla destaca sobre la superficie del lago."),
            TourismPhoto(R.drawable.esteves, "En la orilla", "2015",
                "Diego Delso", "CC BY-SA 4.0", 43198620,
                "Una vista más cercana de la ribera de la isla.")
        )
        "uros" -> listOf(
            TourismPhoto(R.drawable.uros, "Entre los totorales", "2015",
                "Diego Delso", "CC BY-SA 4.0", 43196411,
                "Las viviendas y las plataformas comparten los tonos dorados de la totora."),
            TourismPhoto(R.drawable.uros_dos, "La vida en las islas", "2023",
                "Ordzonhyd Rudyard Tarco Palomino", "CC BY 4.0", 143883691,
                "Las paredes de fibras y la base vegetal se distinguen de cerca.")
        )
        else -> emptyList()
    }

    // Fuentes de los tres datos: fichas 408, 954 y 956 de MINCETUR, enlazadas en el detalle.
    fun fact(placeId: String) = when (placeId) {
        "catedral" -> "Dos sirenas tocan pequeños instrumentos de cuerda entre los relieves de la portada. Amplía la foto y busca las cuerdas del charango."
        "deustua" -> "El arco y sus glorietas llevan fechas distintas. En la parte superior se lee 1847 y en las dos medias glorietas, 1849."
        "huajsapata" -> "Hace siglos, el Qhapaq Ñan pasaba por Huajsapata y seguía hacia Chucuito. Hoy puedes mirar desde lo alto la ciudad que creció a sus pies."
        else -> ""
    }

    fun comparison(placeId: String) = when (placeId) {
        "catedral" -> "En el recorte de 1926 y en la vista de 2012 se reconoce el arco central entre las columnas. El encuadre más amplio deja ver las dos torres y los jardines de la plaza."
        "deustua" -> "En la publicación de 1925 se ve el muro junto a una ladera abierta. En la foto de 2022, el arco se integra en una calle adoquinada, entre edificios y faroles."
        else -> null
    }
}
