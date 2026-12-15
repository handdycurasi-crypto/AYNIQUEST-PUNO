package pe.edu.unap.ayniquest.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import pe.edu.unap.ayniquest.R
import pe.edu.unap.ayniquest.data.PlaceCatalog
import pe.edu.unap.ayniquest.model.ExplorerProgress
import pe.edu.unap.ayniquest.ui.components.*
import pe.edu.unap.ayniquest.ui.theme.*

@Composable
fun HomeScreen(
    progress: ExplorerProgress, onMap: () -> Unit, onMissions: () -> Unit, onProgress: () -> Unit,
    onPlace: (String) -> Unit, onChallenge: (String) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf<String?>(null) }
    val results = remember(query, category) { PlaceCatalog.search(query, category) }
    val next = PlaceCatalog.missions.firstOrNull { it.id !in progress.completedIds }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Card(shape = RoundedCornerShape(26.dp)) {
                Box(Modifier.fillMaxWidth().heightIn(min = 270.dp)) {
                    LocalPhoto(R.drawable.huajsapata_mirador, "Puno y un arcoíris desde Huajsapata", Modifier.matchParentSize())
                    Box(Modifier.matchParentSize().background(Brush.verticalGradient(
                        listOf(Ink.copy(alpha = .08f), Ink.copy(alpha = .44f), Color(0xF507234B)))))
                    Column(Modifier.align(Alignment.BottomStart).padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        QuestPill("PUNO  ·  PERÚ", color = Gold)
                        Text("Descubre Puno", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                        Text("21 lugares del centro a los Uros. Tres misiones culturales.",
                            style = MaterialTheme.typography.bodyLarge, color = Color.White)
                        Button(onClick = onMap, modifier = Modifier.heightIn(min = 48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Lake)) {
                            Icon(Icons.Rounded.Map, null, Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Explorar el mapa")
                        }
                    }
                }
            }
        }
        item {
            Card(onClick = onProgress, colors = CardDefaults.cardColors(containerColor = Ink)) {
                Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Rounded.EmojiEvents, null, Modifier.size(32.dp), tint = Gold)
                        Column(Modifier.weight(1f)) {
                            Text(progress.level, style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text("${progress.completedCount} de 3 misiones", color = Mist, style = MaterialTheme.typography.bodyMedium)
                        }
                        Text("${progress.points} pts", style = MaterialTheme.typography.titleLarge, color = Gold)
                    }
                    ProgressTrack(progress.fraction, dark = true)
                }
            }
        }
        item {
            Card(onClick = { if (next == null) onMissions() else onChallenge(next.id) },
                colors = CardDefaults.cardColors(containerColor = Mint)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Rounded.Explore, null, Modifier.background(Teal, CircleShape).padding(10.dp), tint = Color.White)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Eyebrow(if (next == null) "CIRCUITO COMPLETO" else "MISIÓN SUGERIDA")
                        Text(next?.mission?.title ?: "¡Completaste las tres misiones!", style = MaterialTheme.typography.titleMedium)
                        Text(if (next == null) "Revisar las respuestas" else "${next.name} · +${next.mission?.points} pts",
                            style = MaterialTheme.typography.bodySmall)
                    }
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, "Abrir misiones", tint = Teal)
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Explora por lugar", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = onMap) { Text("Ver mapa") }
            }
        }
        item {
            CatalogFilters(query, category, { query = it }, { category = it })
        }
        if (results.isEmpty()) item { InfoBanner("Sin coincidencias. Prueba otro nombre o categoría.") }
        results.groupBy { it.category }.forEach { (section, places) ->
            item(key = section) { Text(section, style = MaterialTheme.typography.titleMedium, color = Teal) }
            items(places, key = { it.id }) { place ->
                PlaceCard(place, place.id in progress.completedIds) { onPlace(place.id) }
            }
        }
    }
}
