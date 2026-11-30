package com.businesstracker.mileage.ui.history

import android.content.Context
import android.content.pm.PackageManager
import com.businesstracker.mileage.data.local.entity.SavedLocationEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

internal data class ManualRoutePoint(val latitude: Double, val longitude: Double)

internal data class ManualDrivingRoute(val miles: Double, val points: List<ManualRoutePoint>) {
    fun waypointsJson(): String = JSONArray().apply {
        points.forEach { point ->
            put(JSONObject().put("latitude", point.latitude).put("longitude", point.longitude))
        }
    }.toString()
}

internal suspend fun calculateManualDrivingRoute(
    context: Context,
    origin: String,
    destination: String,
    savedLocations: List<SavedLocationEntity>
): ManualDrivingRoute = withContext(Dispatchers.IO) {
    fun waypoint(address: String): JSONObject {
        val saved = savedLocations.singleOrNull { it.address.ifBlank { it.name }.equals(address, ignoreCase = true) }
        return if (saved == null) JSONObject().put("address", address)
        else JSONObject().put("location", JSONObject().put("latLng",
            JSONObject().put("latitude", saved.latitude).put("longitude", saved.longitude)))
    }

    val key = context.packageManager.getApplicationInfo(context.packageName, PackageManager.GET_META_DATA)
        .metaData?.getString("com.google.android.geo.API_KEY")
    require(!key.isNullOrBlank()) { "Driving route service is unavailable." }
    val request = JSONObject().put("origin", waypoint(origin)).put("destination", waypoint(destination))
        .put("travelMode", "DRIVE").put("routingPreference", "TRAFFIC_UNAWARE")
        .put("polylineEncoding", "GEO_JSON_LINESTRING")
    val connection = URL("https://routes.googleapis.com/directions/v2:computeRoutes").openConnection() as HttpURLConnection
    try {
        connection.requestMethod = "POST"
        connection.connectTimeout = 10_000
        connection.readTimeout = 12_000
        connection.doOutput = true
        connection.setRequestProperty("Content-Type", "application/json")
        connection.setRequestProperty("X-Goog-Api-Key", key)
        connection.setRequestProperty("X-Goog-FieldMask", "routes.distanceMeters,routes.polyline.geoJsonLinestring")
        connection.outputStream.use { it.write(request.toString().toByteArray(Charsets.UTF_8)) }
        check(connection.responseCode == 200) { "Driving route lookup failed." }
        val response = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
        val route = response.getJSONArray("routes").getJSONObject(0)
        val coordinates = route.getJSONObject("polyline").getJSONObject("geoJsonLinestring").getJSONArray("coordinates")
        val points = List(coordinates.length()) { index ->
            val coordinate = coordinates.getJSONArray(index)
            ManualRoutePoint(coordinate.getDouble(1), coordinate.getDouble(0))
        }
        val meters = route.getInt("distanceMeters")
        require(points.size >= 2 && meters > 0) { "No driving route found." }
        ManualDrivingRoute(meters / 1609.344, points)
    } finally {
        connection.disconnect()
    }
}
