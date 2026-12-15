package pe.edu.unap.ayniquest.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.runtime.remember
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import pe.edu.unap.ayniquest.data.PlaceCatalog
import pe.edu.unap.ayniquest.model.ExplorerProgress
import pe.edu.unap.ayniquest.model.TouristPlace
import pe.edu.unap.ayniquest.ui.AnswerFeedback
import pe.edu.unap.ayniquest.ui.LocationUiState
import pe.edu.unap.ayniquest.ui.ProgressUiState
import pe.edu.unap.ayniquest.ui.components.Eyebrow
import pe.edu.unap.ayniquest.ui.components.PlaceImage
import androidx.compose.ui.draw.clip
import pe.edu.unap.ayniquest.ui.theme.Mint
import pe.edu.unap.ayniquest.ui.theme.Gold
import pe.edu.unap.ayniquest.ui.components.InfoBanner
import pe.edu.unap.ayniquest.ui.components.ProgressTrack
import pe.edu.unap.ayniquest.ui.components.QuestPill
import kotlin.math.roundToInt

@Composable
fun MissionsScreen(
    progressState: ProgressUiState,
    focusId: String,
    saving: Boolean,
    location: LocationUiState,
    feedback: AnswerFeedback?,
    onModeChange: (Boolean) -> Unit,
    onLocate: () -> Unit,
    onSubmit: (String, Int) -> Unit,
    onClearFeedback: () -> Unit,
    onPlace: (String) -> Unit
) {
    val progress = progressState.value
    var selectedId by rememberSaveable(focusId) { mutableStateOf(focusId.ifBlank { null }) }
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Retos de Puno", style = MaterialTheme.typography.headlineLarge)
                Text("Gana 100 puntos por misión. Puedes volver a intentar cada pregunta hasta acertar.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text("Modo demostración", style = MaterialTheme.typography.titleMedium)
                            Text(if (progress.demoMode) "Resuelve las misiones desde donde estés." else "Modo visita: acércate a 150 m del lugar.",
                                style = MaterialTheme.typography.bodyMedium)
                        }
                        Switch(checked = progress.demoMode, onCheckedChange = onModeChange,
                            enabled = progressState.ready && !saving)
                    }
                    Text("El progreso se comparte entre ambos modos. Una misión entrega puntos una sola vez.",
                        style = MaterialTheme.typography.bodySmall)
                    if (!progress.demoMode) LocationPanel(location, onLocate)
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Tu recorrido cultural", style = MaterialTheme.typography.titleMedium)
                    Text("${progress.completedCount} / 3", color = MaterialTheme.colorScheme.primary)
                }
                ProgressTrack(progress.fraction)
            }
        }
        items(PlaceCatalog.missions, key = { it.id }) { place ->
            val mission = requireNotNull(place.mission)
            val completed = place.id in progress.completedIds
            Card(onClick = { onClearFeedback(); selectedId = place.id },
                colors = CardDefaults.cardColors(containerColor = if (completed) Mint else Color.White)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        PlaceImage(place, Modifier.size(56.dp).clip(RoundedCornerShape(14.dp)))
                        Eyebrow(place.category, Modifier.weight(1f).padding(horizontal = 12.dp))
                        if (completed) Icon(Icons.Rounded.CheckCircle, "Misión completada", tint = MaterialTheme.colorScheme.primary)
                        else QuestPill("+${mission.points} pts", color = Gold)
                    }
                    Text(mission.title, style = MaterialTheme.typography.titleLarge)
                    Text(place.name, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        if (completed) "Completada · ${if (place.id in progress.demoIds) "demostración" else "visita verificada"}"
                        else "Abrir misión →",
                        style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
    selectedId?.let(PlaceCatalog::find)?.let { place ->
        MissionDialog(
            place, progress, progressState.ready, saving, location,
            feedback?.takeIf { it.placeId == place.id },
            onClose = { selectedId = null; onClearFeedback() },
            onRead = { selectedId = null; onClearFeedback(); onPlace(place.id) },
            onLocate = onLocate,
            onSubmit = { onSubmit(place.id, it) },
            onClearFeedback = onClearFeedback
        )
    }
}

@Composable
fun LocationPanel(state: LocationUiState, onLocate: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            when {
                state.loading -> "Buscando una ubicación reciente…"
                state.error != null -> state.error
                state.position != null && !state.position.accuracy.isFinite() -> "No se pudo medir la precisión. Actualiza la ubicación."
                state.position != null -> "Ubicación obtenida · precisión aproximada: ${state.position.accuracy.roundToInt()} m"
                else -> "Autoriza tu ubicación para verificar la visita. Se necesita una precisión de 100 m o mejor."
            }, style = MaterialTheme.typography.bodyMedium
        )
        OutlinedButton(onClick = onLocate, enabled = !state.loading) {
            if (state.loading) CircularProgressIndicator(Modifier.size(18.dp).padding(end = 4.dp), strokeWidth = 2.dp)
            else Icon(Icons.Rounded.LocationOn, null, Modifier.size(20.dp).padding(end = 4.dp))
            Text(if (state.position == null) "Obtener ubicación" else "Actualizar ubicación")
        }
    }
}

