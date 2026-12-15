package pe.edu.unap.ayniquest.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import pe.edu.unap.ayniquest.data.TourismGallery
import pe.edu.unap.ayniquest.util.ExternalLinks
import pe.edu.unap.ayniquest.data.TourismPhoto
import pe.edu.unap.ayniquest.model.TouristPlace
import pe.edu.unap.ayniquest.ui.ArticleState
import pe.edu.unap.ayniquest.ui.components.*
import pe.edu.unap.ayniquest.ui.theme.*

@Composable
fun DetailScreen(
    place: TouristPlace, completed: Boolean, articleState: ArticleState?,
    onMission: () -> Unit, onDirections: () -> Unit, onOpenUrl: (String) -> Unit, onRetryArticle: () -> Unit
) {
    val photos = TourismGallery.photos(place.id)
    var openIndex by rememberSaveable(place.id) { mutableIntStateOf(-1) }
    val comparison = TourismGallery.comparison(place.id)
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)) {
        item {
            Box(Modifier.fillMaxWidth().heightIn(min = 290.dp).clickable(onClickLabel = "Ampliar portada") { openIndex = 0 }) {
                PlaceImage(place, Modifier.matchParentSize())
                Box(Modifier.matchParentSize().background(PhotoShade))
                Column(Modifier.align(Alignment.BottomStart).padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuestPill(place.category, color = Gold)
                    Text(place.name, style = MaterialTheme.typography.headlineLarge, color = Color.White)
                }
                Surface(Modifier.align(Alignment.TopEnd).padding(15.dp),
                    shape = CircleShape, color = Ink.copy(alpha = .85f)) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.PhotoLibrary, null, Modifier.size(17.dp), tint = Color.White)
                        Text(if (place.photoContext != null) "  Foto de contexto" else if (photos.size == 1) "  1 foto" else "  ${photos.size} fotos", style = MaterialTheme.typography.labelMedium, color = Color.White)
                    }
                }
            }
            Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(place.subtitle, style = MaterialTheme.typography.titleMedium)
                place.photoContext?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = Teal)
                    TextButton(onClick = { onOpenUrl(ExternalLinks.photoSource(place)) }) {
                        Text("Consultar fotos del lugar en Google Maps")
                    }
                }
                place.directionsNote?.let { InfoBanner(it) }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (place.mission != null) Button(onClick = onMission, Modifier.weight(1.05f).heightIn(min = 48.dp), contentPadding = PaddingValues(8.dp)) {
                        Icon(if (completed) Icons.Rounded.CheckCircle else Icons.Rounded.Explore, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (completed) "Ver misión" else "Iniciar misión")
                    }
                    OutlinedButton(onClick = onDirections, Modifier.weight(1f).heightIn(min = 48.dp), contentPadding = PaddingValues(8.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.DirectionsWalk, null, Modifier.size(19.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(if (place.id == "uros") "Cómo llegar al muelle" else "Cómo llegar")
                    }
                }
            }
        }
        if (photos.size > 1) item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Galería", Modifier.padding(horizontal = 18.dp), style = MaterialTheme.typography.titleLarge)
                LazyRow(contentPadding = PaddingValues(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    itemsIndexed(photos, key = { _, photo -> photo.image }) { i, photo ->
                        Card(onClick = { openIndex = i }, modifier = Modifier.width(184.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Box {
                                LocalPhoto(photo.image, photo.title, Modifier.fillMaxWidth().height(128.dp))
                                Icon(Icons.Rounded.ZoomIn, "Ampliar foto ${i + 1}",
                                    Modifier.align(Alignment.BottomEnd).padding(8.dp)
                                        .background(Ink.copy(alpha = .78f), CircleShape).padding(6.dp).size(18.dp), tint = Color.White)
                            }
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(photo.title, style = MaterialTheme.typography.labelLarge)
                                Text(photo.date, style = MaterialTheme.typography.bodySmall, color = Teal)
                            }
                        }
                    }
                }
            }
        }
        item {
            Surface(Modifier.padding(horizontal = 18.dp), color = MaterialTheme.colorScheme.tertiaryContainer,
                shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lightbulb, null, tint = Clay)
                        Text("¿Sabías que…?", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(place.fact.ifEmpty { TourismGallery.fact(place.id) }, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        if (comparison != null || place.id == "huajsapata") item {
            Column(Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (comparison == null) "Otras perspectivas" else "Antes y ahora", style = MaterialTheme.typography.titleLarge)
                val indexes = when (place.id) {
                    "catedral" -> listOf(1, 0)
                    else -> listOf(1, 2)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    indexes.forEach { index ->
                        val photo = photos[index]
                        Column(Modifier.weight(1f).clickable { openIndex = index },
                            verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            LocalPhoto(photo.image, photo.title, Modifier.fillMaxWidth().height(142.dp)
                                .clip(RoundedCornerShape(16.dp)).background(if (photo.archive) Ink else Mist),
                                if (photo.archive) ContentScale.Fit else ContentScale.Crop)
                            Text(if (comparison != null) photo.date else photo.title,
                                color = Teal, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
                Text(comparison ?: "Desde la cima, una mirada se detiene en la escultura y la otra abarca los barrios de Puno y la orilla del Titicaca. Ambas vistas son de noviembre de 2023.",
                    style = MaterialTheme.typography.bodyMedium)
            }
        }
        item {
            Column(Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Eyebrow("PATRIMONIO DE PUNO")
                Text("Historia del lugar", style = MaterialTheme.typography.titleLarge)
                Text(place.story, style = MaterialTheme.typography.bodyLarge)
                TextButton(onClick = { onOpenUrl(place.sourceUrl) }) {
                    Text("Consultar fuente del lugar")
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, Modifier.padding(start = 6.dp).size(16.dp))
                }
                place.locationSource?.let { url ->
                    TextButton(onClick = { onOpenUrl(url) }) { Text("Fuente de la ubicación") }
                }
            }
        }
        item { WikiCard(articleState, onRetryArticle, onOpenUrl) }
        if (place.mission != null) item {
            Card(Modifier.padding(horizontal = 18.dp), colors = CardDefaults.cardColors(containerColor = Ink)) {
                Column(Modifier.padding(19.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuestPill(if (completed) "Completada" else "+${place.mission.points} puntos", color = Gold)
                    Text(place.mission.title, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Button(onClick = onMission, modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Turquoise, contentColor = Ink)) {
                        Text(if (completed) "Revisar misión" else "Responder el reto")
                    }
                }
            }
        }
    }

    if (openIndex in photos.indices) {
        PhotoViewer(photos, openIndex, { openIndex = it }, { openIndex = -1 }, onOpenUrl)
    }
}

@Composable
private fun WikiCard(state: ArticleState?, retry: () -> Unit, open: (String) -> Unit) {
    Card(Modifier.padding(horizontal = 18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Public, null, tint = Lake)
                Text("En Wikipedia", style = MaterialTheme.typography.titleLarge)
            }
            Crossfade(targetState = state, label = "consultaWikipedia") { current ->
                when (current) {
                    null, ArticleState.Loading -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                        Text("Consultando Wikipedia…")
                    }
                    ArticleState.Unavailable -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("No pudimos cargar Wikipedia. La historia y las fotos guardadas siguen disponibles.")
                        OutlinedButton(onClick = retry) { Text("Reintentar consulta") }
                    }
                    is ArticleState.Ready -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (current.article.cityContext) Eyebrow("CONTEXTO DE PUNO")
                        Text(current.article.text, style = MaterialTheme.typography.bodyMedium)
                        Text("Extracto de colaboradores de Wikipedia · CC BY-SA 4.0",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        TextButton(onClick = { open(current.article.url) }) { Text("Leer el artículo original") }
                    }
                }
            }
        }
    }
}

