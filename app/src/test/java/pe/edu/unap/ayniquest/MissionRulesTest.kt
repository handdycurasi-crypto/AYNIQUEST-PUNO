package pe.edu.unap.ayniquest

import org.junit.Assert.*
import org.junit.Test
import pe.edu.unap.ayniquest.data.PlaceCatalog
import pe.edu.unap.ayniquest.model.ExplorerProgress
import pe.edu.unap.ayniquest.model.LocationFix
import pe.edu.unap.ayniquest.model.MissionResult
import pe.edu.unap.ayniquest.model.MissionRules

class MissionRulesTest {
    private val place = PlaceCatalog.missions.first()
    private val point = place.point
    private val real = ExplorerProgress(demoMode = false)
    private val nearby = LocationFix(point.latitude, point.longitude, 10f, 1_000)

    @Test fun allThreeMissionsAcceptTheirCorrectAnswerWithoutGpsInDemo() {
        assertEquals(3, PlaceCatalog.missions.size)
        PlaceCatalog.missions.forEach {
            assertEquals(MissionResult.Correct, MissionRules.evaluate(it, requireNotNull(it.mission).correctIndex, ExplorerProgress(), null))
        }
    }

    @Test fun wrongAndUnselectedAnswersDoNotEarnPoints() {
        assertEquals(MissionResult.Wrong, MissionRules.evaluate(place, 0, ExplorerProgress(), null))
        assertEquals(MissionResult.Wrong, MissionRules.evaluate(place, -1, ExplorerProgress(), null))
    }

    @Test fun completedMissionCannotBeAwardedInAnotherMode() {
        val done = ExplorerProgress(setOf(place.id), setOf(place.id), demoMode = false)
        assertEquals(MissionResult.AlreadyCompleted, MissionRules.evaluate(place, requireNotNull(place.mission).correctIndex, done, nearby))
    }

    @Test fun realVisitNeedsARecentAccurateLocation() {
        assertEquals(MissionResult.NeedLocation, MissionRules.evaluate(place, 1, real, null))
        assertEquals(MissionResult.StaleLocation, MissionRules.evaluate(place, 1, real, nearby.copy(ageMillis = 120_001)))
        assertEquals(MissionResult.InaccurateLocation, MissionRules.evaluate(place, 1, real, nearby.copy(accuracyMeters = 101f)))
        assertEquals(MissionResult.InaccurateLocation, MissionRules.evaluate(place, 1, real, nearby.copy(latitude = Double.NaN)))
        assertEquals(MissionResult.Correct, MissionRules.evaluate(place, 1, real, nearby))
    }

    @Test fun aLocationElsewhereInPunoDoesNotValidateTheVisit() {
        val far = nearby.copy(latitude = point.latitude + 0.01)
        assertTrue(MissionRules.evaluate(place, 1, real, far) is MissionResult.TooFar)
        assertEquals(0.0, MissionRules.distanceMeters(point.latitude, point.longitude, point.latitude, point.longitude), 0.01)
        assertEquals(1111.95, MissionRules.distanceMeters(0.0, 0.0, 0.01, 0.0), 1.0)
    }

    @Test fun progressIgnoresUnknownIdsAndSeparatesDemoFromVerifiedVisits() {
        val progress = ExplorerProgress(setOf("catedral", "deustua", "huajsapata", "unknown"), setOf("catedral"))
        assertEquals(300, progress.points)
        assertEquals(3, progress.completedCount)
        assertEquals(2, progress.verifiedVisits)
        assertEquals("Guardián de Puno", progress.level)
        assertEquals(1f, progress.fraction)
    }
}
