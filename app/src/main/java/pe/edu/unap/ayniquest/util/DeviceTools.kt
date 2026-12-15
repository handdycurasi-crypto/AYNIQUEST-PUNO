package pe.edu.unap.ayniquest.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import pe.edu.unap.ayniquest.model.TouristPlace

object ExternalLinks {
    // Los Uros requieren una embarcación. El tramo a pie termina en el muelle.
    fun directions(place: TouristPlace): String {
        val target = if (place.id == "uros") {
            requireNotNull(pe.edu.unap.ayniquest.data.PlaceCatalog.find("puerto")).point
        } else place.point
        val url = Uri.parse("https://www.google.com/maps/dir/").buildUpon()
            .appendQueryParameter("api", "1")
            .appendQueryParameter("destination", "${target.latitude},${target.longitude}")
        if (place.id !in listOf("yavari", "milenario")) url.appendQueryParameter("travelmode", "walking")
        return url.build().toString()
    }

    // Se enlaza la ficha externa para consultar imágenes propias de cada recinto.
    fun photoSource(place: TouristPlace): String {
        val source = place.locationSource.orEmpty()
        if (source.startsWith("https://www.google.com/maps/")) return source
        return Uri.parse("https://www.google.com/maps/search/").buildUpon()
            .appendQueryParameter("api", "1")
            .appendQueryParameter("query", place.name + ", Puno, Perú").build().toString()
    }

    fun open(context: Context, url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (error: ActivityNotFoundException) {
            Toast.makeText(context, "Instala un navegador o Google Maps para abrir el enlace.", Toast.LENGTH_LONG).show()
        }
    }
}

@Composable
fun rememberOnlineStatus(): Boolean {
    val context = LocalContext.current
    val manager = remember { context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager }
    fun connected(): Boolean {
        val capabilities = manager.getNetworkCapabilities(manager.activeNetwork) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
    var online by remember { mutableStateOf(connected()) }
    DisposableEffect(manager) {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { online = connected() }
            override fun onLost(network: Network) { online = connected() }
            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) { online = connected() }
        }
        manager.registerDefaultNetworkCallback(callback)
        onDispose { manager.unregisterNetworkCallback(callback) }
    }
    return online
}
