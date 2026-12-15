package pe.edu.unap.ayniquest.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import pe.edu.unap.ayniquest.data.TourismGallery
import pe.edu.unap.ayniquest.model.*
import pe.edu.unap.ayniquest.ui.components.*
import pe.edu.unap.ayniquest.ui.theme.*

/**
 * MarkerComposable crea un icono estático. Esta capa comparte las posiciones de
 * dibujo y de toque. El mapa inferior sigue recibiendo el arrastre y la pinza.
 */
@Composable
internal fun PhotoMap(
    pins: List<MapPin>, selected: TouristPlace?, onSelect: (String) -> Unit,
    onExpand: (List<TouristPlace>) -> Unit, map: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val gap = with(density) { 59.dp.toPx() }
    val groups = remember(pins, selected?.id, gap) { groupMarkers(pins, gap, selected?.id) }
    val latest by rememberUpdatedState(groups)
    val activate by rememberUpdatedState<(MarkerGroup) -> Unit> { group ->
        val place = group.single
        if (place == null) onExpand(group.pins.map { it.place }) else onSelect(place.id)
    }
    var preview by remember { mutableStateOf<TouristPlace?>(null) }
    var showBelow by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize().clipToBounds().pointerInput(gap) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val start = down.position
            val group = latest.minByOrNull { it.distance(start.x, start.y) } ?: return@awaitEachGesture
            if (group.distance(start.x, start.y) > gap / 2) return@awaitEachGesture
            val slop = viewConfiguration.touchSlop
            val timeout = viewConfiguration.longPressTimeoutMillis
            try {
                // Antes del umbral no interceptamos movimientos. Una pinza o un arrastre
                // cancela el toque y el mapa puede continuar con el mismo gesto.
                val ended = withTimeoutOrNull(timeout) {
                    var finished = false
                    while (!finished) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.singleOrNull() ?: break
                        if (change.id != down.id || (change.position - start).getDistance() > slop) break
                        if (!change.pressed) {
                            change.consume()
                            if (change.uptimeMillis - down.uptimeMillis < timeout) activate(group)
                            finished = true
                        }
                    }
                    true
                }
                if (ended == null) {
                    showBelow = start.y < size.height * .46f
                    preview = group.single
                    // Después de una pulsación larga, soltar nunca ejecuta el toque corto.
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        if (event.changes.size != 1) break
                        val change = event.changes.first()
                        if (change.id != down.id) break
                        change.consume()
                        if (!change.pressed) break
                    }
                }
            } finally {
                preview = null
            }
        }
    }) {
        map()
        groups.forEach { group ->
            val place = group.single
            val active = place != null && place.id == selected?.id
            val diameter = if (active) 62.dp else 50.dp
            val radius = with(density) { diameter.toPx() / 2 }
            key(group.pins.map { it.place.id }) {
                Box(Modifier.offset { IntOffset((group.x - radius).roundToInt(), (group.y - radius).roundToInt()) }
                    .size(diameter).clearAndSetSemantics {
                        role = Role.Button
                        contentDescription = if (place == null) "Grupo de ${group.pins.size} lugares"
                            else "Seleccionar ${place.name}"
                        onClick(label = if (place == null) "Ampliar grupo" else "Mostrar tarjeta") {
                            activate(group)
                            true
                        }
                    }, contentAlignment = Alignment.Center) {
                    if (place != null) PhotoMarker(place, active)
                    else Box(Modifier.fillMaxSize().background(Ink, CircleShape)
                        .border(3.dp, Color.White, CircleShape).padding(4.dp)
                        .border(2.dp, Turquoise, CircleShape), contentAlignment = Alignment.Center) {
                        Text(group.pins.size.toString(), style = MaterialTheme.typography.titleMedium, color = Color.White)
                    }
                }
            }
        }
        preview?.let { place ->
            val below = showBelow && selected == null
            Box(Modifier.align(if (below) Alignment.BottomCenter else Alignment.TopCenter)
                .padding(horizontal = 14.dp).padding(top = 64.dp, bottom = if (below) 94.dp else 0.dp)) {
                HeldPhotos(place)
            }
        }
    }
}

@Composable
private fun HeldPhotos(place: TouristPlace) {
    val photos = TourismGallery.photos(place.id).take(3)
    Surface(Modifier.widthIn(max = 324.dp), color = Ink, shape = RoundedCornerShape(21.dp), shadowElevation = 9.dp) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.height(104.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                photos.forEachIndexed { index, photo ->
                    SmallPhoto(photo.image, photo.title, Modifier.weight(if (index == 0) 1.6f else 1f)
                        .fillMaxHeight().clip(RoundedCornerShape(12.dp)))
                }
            }
            Text(place.name, style = MaterialTheme.typography.titleSmall, color = Color.White)
            Text(if (place.photoContext != null) "Foto de contexto · suelta para cerrar" else "Suelta para cerrar",
                style = MaterialTheme.typography.labelMedium, color = Gold)
        }
    }
}
