package com.techcravers.gpsbeacon

/** Beacons first, then a blank line, then the Wi-Fi networks. */
fun toCsv(locations: List<LocationItem>, wifiNetworks: List<WifiNetworkItem>): String = buildString {
    append("ID,Latitude,Longitude,Altitude\n")
    for (item in locations) {
        append("${item.id},${item.latitude},${item.longitude},${item.altitude}\n")
    }
    append("\nSSID,RSSI,Latitude,Longitude,Altitude\n")
    for (network in wifiNetworks) {
        val place = network.location
        append("${network.ssid},${network.rssi},${place.latitude},${place.longitude},${place.altitude}\n")
    }
}

/** Reads the beacons from [toCsv] output. Rows that cannot be read are skipped. */
fun parseLocations(csv: String): List<LocationItem> =
    csv.lines()
        .drop(1) // header
        .takeWhile { it.isNotBlank() } // the Wi-Fi section follows the blank line
        .mapNotNull { line ->
            val columns = line.split(",")
            if (columns.size != 4) return@mapNotNull null
            val id = columns[0].toIntOrNull() ?: return@mapNotNull null
            val latitude = columns[1].toDoubleOrNull() ?: return@mapNotNull null
            val longitude = columns[2].toDoubleOrNull() ?: return@mapNotNull null
            val altitude = columns[3].toDoubleOrNull() ?: return@mapNotNull null
            val text = "Latitude: $latitude, Longitude: $longitude, Altitude: $altitude"
            LocationItem(id, text, latitude, longitude, altitude)
        }
