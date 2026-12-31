package com.techcravers.gpsbeacon

import org.junit.Assert.assertEquals
import org.junit.Test

class LocationCsvTest {
    private fun beacon(id: Int, latitude: Double, longitude: Double, altitude: Double) = LocationItem(
        id, "Latitude: $latitude, Longitude: $longitude, Altitude: $altitude", latitude, longitude, altitude
    )

    private val beacons = listOf(beacon(0, 17.385, 78.4867, 542.3), beacon(1, -33.8688, -151.2093, 0.0))

    @Test
    fun exportedBeaconsImportUnchanged() {
        assertEquals(beacons, parseLocations(toCsv(beacons, emptyList())))
    }

    @Test
    fun wifiNetworksAreNotReadAsBeacons() {
        val wifi = listOf(WifiNetworkItem("home", -50, beacons[0]), WifiNetworkItem("7", -60, beacons[1]))
        assertEquals(beacons, parseLocations(toCsv(beacons, wifi)))
    }

    @Test
    fun damagedRowsAreSkipped() {
        val csv = "ID,Latitude,Longitude,Altitude\nx,1.0,2.0,3.0\n5,1.0\n0,17.385,78.4867,542.3\n"
        assertEquals(listOf(beacons[0]), parseLocations(csv))
    }

    @Test
    fun windowsLineEndingsAreAccepted() {
        assertEquals(beacons, parseLocations(toCsv(beacons, emptyList()).replace("\n", "\r\n")))
    }

    @Test
    fun emptyFileGivesNoBeacons() {
        assertEquals(emptyList<LocationItem>(), parseLocations(""))
    }
}