@Composable
private fun MissionDialog(
    place: TouristPlace,
    progress: ExplorerProgress,
    ready: Boolean,
    saving: Boolean,
    location: LocationUiState,
    feedback: AnswerFeedback?,
    onClose: () -> Unit,
    onRead: () -> Unit,
    onLocate: () -> Unit,
    onSubmit: (Int) -> Unit,
    onClearFeedback: () -> Unit
) {
    val mission = place.mission ?: return
    var answer by rememberSaveable(place.id) { mutableIntStateOf(-1) }
    val completed = place.id in progress.completedIds || feedback?.success == true
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(Modifier.fillMaxWidth().padding(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.heightIn(max = 650.dp).verticalScroll(rememberScrollState()).padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Eyebrow(if (completed) "HISTORIA DESCUBIERTA" else "RETO CULTURAL · 100 PUNTOS", Modifier.weight(1f))
                    IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, "Cerrar misión") }
                }
                Text(if (completed) "¡Misión completada!" else mission.title,
                    style = MaterialTheme.typography.headlineMedium)
                Text(place.name, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (completed) {
                    // Se anima solo cuando DataStore confirma una recompensa nueva.
                    if (feedback?.awarded == true) {
                        val reveal = remember { MutableTransitionState(false).apply { targetState = true } }
                        val points by animateIntAsState(
                            if (reveal.currentState) mission.points else 0, tween(380), label = "puntos"
                        )
                        AnimatedVisibility(visibleState = reveal, enter = scaleIn() + fadeIn()) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(Icons.Rounded.EmojiEvents, null, Modifier.size(46.dp), tint = MaterialTheme.colorScheme.tertiary)
                                Column {
                                    Text("+$points puntos", style = MaterialTheme.typography.headlineMedium)
                                    Text(when (place.id) {
                                        "catedral" -> "Memoria de piedra"
                                        "deustua" -> "Voz de la historia"
                                        else -> "Mirada al Titicaca"
                                    }, style = MaterialTheme.typography.titleMedium)
                                    if (progress.completedCount == 3) Text("Guardián de Puno")
                                }
                            }
                        }
                    } else Icon(Icons.Rounded.EmojiEvents, null, Modifier.size(56.dp), tint = MaterialTheme.colorScheme.tertiary)
                    Text(mission.explanation, style = MaterialTheme.typography.bodyLarge)
                    if (place.id in progress.completedIds) {
                        QuestPill(if (place.id in progress.demoIds) "Completada en demostración" else "Visita verificada")
                    }
                } else {
                    QuestPill(if (progress.demoMode) "Demostración · sin GPS" else "Visita · dentro de 150 m")
                    Text(mission.question, style = MaterialTheme.typography.titleMedium)
                    mission.options.forEachIndexed { index, option ->
                        Row(
                            Modifier.fillMaxWidth()
                                .background(if (answer == index) MaterialTheme.colorScheme.primaryContainer else Color.White, RoundedCornerShape(14.dp))
                                .selectable(selected = answer == index, enabled = !saving, role = Role.RadioButton,
                                    onClick = { answer = index; onClearFeedback() }).padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RadioButton(selected = answer == index, onClick = null)
                            Text(option)
                        }
                    }
                    if (!progress.demoMode) LocationPanel(location, onLocate)
                }
                // Animación 3: la respuesta aparece sin un salto brusco de contenido.
                AnimatedVisibility(visible = feedback != null) {
                    feedback?.let { InfoBanner(it.message, Modifier.fillMaxWidth()) }
                }
                if (!ready) Text("Cargando el progreso guardado…", style = MaterialTheme.typography.bodySmall)
                Button(
                    onClick = { if (completed) onClose() else onSubmit(answer) },
                    modifier = Modifier.fillMaxWidth(), enabled = !saving && ready && (completed || answer >= 0)
                ) {
                    if (saving) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                    else Text(if (completed) "Listo" else "Comprobar respuesta")
                }
                TextButton(onClick = onRead, modifier = Modifier.fillMaxWidth(), enabled = !saving) { Text("Leer historia del lugar") }
            }
        }
    }
}
