package pe.edu.unap.ayniquest.ui.screens

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.*
import pe.edu.unap.ayniquest.R
import pe.edu.unap.ayniquest.data.DevicePosition
import pe.edu.unap.ayniquest.model.*
import pe.edu.unap.ayniquest.ui.theme.*
import pe.edu.unap.ayniquest.util.ExternalLinks
import kotlin.math.roundToInt

/** Coordenadas relativas a la imagen georreferenciada de la bahía, con norte arriba. */
internal object PunoPlan {
    fun point(lat: Double, lon: Double) = Offset(
        ((lon + 70.051) / .105).toFloat(), ((-15.804 - lat) / .060).toFloat()
    )
    fun point(p: MapPoint) = point(p.latitude, p.longitude)
    fun contains(gps: DevicePosition): Boolean {
        val p = point(gps.latitude, gps.longitude)
        return p.x in 0f..1f && p.y in 0f..1f
    }
}

private data class Viewport(val origin: Offset, val height: Float) {
    fun project(p: Offset) = origin + Offset(p.x * height * Ratio, p.y * height)
}
private const val Ratio = 2820f / 1676f

@Composable
internal fun LocalCityMap(
    selected: TouristPlace?, position: DevicePosition?, focusGps: Boolean, reset: Int,
    insets: PaddingValues, places: List<TouristPlace>, framing: List<TouristPlace>,
    onSelect: (String) -> Unit, onExpand: (List<TouristPlace>) -> Unit, onClose: () -> Unit
) {
    val bay = ImageBitmap.imageResource(R.drawable.bahia_puno)
    val center = ImageBitmap.imageResource(R.drawable.plano_puno)
    val gps = position?.takeIf(PunoPlan::contains)
    val terrain = remember(places) { places.map { p -> p to PunoPlan.point(p.point) } }
    BoxWithConstraints(Modifier.fillMaxSize().background(Mist)) {
        val density = LocalDensity.current
        val w = constraints.maxWidth.toFloat()
        val h = constraints.maxHeight.toFloat()
        val right = with(density) { insets.calculateRightPadding(LayoutDirection.Ltr).toPx() }
        val top = with(density) { insets.calculateTopPadding().toPx() }
        val bottom = with(density) { insets.calculateBottomPadding().toPx() }
        val padding = with(density) { 72.dp.toPx() }
        val minSize = minOf(w / Ratio, h) * .85f
        val maxSize = with(density) { 24000.dp.toPx() }

        fun bounded(origin: Offset, height: Float): Viewport {
            // Al alejarse, se centra el plano para no perderlo fuera de la pantalla.
            fun clamp(value: Float, room: Float) =
                if (room > 0) room / 2 else value.coerceIn(room, 0f)
            return Viewport(Offset(clamp(origin.x, w - height * Ratio), clamp(origin.y, h - height)), height)
        }
        fun frame(): Viewport {
            val points = when {
                selected != null -> listOf(PunoPlan.point(selected.point))
                focusGps && gps != null -> listOf(PunoPlan.point(gps.latitude, gps.longitude))
                else -> framing.map { PunoPlan.point(it.point) }
            }
            val middle = Offset((w - right) / 2, (h + top - bottom) / 2)
            val anchor: Offset
            val scale: Float
            if (points.isEmpty()) {
                anchor = PunoPlan.point(-15.8391, -70.0285)
                scale = with(density) { 3150.dp.toPx() }
            } else {
                val left = points.minOf { it.x }
                val up = points.minOf { it.y }
                val dx = points.maxOf { it.x } - left
                val dy = points.maxOf { it.y } - up
                anchor = Offset(left + dx / 2, up + dy / 2)
                // Dar espacio al vecino más cercano sin ampliar en exceso las zonas abiertas.
                scale = when (points.size) {
                    1 -> {
                        val distance = terrain.map { (_, p) ->
                            Offset((p.x - anchor.x) * Ratio, p.y - anchor.y).getDistance()
                        }.filter { it > .00001f }.minOrNull() ?: 1f
                        with(density) { (68.dp.toPx() / distance).coerceIn(3500.dp.toPx(), 12000.dp.toPx()) }
                    }
                    2 -> with(density) { 125.dp.toPx() / maxOf(Ratio * dx, dy, .001f) }
                    else -> minOf((w - right - padding) / (Ratio * dx.coerceAtLeast(.001f)),
                        (h - top - bottom - padding).coerceAtLeast(padding) / dy.coerceAtLeast(.001f))
                }
            }
            val size = scale.coerceIn(minSize, maxSize)
            return bounded(middle - Offset(anchor.x * size * Ratio, anchor.y * size), size)
        }

        var view by remember(w, h) { mutableStateOf(frame()) }
        var manual by remember(reset) { mutableStateOf(false) }
        LaunchedEffect(reset, manual, w, h) {
            if (manual) return@LaunchedEffect
            val from = view
            val target = frame()
            if (target != from) animate(0f, 1f, animationSpec = tween(420)) { t, _ ->
                view = Viewport(from.origin + (target.origin - from.origin) * t,
                    from.height + (target.height - from.height) * t)
            }
        }
        val pins = terrain.map { (place, p) ->
            val at = view.project(p)
            MapPin(place, at.x, at.y)
        }.filter { it.x in 0f..w && it.y in 0f..h }
        val close by rememberUpdatedState(onClose)
        PhotoMap(pins, selected, onSelect, onExpand) {
            Canvas(Modifier.fillMaxSize().pointerInput(reset, w, h) {
                detectTransformGestures { pivot, pan, factor, _ ->
                    manual = true
                    val old = view
                    val size = (old.height * factor).coerceIn(minSize, maxSize)
                    // El punto bajo los dedos permanece fijo durante el zoom.
                    view = bounded(pivot + pan - (pivot - old.origin) * (size / old.height), size)
                }
            }.pointerInput(Unit) { detectTapGestures(onTap = { close() }) }) {
                drawPlan(bay, view.origin, view.project(Offset(1f, 1f)))
                if (view.height > 1300.dp.toPx()) {
                    drawPlan(center, view.project(PunoPlan.point(-15.8300, -70.0395)),
                        view.project(PunoPlan.point(-15.8459, -70.0200)))
                }
                gps?.let {
                    val at = view.project(PunoPlan.point(it.latitude, it.longitude))
                    drawCircle(Lake.copy(alpha = .16f), 22.dp.toPx(), at)
                    drawCircle(Color.White, 10.dp.toPx(), at)
                    drawCircle(Lake, 7.dp.toPx(), at)
                }
            }
        }
    }
}

private fun DrawScope.drawPlan(plan: ImageBitmap, start: Offset, end: Offset) {
    if (start.x > size.width || start.y > size.height || end.x < 0 || end.y < 0) return
    drawImage(plan, dstOffset = IntOffset(start.x.roundToInt(), start.y.roundToInt()),
        dstSize = IntSize((end.x - start.x).roundToInt(), (end.y - start.y).roundToInt()))
}

@Composable
internal fun MapCredit() {
    val context = LocalContext.current
    Row(Modifier.fillMaxWidth().background(Color.White.copy(alpha = .94f))
        .clickable { ExternalLinks.open(context, "https://www.openstreetmap.org/copyright") }
        .padding(horizontal = 12.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("Plano local", Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, color = Teal)
        Text("© OpenStreetMap", style = MaterialTheme.typography.labelMedium, color = Lake)
    }
}
