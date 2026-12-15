package pe.edu.unap.ayniquest.model

import kotlin.math.hypot

data class MapPin(val place: TouristPlace, val x: Float, val y: Float)

data class MarkerGroup(val pins: List<MapPin>, val x: Float, val y: Float) {
    val single get() = pins.singleOrNull()?.place
    fun distance(x: Float, y: Float) = hypot(this.x - x, this.y - y)
}

/** Se mide la separación en píxeles de pantalla, por eso los grupos se abren al ampliar. */
fun groupMarkers(pins: List<MapPin>, gap: Float, selectedId: String?): List<MarkerGroup> {
    val groups = mutableListOf<MarkerGroup>()
    for (pin in pins) {
        var group = MarkerGroup(listOf(pin), pin.x, pin.y)
        while (true) {
            val near = groups.minByOrNull { it.distance(group.x, group.y) } ?: break
            if (near.distance(group.x, group.y) >= gap) break
            groups.remove(near)
            val members = near.pins + group.pins
            val selected = members.find { it.place.id == selectedId }
            // Revisa también los vecinos del nuevo centro para evitar solapamientos.
            group = MarkerGroup(members,
                selected?.x ?: members.sumOf { it.x.toDouble() }.toFloat() / members.size,
                selected?.y ?: members.sumOf { it.y.toDouble() }.toFloat() / members.size)
        }
        groups.add(group)
    }
    return groups
}
