package com.businesstracker.mileage.ui.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.TripOrigin
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.ui.graphics.vector.ImageVector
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
    Dialog(onDismissRequest = { if (!saving) onDismiss() }, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.systemBars).imePadding(), contentAlignment = Alignment.BottomCenter) {
            Surface(Modifier.fillMaxWidth().heightIn(max = maxHeight * 0.94f), shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp), color = MaterialTheme.colorScheme.surface) {
                Column {
                    Box(Modifier.fillMaxWidth().height(32.dp).pointerInput(saving) {
                        var drag = 0f
                        detectVerticalDragGestures(onDragStart = { drag = 0f }, onDragEnd = { if (!saving && drag > 70.dp.toPx()) onDismiss() }) { change, amount ->
                            change.consume()
                            drag += amount
                        }
                    }, contentAlignment = Alignment.Center) {
                        Box(Modifier.size(36.dp, 4.dp).background(MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(2.dp)))
                    }
                    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Add trip", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                        IconButton(onClick = onDismiss, enabled = !saving) { Icon(Icons.Default.Close, contentDescription = "Close") }
                    }
            Column(Modifier.fillMaxWidth().weight(1f, fill = false).padding(horizontal = 20.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val timeFormat = java.time.format.DateTimeFormatter.ofPattern(if (android.text.format.DateFormat.is24HourFormat(LocalContext.current)) "HH:mm" else "h:mm a")
                ManualPickerRow("Date & time", "${LocalDate.parse(date).format(java.time.format.DateTimeFormatter.ofPattern("MMM d, yyyy"))} · ${LocalTime.parse(start).format(timeFormat)} – ${LocalTime.parse(end).format(timeFormat)}${if (overnight) " (+1 day)" else ""}") { if (!saving) picker = "schedule" }
                ManualLocationRow(
                    label = "Starting location", value = origin, onValueChange = { origin = it },
                    icon = Icons.Outlined.TripOrigin, enabled = !saving,
                    onChooseSaved = { picker = "origin" }
                )
                ManualLocationRow(
                    label = "Destination", value = destination, onValueChange = { destination = it },
                    icon = Icons.Outlined.LocationOn, enabled = !saving,
                    onChooseSaved = { picker = "destination" }
                )
                val calculatedRoute = route
                when {
                    calculatedRoute != null -> {
                        Text("%.1f mi · Estimated driving distance".format(calculatedRoute.miles))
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
            Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 48.dp), horizontalArrangement = Arrangement.spacedBy(12.dp, androidx.compose.ui.Alignment.End)) {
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
            }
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
private fun ManualLocationRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    icon: ImageVector,
    enabled: Boolean,
    onChooseSaved: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IconButton(onClick = onChooseSaved, enabled = enabled, modifier = Modifier.size(48.dp)) {
            Icon(icon, contentDescription = "Choose saved $label", tint = MaterialTheme.colorScheme.primary)
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            enabled = enabled
        )
    }
}
