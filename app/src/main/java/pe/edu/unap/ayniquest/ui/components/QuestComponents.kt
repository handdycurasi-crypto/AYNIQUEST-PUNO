package pe.edu.unap.ayniquest.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BrokenImage
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import pe.edu.unap.ayniquest.data.PlaceCatalog
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import pe.edu.unap.ayniquest.data.TourismGallery
import pe.edu.unap.ayniquest.model.TouristPlace
import pe.edu.unap.ayniquest.ui.theme.*

@Composable
fun Eyebrow(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, style = MaterialTheme.typography.labelSmall, color = Teal)
}

@Composable
fun QuestPill(text: String, modifier: Modifier = Modifier, color: Color = Mint) {
    Surface(modifier, color = color, shape = RoundedCornerShape(50)) {
        Text(text, Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelMedium, color = Ink)
    }
}

@Composable
fun InfoBanner(text: String, modifier: Modifier = Modifier) {
    Row(modifier.clip(RoundedCornerShape(16.dp)).background(Mist).padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.Info, null, Modifier.size(20.dp), tint = Lake)
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

/** Coil ajusta la foto local al tamaño de la vista. La galería no depende de internet. */
@Composable
fun LocalPhoto(
    @DrawableRes image: Int,
    description: String?,
    modifier: Modifier,
    scale: ContentScale = ContentScale.Crop
) {
    SubcomposeAsyncImage(
        model = image, contentDescription = description, modifier = modifier, contentScale = scale,
        loading = {
            Box(Modifier.fillMaxSize().background(Mist), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
            }
        },
        error = {
            Box(Modifier.fillMaxSize().background(Mist), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.BrokenImage, "Foto no disponible", tint = Teal)
                if (scale == ContentScale.Fit) Text("Foto no disponible", Modifier.padding(top = 64.dp), color = Ink)
            }
        }
    )
}

@Composable
fun PlaceImage(place: TouristPlace, modifier: Modifier = Modifier) {
    LocalPhoto(TourismGallery.photos(place.id).first().image, place.name, modifier)
}

/** Google captura el marcador en un solo fotograma. El recurso debe estar listo de inmediato. */
@Composable
fun PhotoMarker(place: TouristPlace, selected: Boolean) {
    val border = when {
        selected -> Gold
        place.category == PlaceCatalog.CENTRO -> Lake
        place.category == PlaceCatalog.MIRADORES -> Orange
        place.category == PlaceCatalog.MUSEOS -> Color(0xFF8755C7)
        else -> Turquoise
    }
    Box(Modifier.size(if (selected) 62.dp else 50.dp)
        .background(Color.White, CircleShape)
        .border(1.dp, if (selected) Ink else Color.White, CircleShape)
        .padding(2.dp).border(if (selected) 5.dp else 3.dp, border, CircleShape)
        .padding(if (selected) 6.dp else 4.dp)) {
        SmallPhoto(TourismGallery.photos(place.id).first().image, null,
            Modifier.fillMaxSize().clip(CircleShape))

    }
}

/** Miniatura inmediata para los gestos del mapa. La ficha usa la foto de mayor resolución. */
@Composable
fun SmallPhoto(@DrawableRes resource: Int, description: String?, modifier: Modifier) {
    val resources = LocalContext.current.resources
    val image = remember(resource) {
        val options = BitmapFactory.Options().apply { inSampleSize = 4 }
        BitmapFactory.decodeResource(resources, resource, options).asImageBitmap()
    }
    Image(image, description, modifier, contentScale = ContentScale.Crop, filterQuality = FilterQuality.High)
}

val PhotoShade = Brush.verticalGradient(listOf(Color.Transparent, Ink.copy(alpha = .15f), Color(0xF0051B37)))

@Composable
fun PlaceCard(place: TouristPlace, completed: Boolean, onClick: () -> Unit) {
    Card(onClick = onClick, shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Box(Modifier.fillMaxWidth().heightIn(min = 172.dp)) {
            PlaceImage(place, Modifier.matchParentSize())
            Box(Modifier.matchParentSize().background(PhotoShade))
            Column(Modifier.padding(16.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(54.dp)) {
                if (place.mission != null) {
                    QuestPill(if (completed) "Completada" else "+${place.mission.points} pts",
                        color = if (completed) Mint else Gold)
                } else if (place.photoContext != null) QuestPill("Foto de contexto", color = Mist)
                else Spacer(Modifier.height(22.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(place.category, style = MaterialTheme.typography.labelSmall, color = Color.White)
                        Text(place.name, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    }
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null,
                        Modifier.background(Color.White, CircleShape).padding(8.dp), tint = Ink)
                }
            }
        }
        Text(place.subtitle, Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun ProgressTrack(fraction: Float, modifier: Modifier = Modifier, dark: Boolean = false) {
    val animated by animateFloatAsState(fraction.coerceIn(0f, 1f), tween(650), label = "avance")
    LinearProgressIndicator(
        progress = { animated }, modifier = modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
        color = if (dark) Gold else Lake,
        trackColor = if (dark) Color.White.copy(alpha = .25f) else MaterialTheme.colorScheme.outlineVariant
    )
}
