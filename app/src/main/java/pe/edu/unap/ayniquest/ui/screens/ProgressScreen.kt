package pe.edu.unap.ayniquest.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Museum
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import pe.edu.unap.ayniquest.model.ExplorerProgress
import pe.edu.unap.ayniquest.ui.components.Eyebrow
import pe.edu.unap.ayniquest.ui.components.InfoBanner
import pe.edu.unap.ayniquest.ui.components.ProgressTrack
import pe.edu.unap.ayniquest.ui.theme.Gold
import pe.edu.unap.ayniquest.ui.theme.Ink
import pe.edu.unap.ayniquest.ui.theme.Mint

@Composable
fun ProgressScreen(progress: ExplorerProgress, onMissions: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Pasaporte cultural", style = MaterialTheme.typography.headlineLarge)
                Text("Colecciona una insignia por cada misión y una más por completar la ruta.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Ink)) {
                Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                        Surface(color = Gold, shape = CircleShape) {
                            Icon(Icons.Rounded.Explore, null, Modifier.padding(14.dp).size(34.dp), tint = Ink)
                        }
                        Column {
                            Text(progress.level, style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text("${progress.points} puntos", style = MaterialTheme.typography.headlineLarge, color = Gold)
                        }
                    }
                    ProgressTrack(progress.fraction, dark = true)
                    Text(if (progress.completedCount == 3) "¡Completaste el circuito cultural!"
                        else "100 puntos más para ser ${progress.nextLevel}.", color = Color.White)
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Metric("${progress.completedCount}/3", "Misiones", Modifier.weight(1f))
                Metric("${progress.verifiedVisits}", "Visitas", Modifier.weight(1f))
                Metric("${progress.completedPlaces.count { it.id in progress.demoIds }}", "En demo", Modifier.weight(1f))
            }
        }
        item { Text("Insignias de tu viaje", style = MaterialTheme.typography.titleLarge) }
        item { BadgeRow("Memoria de piedra", "Descubre la Catedral", Icons.Rounded.Museum, "catedral" in progress.completedIds) }
        item { BadgeRow("Voz de la historia", "Descubre el Arco Deustua", Icons.Rounded.Public, "deustua" in progress.completedIds) }
        item { BadgeRow("Mirada al Titicaca", "Descubre Huajsapata", Icons.Rounded.Landscape, "huajsapata" in progress.completedIds) }
        item { BadgeRow("Guardián de Puno", "Completa las tres misiones", Icons.Rounded.EmojiEvents, progress.completedCount == 3) }
        item {
            InfoBanner("Las misiones en demostración también otorgan insignias. Las visitas se cuentan solo cuando verificas tu ubicación.")
        }
        item {
            Button(onClick = onMissions, modifier = Modifier.fillMaxWidth()) {
                Text(if (progress.completedCount == 3) "Revisar misiones" else "Continuar misiones")
            }
        }
        item {
            Text("Progreso guardado en este dispositivo.", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun Metric(value: String, label: String, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun BadgeRow(title: String, description: String, icon: ImageVector, earned: Boolean) {
    Card(colors = CardDefaults.cardColors(containerColor = if (earned) Mint else Color.White)) {
        Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Icon(icon, null, Modifier.size(32.dp), tint = if (earned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(if (earned) "Obtenida" else description, style = MaterialTheme.typography.bodyMedium)
            }
            Icon(if (earned) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                if (earned) "Obtenida" else "Pendiente", tint = MaterialTheme.colorScheme.primary)
        }
    }
}
