package pe.edu.unap.ayniquest.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import pe.edu.unap.ayniquest.model.MapPin
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import pe.edu.unap.ayniquest.BuildConfig
import pe.edu.unap.ayniquest.data.DevicePosition
import pe.edu.unap.ayniquest.data.PlaceCatalog
import pe.edu.unap.ayniquest.model.TouristPlace
import pe.edu.unap.ayniquest.ui.LocationUiState
import pe.edu.unap.ayniquest.ui.components.*
import pe.edu.unap.ayniquest.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    hasLocationPermission: Boolean,
    location: LocationUiState,
    onLocate: () -> Unit,
    onPlace: (String) -> Unit,
    onDirections: (TouristPlace) -> Unit,
    online: Boolean
) {
    val context = LocalContext.current
    val service = remember {
        BuildConfig.MAPS_CONFIGURED &&
            GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context) == ConnectionResult.SUCCESS
    }
    var usePlan by rememberSaveable { mutableStateOf(false) }
    val google = service && online && !usePlan
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    val selected = selectedId?.let(PlaceCatalog::find)
    var showList by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf<String?>(null) }
    var frameIds by rememberSaveable { mutableStateOf(listOf<String>()) }
    val filtered = query.isNotBlank() || category != null
    val places = remember(query, category) { PlaceCatalog.search(query, category) }
    val framing = remember(frameIds) { frameIds.mapNotNull(PlaceCatalog::find) }
    var locating by rememberSaveable { mutableStateOf(false) }
    var focusGps by rememberSaveable { mutableStateOf(false) }
    var reset by remember { mutableIntStateOf(0) }
    val position = location.position.takeIf { hasLocationPermission }
    val snack = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val select: (String) -> Unit = { id ->
        // El primer toque solo abre la tarjeta. La navegación pertenece a su botón.
        selectedId = id
        focusGps = false
        showList = false
        reset++
    }
    val expand: (List<TouristPlace>) -> Unit = { group ->
        frameIds = group.map { it.id }
        selectedId = null
        focusGps = false
        reset++
    }
    val fit: () -> Unit = {
        query = ""
        category = null
        frameIds = emptyList()
        selectedId = null
        focusGps = false
        reset++
    }
    LaunchedEffect(locating, location, hasLocationPermission) {
        if (!locating || location.loading) return@LaunchedEffect
        if (location.error != null) {
            locating = false
            // El aviso sigue visible aunque termine la búsqueda y se recomponga el mapa.
            scope.launch {
                snack.currentSnackbarData?.dismiss()
                snack.showSnackbar(location.error, withDismissAction = true, duration = SnackbarDuration.Short)
            }
        } else if (position != null) {
            locating = false
            selectedId = null
            focusGps = true
            reset++
        }
    }
    LaunchedEffect(focusGps, position, google, reset) {
        if (focusGps && !google && position != null && !PunoPlan.contains(position)) {
            snack.showSnackbar("Tu ubicación está fuera del plano de Puno y su bahía. Usa Cómo llegar para ver la ruta.",
                withDismissAction = true)
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth > 560.dp && maxWidth > maxHeight
        val cardWidth = minOf(356.dp, maxWidth * .48f)
        val cardHeight = minOf(224.dp, maxHeight * .52f)
        val bottomSpace = if (selected != null && !wide) cardHeight + 16.dp else 82.dp
        val sideSpace = if (selected != null && wide) cardWidth + 12.dp else 0.dp
        val mapInsets = PaddingValues(top = 62.dp, end = sideSpace, bottom = bottomSpace)
        val controls = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp + sideSpace, top = 10.dp)

        if (google) {
            GoogleCityMap(hasLocationPermission, position.takeIf { focusGps }, selected, mapInsets,
                reset, places, framing, select, expand, { selectedId = null }, { usePlan = true })
        } else {
            LocalCityMap(selected, position, focusGps, reset, mapInsets, places, framing, select, expand, { selectedId = null })
        }

        Row(controls, horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Surface(onClick = { showList = true }, shape = CircleShape, color = Color.White, shadowElevation = 4.dp) {
                Row(Modifier.heightIn(min = 46.dp).padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.List, null, tint = Lake)
                    Text(if (filtered) "Filtro · ${places.size}" else "Lugares", style = MaterialTheme.typography.labelLarge)
                }
            }
            Surface(onClick = fit, shape = CircleShape, color = Color.White, shadowElevation = 4.dp) {
                Box(Modifier.size(46.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.CenterFocusStrong, "Volver al centro de Puno y borrar filtros", tint = Ink)
                }
            }
        }

        Column(Modifier.align(Alignment.BottomStart).padding(end = sideSpace).fillMaxWidth()) {
            if (selected == null || wide) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.End) {
                    ExtendedFloatingActionButton(
                        onClick = {
                            if (!locating && !location.loading) {
                                locating = true
                                onLocate()
                            }
                        },
                        icon = {
                            if (location.loading) CircularProgressIndicator(Modifier.size(19.dp), color = Color.White, strokeWidth = 2.dp)
                            else Icon(Icons.Rounded.MyLocation, "Mi ubicación")
                        },
                        text = { Text(if (location.loading) "Buscando…" else "Mi ubicación") },
                        containerColor = Lake, contentColor = Color.White, shape = CircleShape
                    )
                }
            }
            if (!google && (selected == null || wide)) MapCredit()
        }

        if (selected != null) {
            val panel = if (wide) Modifier.align(Alignment.CenterEnd).width(cardWidth)
                else Modifier.align(Alignment.BottomCenter).fillMaxWidth()
            val reveal = remember { androidx.compose.animation.core.MutableTransitionState(false).apply { targetState = true } }
            AnimatedVisibility(visibleState = reveal, modifier = panel,
                enter = fadeIn() + slideInVertically { it / 3 }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val size = if (wide) Modifier.padding(8.dp) else Modifier.widthIn(max = 500.dp)
                        .padding(horizontal = 10.dp, vertical = 8.dp).heightIn(max = cardHeight)
                    Crossfade(selected, modifier = size, label = "lugarSeleccionado") { place ->
                        MapPreview(place, onClose = { selectedId = null }, onExplore = { onPlace(place.id) },
                            onDirections = { onDirections(place) })
                    }
                    if (!google && !wide) MapCredit()
                }
            }
        }
        SnackbarHost(snack, Modifier.align(Alignment.TopCenter).padding(top = 63.dp))
    }

    if (showList) {
        var term by rememberSaveable { mutableStateOf(query) }
        var group by rememberSaveable { mutableStateOf(category) }
        val results = remember(term, group) { PlaceCatalog.search(term, group) }
        fun applyFilter() {
            query = term
            category = group
            showList = false
        }
        ModalBottomSheet(onDismissRequest = { showList = false }, containerColor = Color.White,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
            LazyColumn(Modifier.fillMaxWidth().imePadding(), contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Text("Explora Puno", style = MaterialTheme.typography.headlineMedium)
                    Text("Toca un número para acercarte. Mantén pulsada una foto para verla hasta que sueltes.",
                        style = MaterialTheme.typography.bodyMedium)
                }
                item { CatalogFilters(term, group, { term = it }, { group = it }) }
                item {
                    Button(onClick = { applyFilter(); expand(results) }, enabled = results.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth()) {
                        Text("Ver en el mapa · ${results.size}")
                    }
                    if (results.isEmpty()) Text("Sin coincidencias. Cambia el nombre o la categoría.")
                    if (!google) Text(when {
                        !online -> "Sin conexión. El plano y las fotos están en el teléfono."
                        !BuildConfig.MAPS_CONFIGURED -> "Plano local disponible sin clave de Maps."
                        !service -> "Google Play no está disponible. Estás viendo el plano local."
                        else -> "El plano local cubre Puno y su bahía."
                    }, style = MaterialTheme.typography.bodySmall)
                    if (service && online) TextButton(onClick = { usePlan = !usePlan; showList = false }) {
                        Text(if (google) "Ver plano local" else "Volver a Google Maps")
                    }
                }
                results.groupBy { it.category }.forEach { (title, list) ->
                    item(key = title) { Text(title, style = MaterialTheme.typography.titleMedium, color = Teal) }
                    items(list, key = { it.id }) { place ->
                        Surface(onClick = {
                            applyFilter()
                            frameIds = results.map { it.id }
                            select(place.id)
                        }, shape = RoundedCornerShape(18.dp), color = Mist) {
                            Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                PlaceImage(place, Modifier.size(54.dp).clip(CircleShape))
                                Column(Modifier.weight(1f)) {
                                    Text(place.name, style = MaterialTheme.typography.titleSmall)
                                    if (place.photoContext != null) Eyebrow("Foto de contexto")
                                }
                                Icon(Icons.Rounded.Place, null, tint = Lake)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MapPreview(place: TouristPlace, onClose: () -> Unit, onExplore: () -> Unit, onDirections: () -> Unit) {
    Card(shape = RoundedCornerShape(23.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(7.dp)) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PlaceImage(place, Modifier.size(78.dp).clip(RoundedCornerShape(15.dp)))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Eyebrow(if (place.photoContext != null) "Foto de contexto" else place.category)
                    Text(place.name, style = MaterialTheme.typography.titleMedium)
                    Text(place.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onClose, modifier = Modifier.size(36.dp).background(Mist, CircleShape)) {
                    Icon(Icons.Rounded.Close, "Cerrar tarjeta", Modifier.size(19.dp))
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val inset = PaddingValues(horizontal = 7.dp, vertical = 10.dp)
                Button(onClick = onExplore, modifier = Modifier.weight(1.1f).heightIn(min = 46.dp), contentPadding = inset) {
                    Text("Explorar lugar")
                }
                OutlinedButton(onClick = onDirections, modifier = Modifier.weight(1f).heightIn(min = 46.dp), contentPadding = inset) {
                    Text(if (place.id == "uros") "Ir al muelle" else "Cómo llegar")
                }
            }
        }
    }
}

/** La proyección del SDK sitúa cada foto según la cámara real, incluso al girar o hacer zoom. */
@Composable
private fun GoogleCityMap(
    permission: Boolean, gps: DevicePosition?, selected: TouristPlace?, insets: PaddingValues,
    reset: Int, places: List<TouristPlace>, framing: List<TouristPlace>, onSelect: (String) -> Unit,
    onExpand: (List<TouristPlace>) -> Unit, onClose: () -> Unit, onFallback: () -> Unit
) {
    val puno = LatLng(-15.8391, -70.0285)
    val camera = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(puno, 16f)
    }
    var loaded by remember { mutableStateOf(false) }
    val gap = with(LocalDensity.current) { 36.dp.roundToPx() }
    LaunchedEffect(loaded) {
        if (!loaded) { delay(14_000); onFallback() }
    }
    LaunchedEffect(loaded, reset) {
        if (!loaded) return@LaunchedEffect
        val points = framing.map { LatLng(it.point.latitude, it.point.longitude) }
        val update = when {
            selected != null -> CameraUpdateFactory.newLatLngZoom(
                LatLng(selected.point.latitude, selected.point.longitude), 18.8f)
            gps != null -> CameraUpdateFactory.newLatLngZoom(LatLng(gps.latitude, gps.longitude), 16f)
            points.size == 1 -> CameraUpdateFactory.newLatLngZoom(points.first(), 18f)
            points.size > 1 -> {
                val bounds = LatLngBounds.builder()
                points.forEach { bounds.include(it) }
                CameraUpdateFactory.newLatLngBounds(bounds.build(), gap)
            }
            else -> CameraUpdateFactory.newLatLngZoom(puno, 16f)
        }
        camera.animate(update, 470)
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val pins = remember(loaded, camera.position, camera.isMoving, places, width, height, insets) {
            val projection = camera.projection
            if (!loaded || projection == null) emptyList() else places.mapNotNull { place ->
                val point = place.point
                val pixel = projection.toScreenLocation(LatLng(point.latitude, point.longitude))
                if (pixel.x !in 0..width || pixel.y !in 0..height) null
                else MapPin(place, pixel.x.toFloat(), pixel.y.toFloat())
            }
        }
        PhotoMap(pins, selected, onSelect, onExpand) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(), cameraPositionState = camera, contentPadding = insets,
                properties = MapProperties(isMyLocationEnabled = permission),
                uiSettings = MapUiSettings(myLocationButtonEnabled = false, zoomControlsEnabled = false, mapToolbarEnabled = false),
                onMapLoaded = { loaded = true }, onMapClick = { onClose() }
            )
        }
        if (!loaded) {
            Surface(Modifier.align(Alignment.Center), shape = RoundedCornerShape(20.dp), color = Color.White) {
                Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Cargando Google Maps…")
                    TextButton(onClick = onFallback) { Text("Abrir plano local") }
                }
            }
        }
    }
}
