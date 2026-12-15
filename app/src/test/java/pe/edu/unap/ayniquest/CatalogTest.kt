package pe.edu.unap.ayniquest

import org.junit.Assert.*
import org.junit.Test
import pe.edu.unap.ayniquest.data.PlaceCatalog
import pe.edu.unap.ayniquest.data.TourismGallery
import pe.edu.unap.ayniquest.model.*

class CatalogTest {
    private val all = PlaceCatalog.places

    @Test fun catalogHasFourSectionsAndNoDuplicateIds() {
        assertEquals(21, all.map { it.id }.distinct().size)
        assertEquals(listOf(8, 4, 4, 5), PlaceCatalog.categories.map { group -> all.count { it.category == group } })
        all.forEach { place ->
            assertTrue(place.story.isNotBlank() && place.sourceUrl.startsWith("https://"))
            assertTrue(place.locationSource?.startsWith("https://") == true)
            place.point.let {
                assertTrue(it.latitude in -15.864..-15.804)
                assertTrue(it.longitude in -70.051..-69.946)
            }
            val photos = TourismGallery.photos(place.id)
            assertTrue(photos.isNotEmpty())
            assertTrue(photos.all { it.pageId > 0 && it.author.isNotBlank() && it.license.isNotBlank() })
        }
    }

    @Test fun searchIgnoresCaseAccentsAndRecognizesAlternateNames() {
        assertEquals("uros", PlaceCatalog.search("uros").single().id)
        assertEquals("yavari", PlaceCatalog.search("YAVARI").single().id)
        assertEquals("kuntur", PlaceCatalog.search("casa condor").single().id)
        assertEquals("sanjuan", PlaceCatalog.search("iglesia Juan").single().id)
        assertEquals(4, PlaceCatalog.search("", PlaceCatalog.MIRADORES).size)
        assertTrue(PlaceCatalog.search("Yavarí", PlaceCatalog.CENTRO).isEmpty())
    }

    @Test fun placesWithoutMissionCannotProducePoints() {
        val free = all.filter { it.mission == null }
        assertEquals(18, free.size)
        for (place in free) assertEquals(MissionResult.Wrong, MissionRules.evaluate(place, 0, ExplorerProgress(), null))
        assertEquals(0, ExplorerProgress(free.map { it.id }.toSet()).points)
        assertEquals(300, PlaceCatalog.totalPoints)
        assertEquals(listOf("catedral", "deustua", "huajsapata"), PlaceCatalog.missions.map { it.id })
    }

    @Test fun groupsSplitWhenZoomedAndFollowTranslation() {
        val pins = all.take(3).mapIndexed { i, p -> MapPin(p, i * 25f, 30f) }
        val cluster = groupMarkers(pins, 60f, null).single()
        assertEquals(3, cluster.pins.size)
        val moved = groupMarkers(pins.map { it.copy(x = it.x + 45f, y = it.y + 65f) }, 60f, null).single()
        assertEquals(cluster.x + 45f, moved.x, .01f)
        assertEquals(cluster.y + 65f, moved.y, .01f)
        assertTrue(groupMarkers(pins.map { it.copy(x = it.x * 4) }, 60f, null).all { it.single != null })
    }

    @Test fun crowdedMarkersNeverOverlapOrDisappear() {
        for (scale in listOf(4000f, 30000f, 140000f)) {
            val pins = all.map { p -> p.point.let {
                MapPin(p, ((it.longitude + 70.05) * scale).toFloat(), ((it.latitude + 15.85) * scale).toFloat())
            } }
            val groups = groupMarkers(pins, 59f, "catedral")
            assertEquals(pins.size, groups.sumOf { it.pins.size })
            assertEquals(pins.toSet(), groups.flatMap { it.pins }.toSet())
            for ((i, g) in groups.withIndex()) {
                for (other in groups.drop(i + 1)) assertTrue(g.distance(other.x, other.y) >= 59f)
            }
        }
    }
}
