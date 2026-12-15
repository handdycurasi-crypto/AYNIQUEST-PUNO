package pe.edu.unap.ayniquest.navigation

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import pe.edu.unap.ayniquest.ui.theme.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import pe.edu.unap.ayniquest.R
import pe.edu.unap.ayniquest.data.PlaceCatalog
import pe.edu.unap.ayniquest.ui.AyniViewModel
import pe.edu.unap.ayniquest.ui.components.InfoBanner
import pe.edu.unap.ayniquest.ui.screens.DetailScreen
import pe.edu.unap.ayniquest.ui.screens.HomeScreen
import pe.edu.unap.ayniquest.ui.screens.MapScreen
import pe.edu.unap.ayniquest.ui.screens.MissionsScreen
import pe.edu.unap.ayniquest.ui.screens.ProgressScreen
import pe.edu.unap.ayniquest.util.ExternalLinks
import pe.edu.unap.ayniquest.util.rememberOnlineStatus

private data class Tab(val route: String, val label: String, val icon: ImageVector)
private val tabs = listOf(
    Tab("home", "Inicio", Icons.Rounded.Home),
    Tab("map", "Mapa", Icons.Rounded.Map),
    Tab("missions", "Misiones", Icons.Rounded.Explore),
    Tab("progress", "Progreso", Icons.Rounded.EmojiEvents)
)

/** Un NavHost contiene las cinco pantallas; el ViewModel conserva el estado compartido. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AyniQuestApp(vm: AyniViewModel = viewModel()) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route.orEmpty()
    val progressState by vm.progress.collectAsStateWithLifecycle()
    val location by vm.location.collectAsStateWithLifecycle()
    val articles by vm.articles.collectAsStateWithLifecycle()
    val saving by vm.saving.collectAsStateWithLifecycle()
    val feedback by vm.feedback.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current
    val online = rememberOnlineStatus()
    fun permissionGranted() = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    var hasPermission by remember { mutableStateOf(permissionGranted()) }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val granted = permissionGranted()
                if (hasPermission && !granted) vm.clearLocation()
                hasPermission = granted
            }
        }
        lifecycle.lifecycle.addObserver(observer)
        onDispose { lifecycle.lifecycle.removeObserver(observer) }
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        hasPermission = permissionGranted()
        if (hasPermission) vm.locate() else vm.locationDenied()
    }
    val locate: () -> Unit = {
        hasPermission = permissionGranted()
        if (hasPermission) vm.locate()
        else {
            vm.clearLocation()
            permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    }
    fun goTab(destination: String) {
        nav.navigate(destination) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    fun openPlace(id: String) { nav.navigate("detail/$id") { launchSingleTop = true } }
    fun startChallenge(id: String) {
        vm.clearFeedback()
        nav.navigate("missions?placeId=$id") { launchSingleTop = true }
    }
    LaunchedEffect(message) {
        message?.let { snackbar.showSnackbar(it); vm.clearMessage() }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (route.startsWith("home")) Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(R.drawable.ic_ayniquest), null, Modifier.size(30.dp))
                        Text("AYNIQUEST", Modifier.padding(start = 10.dp), style = MaterialTheme.typography.titleLarge)
                    } else Text(if (route.startsWith("detail")) "Descubre Puno" else if (route == "map") "Mapa de Puno" else tabs.find { route.startsWith(it.route) }?.label ?: "AYNIQUEST")
                },
                navigationIcon = {
                    if (route.startsWith("detail")) IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Volver")
                    }
                },
                actions = {
                    TextButton(onClick = { goTab("progress") }) {
                        Text(if (progressState.ready) "${progressState.value.points} pts" else "… pts")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 0.dp) {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = route.startsWith(tab.route), onClick = { goTab(tab.route) },
                        colors = NavigationBarItemDefaults.colors(indicatorColor = Mint, selectedIconColor = Teal,
                            selectedTextColor = Teal, unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant),
                        icon = { Icon(tab.icon, null) }, label = { Text(tab.label) }
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (!online && route != "map") InfoBanner("Sin conexión · las misiones y el progreso siguen disponibles.", Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp))
            if (!progressState.ready && progressState.error == null) LinearProgressIndicator(Modifier.fillMaxWidth())
            progressState.error?.let { error ->
                InfoBanner(error, Modifier.fillMaxWidth().padding(horizontal = 16.dp))
                TextButton(onClick = vm::reloadProgress) { Text("Reintentar lectura del progreso") }
            }
            NavHost(navController = nav, startDestination = "home", modifier = Modifier.weight(1f)) {
                composable("home") {
                    HomeScreen(progressState.value, { goTab("map") }, { goTab("missions") }, { goTab("progress") }, ::openPlace, ::startChallenge)
                }
                composable("map") {
                    MapScreen(hasPermission, location, locate, ::openPlace, online = online,
                        onDirections = { ExternalLinks.open(context, ExternalLinks.directions(it)) })
                }
                composable("detail/{placeId}", arguments = listOf(navArgument("placeId") { type = NavType.StringType })) { backStack ->
                    val id = backStack.arguments?.getString("placeId").orEmpty()
                    val place = PlaceCatalog.find(id)
                    if (place == null) {
                        InfoBanner("Lugar no encontrado.", Modifier.padding(20.dp))
                    } else {
                        LaunchedEffect(id) { vm.loadArticle(id) }
                        DetailScreen(place, id in progressState.value.completedIds, articles[id],
                            onMission = { startChallenge(id) },
                            onDirections = { ExternalLinks.open(context, ExternalLinks.directions(place)) },
                            onOpenUrl = { ExternalLinks.open(context, it) },
                            onRetryArticle = { vm.loadArticle(id, retry = true) })
                    }
                }
                composable("missions?placeId={placeId}", arguments = listOf(navArgument("placeId") {
                    type = NavType.StringType; defaultValue = ""
                })) { backStack ->
                    MissionsScreen(progressState, backStack.arguments?.getString("placeId").orEmpty(),
                        saving, location, feedback, vm::setDemoMode, locate, vm::submitAnswer, vm::clearFeedback, ::openPlace)
                }
                composable("progress") { ProgressScreen(progressState.value) { goTab("missions") } }
            }
        }
    }
}
