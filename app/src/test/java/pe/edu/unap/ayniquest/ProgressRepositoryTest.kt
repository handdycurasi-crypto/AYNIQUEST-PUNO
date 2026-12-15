package pe.edu.unap.ayniquest

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import pe.edu.unap.ayniquest.data.ProgressRepository

class ProgressRepositoryTest {
    @get:Rule val folder = TemporaryFolder()

    private fun repository(file: File, scope: CoroutineScope): ProgressRepository =
        ProgressRepository(PreferenceDataStoreFactory.create(scope = scope, produceFile = { file }))

    @Test fun simultaneousSubmissionsAwardExactlyOnce() = runBlocking {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val repo = repository(File(folder.root, "progress.preferences_pb"), scope)
            val results = List(12) { async { repo.completeMission("catedral", demo = true) } }.awaitAll()
            assertEquals(1, results.count { it })
            val saved = repo.progress.first()
            assertEquals(100, saved.points)
            assertEquals(setOf("catedral"), saved.demoIds)
            assertFalse(repo.completeMission("catedral", demo = false))
            assertEquals(0, repo.progress.first().verifiedVisits)
        } finally { scope.cancel(); scope.coroutineContext[Job]!!.join() }
    }

    @Test fun pointsCompletionsAndModeSurviveReopeningTheDataStore() = runBlocking {
        val file = File(folder.root, "restart.preferences_pb")
        val firstScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val repo = repository(file, firstScope)
            repo.setDemoMode(false)
            repo.completeMission("catedral", demo = true)
            repo.completeMission("huajsapata", demo = false)
        } finally { firstScope.cancel(); firstScope.coroutineContext[Job]!!.join() }
        val secondScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val saved = repository(file, secondScope).progress.first()
            assertEquals(200, saved.points)
            assertEquals(2, saved.completedCount)
            assertEquals(1, saved.verifiedVisits)
            assertFalse(saved.demoMode)
        } finally { secondScope.cancel(); secondScope.coroutineContext[Job]!!.join() }
    }
}
