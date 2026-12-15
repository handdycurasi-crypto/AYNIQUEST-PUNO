package pe.edu.unap.ayniquest

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import pe.edu.unap.ayniquest.data.ProgressRepository
import pe.edu.unap.ayniquest.data.TourismRepository

private val Context.progressStore by preferencesDataStore(name = "ayniquest_progress")

class AyniQuestApplication : Application() {
    val progressRepository by lazy { ProgressRepository(progressStore) }
    val tourismRepository by lazy { TourismRepository() }
}
