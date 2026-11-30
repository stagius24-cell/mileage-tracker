package com.businesstracker.mileage.ui.history

import android.content.Context
import android.os.SystemClock
import com.businesstracker.mileage.data.local.entity.SavedLocationEntity
import com.businesstracker.mileage.domain.usecase.SearchAddressUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

internal class ManualRouteException(message: String) : Exception(message)

internal data class ManualRoutePoint(val latitude: Double, val longitude: Double) {
    fun isValid(): Boolean = latitude in -90.0..90.0 && longitude in -180.0..180.0
    fun asRouteCoordinate(): String = "$longitude,$latitude"
}

internal const val MANUAL_ROUTE_SOURCE_KEY = "routeSource"
internal const val MANUAL_ROUTE_SOURCE = "osrm"

internal data class ManualDrivingRoute(val miles: Double, val points: List<ManualRoutePoint>) {
    fun waypointsJson(): String = JSONArray().apply {
        points.forEachIndexed { index, point ->
            val waypoint = JSONObject().put("latitude", point.latitude).put("longitude", point.longitude)
            if (index == 0) waypoint.put(MANUAL_ROUTE_SOURCE_KEY, MANUAL_ROUTE_SOURCE)
            put(waypoint)
        }
    }.toString()
}

private val routeRequestLock = Mutex()
private var lastRouteRequestMillis: Long? = null

internal suspend fun calculateManualDrivingRoute(
    context: Context,
    origin: String,
    destination: String,
    savedLocations: List<SavedLocationEntity>
): ManualDrivingRoute {
    val searchAddress = SearchAddressUseCase(context, Dispatchers.IO)

    suspend fun resolve(address: String, label: String): ManualRoutePoint {
        val saved = savedLocations.singleOrNull {
            it.address.ifBlank { it.name }.equals(address, ignoreCase = true)
        }
        val savedPoint = saved?.let { ManualRoutePoint(it.latitude, it.longitude) }
        if (savedPoint != null && savedPoint.isValid() &&
            (savedPoint.latitude != 0.0 || savedPoint.longitude != 0.0)
        ) return savedPoint

        return searchAddress(address, maxResults = 1).firstOrNull()
            ?.let { ManualRoutePoint(it.latitude, it.longitude) }
            ?.takeIf { it.isValid() }
            ?: throw ManualRouteException("Couldn’t locate the $label. Enter a full address or choose a saved location.")
    }

    val start = resolve(origin, "starting location")
    val end = resolve(destination, "destination")
    return withContext(Dispatchers.IO) {
        routeRequestLock.withLock {
            // FOSSGIS allows at most one request per second.
            lastRouteRequestMillis?.let { previous ->
                delay((previous + 1_000L - SystemClock.elapsedRealtime()).coerceAtLeast(0L))
            }
            lastRouteRequestMillis = SystemClock.elapsedRealtime()
            requestRoute(start, end)
        }
    }
}

private fun requestRoute(start: ManualRoutePoint, end: ManualRoutePoint): ManualDrivingRoute {
    val coordinates = "${start.asRouteCoordinate()};${end.asRouteCoordinate()}"
    val url = URL("https://routing.openstreetmap.de/routed-car/route/v1/driving/$coordinates?overview=full&geometries=geojson")
    val connection = url.openConnection() as HttpURLConnection
    try {
        connection.connectTimeout = 8_000
        connection.readTimeout = 10_000
        connection.setRequestProperty("User-Agent", "MileageTracker (https://github.com/stagius24-cell/mileage-tracker)")
        val status = connection.responseCode
        if (status != 200 && status != 400) {
            throw ManualRouteException("The routing service is temporarily unavailable. Try again.")
        }
        val body = if (status == 200) connection.inputStream else connection.errorStream
        val response = body?.bufferedReader()?.use { JSONObject(it.readText()) }
        if (response == null || response.optString("code") != "Ok") {
            throw ManualRouteException("No driving route found between these locations.")
        }
        val route = response.getJSONArray("routes").getJSONObject(0)
        val geometry = route.getJSONObject("geometry").getJSONArray("coordinates")
        val points = List(geometry.length()) { index ->
            val coordinate = geometry.getJSONArray(index)
            ManualRoutePoint(coordinate.getDouble(1), coordinate.getDouble(0))
        }
        val meters = route.getDouble("distance")
        if (!meters.isFinite() || meters <= 0 || points.size < 2 || points.any { !it.isValid() }) {
            throw ManualRouteException("No driving route found between these locations.")
        }
        return ManualDrivingRoute(meters / 1609.344, points)
    } finally {
        connection.disconnect()
    }
}
