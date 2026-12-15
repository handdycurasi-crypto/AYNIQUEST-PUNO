package pe.edu.unap.ayniquest.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import pe.edu.unap.ayniquest.model.ExplorerProgress

class ProgressRepository(private val store: DataStore<Preferences>) {
    private val completedKey = stringSetPreferencesKey("completed_missions")
    private val demoIdsKey = stringSetPreferencesKey("demo_completions")
    private val demoModeKey = booleanPreferencesKey("demo_mode")

    val progress: Flow<ExplorerProgress> = store.data.map { values ->
        ExplorerProgress(
            completedIds = values[completedKey].orEmpty(),
            demoIds = values[demoIdsKey].orEmpty(),
            demoMode = values[demoModeKey] ?: true
        )
    }

    /** DataStore serializa la escritura; dos pulsaciones nunca entregan dos recompensas. */
    suspend fun completeMission(id: String, demo: Boolean): Boolean {
        requireNotNull(PlaceCatalog.find(id)?.mission) { "Misión desconocida" }
        var awarded = false
        store.edit { values ->
            val completed = values[completedKey].orEmpty()
            if (id !in completed) {
                values[completedKey] = completed + id
                if (demo) values[demoIdsKey] = values[demoIdsKey].orEmpty() + id
                awarded = true
            }
        }
        return awarded
    }

    suspend fun setDemoMode(enabled: Boolean) {
        store.edit { it[demoModeKey] = enabled }
    }
}
