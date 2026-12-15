package pe.edu.unap.ayniquest

import java.io.IOException
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import pe.edu.unap.ayniquest.data.PlaceCatalog
import pe.edu.unap.ayniquest.data.WikipediaParser

class WikipediaParserTest {
    private fun body(text: String): String = JSONObject().put("query",
        JSONObject().put("pages", JSONArray().put(JSONObject().put("title", "Puno").put("extract", text))))
        .toString()

    @Test fun returnsTheAttractionParagraphInsteadOfTheEntireCityArticle() {
        val extract = "Puno es una ciudad.\n== Turismo ==\nArco Deustua \n" +
            "Es un monumento de 1847.\n\nCerrito de Huajsapata \n" +
            "Mirador con Manco Cápac.\nLa Casa del Corregidor \nOtra historia."
        val arco = WikipediaParser.parse(body(extract), PlaceCatalog.find("deustua")!!)
        val cerro = WikipediaParser.parse(body(extract), PlaceCatalog.find("huajsapata")!!)
        assertEquals("Es un monumento de 1847.", arco.text)
        assertEquals("Mirador con Manco Cápac.", cerro.text)
        assertFalse(arco.cityContext)
        assertTrue(arco.url.endsWith("#Arco_Deustua"))
    }

    @Test fun changedWikipediaStructureIsClearlyLabeledAsCityContext() {
        val article = WikipediaParser.parse(body("Puno está junto al lago.\n== Historia ==\nOtro texto."), PlaceCatalog.find("deustua")!!)
        assertTrue(article.cityContext)
        assertEquals("Contexto de Puno", article.title)
        assertEquals("Puno está junto al lago.", article.text)
    }

    @Test(expected = IOException::class)
    fun missingArticleDoesNotBecomeASuccessfulEmptyCard() {
        WikipediaParser.parse("{\"query\":{\"pages\":[{\"missing\":true}]}}", PlaceCatalog.places.first())
    }

    @Test(expected = IOException::class)
    fun apiFailureUsesTheUnavailableState() {
        WikipediaParser.parse("{\"error\":{\"code\":\"ratelimited\"}}", PlaceCatalog.places.first())
    }
}
