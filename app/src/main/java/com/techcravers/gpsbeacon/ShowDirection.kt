package com.techcravers.gpsbeacon

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.*

private val compassPoints = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")

/** The nearest of 8 compass points to a bearing from -180 to 360 degrees. */
fun compassPoint(bearingDegrees: Double): String =
    compassPoints[(((bearingDegrees + 360) % 360 + 22.5) / 45).toInt() % 8]

@Composable
fun ShowDifference(selectedLocations: List<LocationItem>) {
    val difference = if (selectedLocations.size == 2) {
        val location1 = selectedLocations[0]
        val location2 = selectedLocations[1]

        val latitude1 = Math.toRadians(location1.latitude)
        val longitude1 = Math.toRadians(location1.longitude)
        val latitude2 = Math.toRadians(location2.latitude)
        val longitude2 = Math.toRadians(location2.longitude)

        val latitudeDifference = latitude2 - latitude1
        val longitudeDifference = longitude2 - longitude1

        val a = sin(latitudeDifference / 2).pow(2) + cos(latitude1) * cos(latitude2) * sin(longitudeDifference / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        val earthRadius = 6371 * 1000 // Radius of the Earth in meters
        val distance = earthRadius * c

        val heightDifference = location2.altitude - location1.altitude

        val y = sin(longitudeDifference) * cos(latitude2)
        val x = cos(latitude1) * sin(latitude2) - sin(latitude1) * cos(latitude2) * cos(longitudeDifference)
        val bearing = atan2(y, x)
        val bearingDegrees = Math.toDegrees(bearing)

        val direction = compassPoint(bearingDegrees)

        "Direction: ${"%.4f".format(distance)} m $direction, Height : $heightDifference m"
    } else {
        "Select two locations to see the navigation details"
    }

    Text(
        text = difference,
        modifier = Modifier.padding(16.dp)
    )
}