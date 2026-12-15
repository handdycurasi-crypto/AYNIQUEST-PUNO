package pe.edu.unap.ayniquest.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import pe.edu.unap.ayniquest.AyniQuestApplication
import pe.edu.unap.ayniquest.data.DevicePosition
import pe.edu.unap.ayniquest.data.LocationService
import pe.edu.unap.ayniquest.data.PlaceCatalog
import pe.edu.unap.ayniquest.data.TourismArticle
import pe.edu.unap.ayniquest.model.ExplorerProgress
import pe.edu.unap.ayniquest.model.MissionResult
import pe.edu.unap.ayniquest.model.MissionRules

data class ProgressUiState(
    val value: ExplorerProgress = ExplorerProgress(),
    val ready: Boolean = false,
    val error: String? = null
)
data class LocationUiState(
    val loading: Boolean = false,
    val position: DevicePosition? = null,
    val error: String? = null
)
data class AnswerFeedback(val placeId: String, val message: String, val success: Boolean = false, val awarded: Boolean = false)
sealed interface ArticleState {
    data object Loading : ArticleState
    data class Ready(val article: TourismArticle) : ArticleState
    data object Unavailable : ArticleState
}

class AyniViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as AyniQuestApplication
    private val repository = app.progressRepository
    private val _progress = MutableStateFlow(ProgressUiState())
    val progress = _progress.asStateFlow()
    private val _location = MutableStateFlow(LocationUiState())
    val location = _location.asStateFlow()
    private val _articles = MutableStateFlow<Map<String, ArticleState>>(emptyMap())
    val articles = _articles.asStateFlow()
    private val _feedback = MutableStateFlow<AnswerFeedback?>(null)
    val feedback = _feedback.asStateFlow()
    private val _saving = MutableStateFlow(false)
    val saving = _saving.asStateFlow()
    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()
    private var progressJob: Job? = null

    init { reloadProgress() }

    fun reloadProgress() {
        progressJob?.cancel()
        _progress.update { it.copy(ready = false, error = null) }
        progressJob = viewModelScope.launch {
            try {
                repository.progress.collect { _progress.value = ProgressUiState(it, ready = true) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _progress.update { it.copy(ready = false, error = "No se pudo leer tu progreso. Reintenta para continuar.") }
            }
        }
    }

    fun setDemoMode(enabled: Boolean) {
        if (_saving.value || !_progress.value.ready) return
        _saving.value = true
        clearFeedback()
        viewModelScope.launch {
            try { repository.setDemoMode(enabled) }
            catch (error: CancellationException) { throw error }
            catch (error: Exception) { _message.value = "No se pudo guardar el modo. Inténtalo otra vez." }
            finally { _saving.value = false }
        }
    }

    /** Valida primero y confirma el guardado antes de mostrar una recompensa. */
    fun submitAnswer(placeId: String, answer: Int) {
        if (_saving.value || !_progress.value.ready) return
        val place = PlaceCatalog.find(placeId) ?: return
        val mission = place.mission ?: return
        val snapshot = _progress.value.value
        val result = MissionRules.evaluate(place, answer, snapshot, _location.value.position?.toFix())
        if (result != MissionResult.Correct) {
            val text = when (result) {
                MissionResult.Wrong -> "Todavía no. Revisa la historia del lugar y vuelve a intentar."
                MissionResult.AlreadyCompleted -> "Esta misión ya fue completada. Tus puntos están guardados."
                MissionResult.NeedLocation -> "Obtén tu ubicación o activa el modo demostración."
                MissionResult.InaccurateLocation -> "La ubicación no es suficientemente precisa. Activa ubicación precisa y reintenta, o usa demostración."
                MissionResult.StaleLocation -> "Actualiza tu ubicación: la lectura debe tener menos de 2 minutos."
                is MissionResult.TooFar -> "Estás a unos ${result.meters} m. Acércate a 150 m del lugar o usa demostración."
                else -> "Vuelve a intentarlo."
            }
            _feedback.value = AnswerFeedback(placeId, text)
            return
        }
        _saving.value = true
        viewModelScope.launch {
            try {
                val awarded = repository.completeMission(place.id, snapshot.demoMode)
                _feedback.value = AnswerFeedback(
                    place.id,
                    if (awarded) "+${mission.points} puntos guardados. ${mission.explanation}"
                    else "Ya tenías esta misión: tus puntos se mantienen.",
                    success = true, awarded = awarded
                )
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _feedback.value = AnswerFeedback(place.id, "No se pudo guardar la recompensa. Reintenta; no se han confirmado puntos.")
            } finally { _saving.value = false }
        }
    }

    fun clearFeedback() { _feedback.value = null }
    fun clearMessage() { _message.value = null }

    // Evita reutilizar una posición o un error anterior durante el nuevo permiso.
    fun clearLocation() { _location.value = LocationUiState() }

    fun locationDenied() {
        _location.value = LocationUiState(error = "Ubicación no autorizada. Puedes seguir con el modo demostración.")
    }

    fun locate() {
        if (_location.value.loading) return
        _location.value = LocationUiState(loading = true)
        viewModelScope.launch {
            try {
                val position = withTimeout(18_000) { LocationService(app).currentPosition() }
                _location.value = if (position == null) LocationUiState(error = "No se obtuvo ubicación. Activa el GPS y reintenta.")
                else LocationUiState(position = position)
            } catch (error: TimeoutCancellationException) {
                _location.value = LocationUiState(error = "El GPS tardó demasiado. Reintenta al aire libre o usa demostración.")
            } catch (error: CancellationException) { throw error }
            catch (error: Exception) {
                _location.value = LocationUiState(error = "Ubicación no disponible. Revisa el GPS, el permiso y los servicios de Google.")
            }
        }
    }

    fun loadArticle(placeId: String, retry: Boolean = false) {
        val place = PlaceCatalog.find(placeId) ?: return
        val current = _articles.value[placeId]
        if (current is ArticleState.Loading || (!retry && current != null)) return
        _articles.update { it + (placeId to ArticleState.Loading) }
        viewModelScope.launch {
            val state = try { ArticleState.Ready(app.tourismRepository.load(place)) }
            catch (error: CancellationException) { throw error }
            catch (error: Exception) { ArticleState.Unavailable }
            _articles.update { it + (placeId to state) }
        }
    }
}
