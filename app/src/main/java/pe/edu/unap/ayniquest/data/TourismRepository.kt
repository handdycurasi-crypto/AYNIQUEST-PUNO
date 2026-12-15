package pe.edu.unap.ayniquest.data

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import pe.edu.unap.ayniquest.model.TouristPlace

data class TourismArticle(val title: String, val text: String, val url: String, val cityContext: Boolean)

class TourismRepository {
    private val cache = mutableMapOf<String, String>()
    private val mutex = Mutex()

    /** MediaWiki no necesita token. Las consultas de Puno se comparten entre dos lugares. */
    suspend fun load(place: TouristPlace): TourismArticle = withContext(Dispatchers.IO) {
        mutex.withLock {
            val body = cache[place.wikiTitle] ?: fetch(place.wikiTitle)
            val article = WikipediaParser.parse(body, place)
            // Una respuesta fallida no se guarda: el botón de reintento debe volver a la red.
            cache[place.wikiTitle] = body
            article
        }
    }

    private fun fetch(title: String): String {
        val parameters = linkedMapOf(
            "action" to "query", "format" to "json", "formatversion" to "2",
            "prop" to "extracts", "explaintext" to "1", "exsectionformat" to "wiki",
            "redirects" to "1", "titles" to title
        )
        if (title != "Puno") parameters["exintro"] = "1"
        val query = parameters.entries.joinToString("&") {
            "${it.key}=${URLEncoder.encode(it.value, "UTF-8") }"
        }
        val connection = URL("https://es.wikipedia.org/w/api.php?$query").openConnection() as HttpURLConnection
        return try {
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("User-Agent", "AYNIQUEST/3.0 (SIS227; UNA Puno educational Android app)")
            connection.setRequestProperty("Accept", "application/json")
            if (connection.responseCode != HttpURLConnection.HTTP_OK) throw IOException("API no disponible")
            // Tamaño acotado para evitar respuestas inesperadamente grandes.
            val bytes = connection.inputStream.use { it.readBytesLimited(2_000_000) }
            bytes.toString(Charsets.UTF_8)
        } finally {
            connection.disconnect()
        }
    }

    private fun java.io.InputStream.readBytesLimited(limit: Int): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var count: Int
        while (read(buffer).also { count = it } != -1) {
            if (out.size() + count > limit) throw IOException("Respuesta demasiado grande")
            out.write(buffer, 0, count)
        }
        return out.toByteArray()
    }
}

object WikipediaParser {
    fun parse(body: String, place: TouristPlace): TourismArticle {
        val root = JSONObject(body)
        if (root.has("error")) throw IOException("MediaWiki devolvió un error")
        val page = root.optJSONObject("query")?.optJSONArray("pages")?.optJSONObject(0)
            ?: throw IOException("Respuesta sin artículo")
        if (page.optBoolean("missing", false) || page.optBoolean("invalid", false)) {
            throw IOException("Artículo no encontrado")
        }
        val extract = page.optString("extract").trim()
        if (extract.isBlank()) throw IOException("Artículo sin texto")
        val section = place.wikiSection?.let { heading ->
            // En Puno estos atractivos son apartados en texto, no artículos independientes.
            val start = Regex("(?m)^${Regex.escape(heading)}\\s*$").find(extract)
            if (start == null) null else {
                val rest = extract.substring(start.range.last + 1).trimStart()
                val end = place.wikiNextSection?.let {
                    Regex("(?m)^${Regex.escape(it)}\\s*$").find(rest)?.range?.first
                } ?: Regex("(?m)^={2,}.*={2,}\\s*$").find(rest)?.range?.first ?: rest.length
                rest.substring(0, end).trim().takeIf { it.isNotBlank() }
            }
        }
        val isContext = place.wikiTitle == "Puno" && section == null
        val text = (section ?: extract.substringBefore("\n=="))
            .replace("\u200B", "").replace(Regex("\\[[0-9]+]"), "").trim()
            .let { if (it.length <= 1100) it else it.take(1100).substringBeforeLast(' ') + "…" }
        val title = if (isContext) "Contexto de Puno" else place.name
        val anchor = if (section != null) "#" + URLEncoder.encode(place.wikiSection!!.replace(' ', '_'), "UTF-8") else ""
        return TourismArticle(
            title, text,
            "https://es.wikipedia.org/wiki/" + URLEncoder.encode(place.wikiTitle.replace(' ', '_'), "UTF-8") + anchor,
            isContext
        )
    }
}
