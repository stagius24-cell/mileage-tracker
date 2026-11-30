package com.businesstracker.mileage.ui.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.businesstracker.mileage.ui.components.AppFloatingBottomSheet
import com.businesstracker.mileage.data.local.entity.SavedLocationEntity
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ManualTripDialog(
    onDismiss: () -> Unit,
    savedLocations: List<SavedLocationEntity>,
    onSave: (String, Long, Long, String, String, ManualDrivingRoute, (String?) -> Unit) -> Unit
) {
    var date by remember { mutableStateOf(LocalDate.now().toString()) }
    var start by remember { mutableStateOf("09:00") }
    var end by remember { mutableStateOf("09:30") }
    var overnight by remember { mutableStateOf(false) }
    var origin by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var picker by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current.applicationContext
    val originAddress = origin.trim()
    val destinationAddress = destination.trim()
    val hasEndpoints = originAddress.isNotBlank() && destinationAddress.isNotBlank()
    var retry by remember { mutableIntStateOf(0) }
    var route by remember(originAddress, destinationAddress, savedLocations, retry) { mutableStateOf<ManualDrivingRoute?>(null) }
    var routeError by remember(originAddress, destinationAddress, savedLocations, retry) { mutableStateOf<String?>(null) }
    var manualMiles by remember(originAddress, destinationAddress) { mutableStateOf("") }
    val fallbackMiles = manualMiles.trim().replace(',', '.').toDoubleOrNull()
        ?.takeIf { it.isFinite() && it > 0 }
    val routeToSave = route ?: fallbackMiles?.takeIf { routeError != null }?.let {
        ManualDrivingRoute(it, emptyList())
    }
    LaunchedEffect(originAddress, destinationAddress, savedLocations, retry) {
        if (!hasEndpoints) return@LaunchedEffect
        delay(600)
        try {
            route = calculateManualDrivingRoute(context, originAddress, destinationAddress, savedLocations)
        } catch (e: CancellationException) {
            throw e
        } catch (e: ManualRouteException) {
            routeError = e.message
        } catch (_: Exception) {
            routeError = "Couldn’t calculate a driving route. Check the addresses or try again."
        }
    }
    AppFloatingBottomSheet(
        onDismissRequest = onDismiss, isDismissible = !saving,
        title = "Add trip"
    ) {
            Column(Modifier.fillMaxWidth().weight(1f, fill = false).padding(horizontal = 20.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val timeFormat = java.time.format.DateTimeFormatter.ofPattern(if (android.text.format.DateFormat.is24HourFormat(LocalContext.current)) "HH:mm" else "h:mm a")
                ManualPickerRow("Date & time", "${LocalDate.parse(date).format(java.time.format.DateTimeFormatter.ofPattern("MMM d, yyyy"))} · ${LocalTime.parse(start).format(timeFormat)} – ${LocalTime.parse(end).format(timeFormat)}${if (overnight) " (+1 day)" else ""}") { if (!saving) picker = "schedule" }
                TextButton(onClick = { picker = "origin" }, enabled = !saving) { Text("Choose saved starting location") }
                OutlinedTextField(origin, { origin = it }, label = { Text("Starting location") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true, enabled = !saving)
                TextButton(onClick = { picker = "destination" }, enabled = !saving) { Text("Choose saved destination") }
                OutlinedTextField(destination, { destination = it }, label = { Text("Destination") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true, enabled = !saving)
                val calculatedRoute = route
                when {
                    calculatedRoute != null -> {
                        Text("%.1f mi · Estimated driving distance".format(calculatedRoute.miles))
                        ManualRouteAttribution()
                    }
                    routeError != null -> {
                        Text(routeError.orEmpty(),
                            color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = { retry++ }, enabled = !saving) { Text("Retry route") }
                        OutlinedTextField(
                            value = manualMiles,
                            onValueChange = { manualMiles = it },
                            label = { Text("Distance driven (miles)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            enabled = !saving
                        )
                    }
                    hasEndpoints -> Text("Calculating driving route…")
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp, androidx.compose.ui.Alignment.End)) {
            TextButton(onDismiss, enabled = !saving) { Text("Cancel") }
            Button(enabled = !saving && routeToSave != null, shape = RoundedCornerShape(12.dp), onClick = {
                try {
                    val day = LocalDate.parse(date)
                    val zone = ZoneId.systemDefault()
                    val from = day.atTime(LocalTime.parse(start)).atZone(zone).toInstant().toEpochMilli()
                    val to = day.plusDays(if (overnight) 1 else 0).atTime(LocalTime.parse(end)).atZone(zone).toInstant().toEpochMilli()
                    val drivingRoute = checkNotNull(routeToSave)
                    require(to > from) { "End time must be after start time." }
                    require(origin.isNotBlank() && destination.isNotBlank()) { "Enter both locations." }
                    saving = true
                    onSave(day.toString(), from, to, origin.trim(), destination.trim(), drivingRoute) {
                        saving = false
                        if (it == null) onDismiss() else error = it
                    }
                } catch (e: Exception) { error = e.message ?: "Check date and times." }
            }) { Text(if (saving) "Saving…" else "Save trip") }
            }
    }
    if (picker == "schedule") {
        com.businesstracker.mileage.ui.components.DateTimeRangePicker(
            initialDate = LocalDate.parse(date), initialStart = LocalTime.parse(start),
            initialEnd = LocalTime.parse(end), initialOvernight = overnight,
            onCancel = { picker = null },
            onApply = { day, from, to, nextDay ->
                date = day.toString(); start = from.toString(); end = to.toString(); overnight = nextDay
                error = null; picker = null
            }
        )
    }
    if (picker == "origin" || picker == "destination") AppFloatingBottomSheet(
        onDismissRequest = { picker = null }, title = "Saved locations"
    ) {
        Column(Modifier.fillMaxWidth().heightIn(max = 400.dp).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            if (savedLocations.isEmpty()) Text("No saved locations yet. Enter an address in the trip form.")
            savedLocations.forEach { location ->
                Column(Modifier.fillMaxWidth().clickable {
                    if (picker == "origin") origin = location.address.ifBlank { location.name }
                    else destination = location.address.ifBlank { location.name }
                    picker = null
                }.padding(vertical = 12.dp)) {
                    Text(location.name, fontWeight = FontWeight.Medium)
                    Text(location.address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun ManualPickerRow(label: String, value: String, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Column { Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant); Text(value, fontWeight = FontWeight.Medium) }
            Text("⌄")
        }
    }
}

@Composable
internal fun ManualRouteAttribution(modifier: Modifier = Modifier) {
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Text("Routing © OpenStreetMap contributors", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall)
        TextButton(onClick = { uriHandler.openUri("https://www.openstreetmap.org/fixthemap") }) {
            Text("Fix the map", style = MaterialTheme.typography.labelSmall)
        }
    }
}
