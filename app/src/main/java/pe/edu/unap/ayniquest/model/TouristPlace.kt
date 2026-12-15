package pe.edu.unap.ayniquest.model

data class MapPoint(val latitude: Double, val longitude: Double)

data class TouristPlace(
    val id: String,
    val name: String,
    val subtitle: String,
    val category: String,
    val point: MapPoint,
    val story: String,
    val sourceUrl: String,
    val wikiTitle: String = "Puno",
    val wikiSection: String? = null,
    val wikiNextSection: String? = null,
    val mission: Mission? = null,
    val fact: String = "",
    val locationSource: String? = null,
    val aliases: String = "",
    val photoContext: String? = null,
    val directionsNote: String? = null
)

data class Mission(
    val title: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val points: Int = 100
)
