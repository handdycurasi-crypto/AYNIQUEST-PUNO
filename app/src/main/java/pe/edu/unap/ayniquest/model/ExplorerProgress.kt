package pe.edu.unap.ayniquest.model

import pe.edu.unap.ayniquest.data.PlaceCatalog

data class ExplorerProgress(
    val completedIds: Set<String> = emptySet(),
    val demoIds: Set<String> = emptySet(),
    val demoMode: Boolean = true
) {
    // Los puntos se derivan de IDs únicos: no existe un contador que pueda sumarse dos veces.
    val completedPlaces get() = PlaceCatalog.missions.filter { it.id in completedIds }
    val points get() = completedPlaces.sumOf { requireNotNull(it.mission).points }
    val completedCount get() = completedPlaces.size
    val verifiedVisits get() = completedPlaces.count { it.id !in demoIds }
    val fraction get() = completedCount.toFloat() / PlaceCatalog.missions.size
    val level: String get() = when (completedCount) {
        0 -> "Nuevo caminante"
        1 -> "Caminante del lago"
        2 -> "Explorador cultural"
        else -> "Guardián de Puno"
    }
    val nextLevel: String get() = when (completedCount) {
        0 -> "Caminante del lago"
        1 -> "Explorador cultural"
        else -> "Guardián de Puno"
    }
}