/** El visor conserva el encuadre completo. Se puede ampliar con dos dedos o un doble toque. */
@Composable
private fun PhotoViewer(photos: List<TourismPhoto>, index: Int, change: (Int) -> Unit,
    close: () -> Unit, open: (String) -> Unit) {
    val photo = photos[index]
    Dialog(onDismissRequest = close, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.fillMaxSize().background(Color(0xFF04182D)).safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = close) { Icon(Icons.Rounded.Close, "Cerrar foto", tint = Color.White) }
                Text("${index + 1} / ${photos.size}", Modifier.weight(1f), color = Color.White)
                if (photos.size > 1) IconButton(onClick = { change((index - 1 + photos.size) % photos.size) }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Foto anterior", tint = Color.White)
                }
                if (photos.size > 1) IconButton(onClick = { change((index + 1) % photos.size) }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, "Foto siguiente", tint = Color.White)
                }
            }
            key(index) {
                var factor by remember { mutableFloatStateOf(1f) }
                var offset by remember { mutableStateOf(Offset.Zero) }
                BoxWithConstraints(Modifier.fillMaxWidth().weight(1f).clipToBounds()) {
                    val w = constraints.maxWidth
                    val h = constraints.maxHeight
                    val gestures = rememberTransformableState { zoom, pan, _ ->
                        factor = (factor * zoom).coerceIn(1f, 4f)
                        val dx = w * (factor - 1) / 2
                        val dy = h * (factor - 1) / 2
                        offset = Offset((offset.x + pan.x).coerceIn(-dx, dx), (offset.y + pan.y).coerceIn(-dy, dy))
                    }
                    LocalPhoto(photo.image, photo.title, Modifier.fillMaxSize()
                        .transformable(gestures).pointerInput(Unit) {
                            detectTapGestures(onDoubleTap = {
                                factor = if (factor > 1f) 1f else 2.2f
                                offset = Offset.Zero
                            })
                        }.graphicsLayer {
                            scaleX = factor
                            scaleY = factor
                            translationX = offset.x
                            translationY = offset.y
                        }, ContentScale.Fit)
                }
                Column(Modifier.fillMaxWidth().fillMaxHeight(.30f).verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(photo.date, style = MaterialTheme.typography.labelLarge, color = Gold)
                    Text(photo.title, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text(photo.description, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    Text("${photo.author} · ${photo.license}", color = Color(0xFFBDE5EC), style = MaterialTheme.typography.bodySmall)
                    Text("Wikimedia Commons · Versión WebP adaptada al dispositivo. Doble toque para ampliar.",
                        style = MaterialTheme.typography.bodySmall, color = Color(0xFFBDE5EC))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TextButton(onClick = { open(photo.source) }) { Text("Ver original", color = Gold) }
                        if (photo.licenseUrl != photo.source) {
                            TextButton(onClick = { open(photo.licenseUrl) }) { Text("Ver licencia", color = Gold) }
                        }
                    }
                }
            }
        }
    }
}
