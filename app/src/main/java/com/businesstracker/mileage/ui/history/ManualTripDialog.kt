package com.businesstracker.mileage.ui.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ManualTripDialog(
    onDismiss: () -> Unit,
    savedLocations: List<SavedLocationEntity>,
    onSave: (String, Long, Long, String, String, Double, Boolean, (String?) -> Unit) -> Unit
) {
    var date by remember { mutableStateOf(LocalDate.now().toString()) }
    var start by remember { mutableStateOf("09:00") }
    var end by remember { mutableStateOf("09:30") }
    var origin by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var miles by remember { mutableStateOf("") }
    var business by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var picker by remember { mutableStateOf<String?>(null) }
    val dateState = rememberDatePickerState(initialSelectedDateMillis = LocalDate.parse(date).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
    AppFloatingBottomSheet(
        onDismissRequest = onDismiss, isDismissible = !saving,
        title = "Add trip"
    ) {
            Column(Modifier.fillMaxWidth().weight(1f, fill = false).padding(horizontal = 20.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ManualPickerRow("Date", LocalDate.parse(date).format(java.time.format.DateTimeFormatter.ofPattern("EEE, MMM d, yyyy"))) { if (!saving) picker = "date" }
                val use24Hour = android.text.format.DateFormat.is24HourFormat(LocalContext.current)
                val timeFormat = java.time.format.DateTimeFormatter.ofPattern(if (use24Hour) "HH:mm" else "h:mm a")
                ManualPickerRow("Start time", LocalTime.parse(start).format(timeFormat)) { if (!saving) picker = "startTime" }
                ManualPickerRow("End time · same day", LocalTime.parse(end).format(timeFormat)) { if (!saving) picker = "endTime" }
                TextButton(onClick = { picker = "origin" }, enabled = !saving) { Text("Choose saved starting location") }
                OutlinedTextField(origin, { origin = it }, label = { Text("Starting location") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true, enabled = !saving)
                TextButton(onClick = { picker = "destination" }, enabled = !saving) { Text("Choose saved destination") }
                OutlinedTextField(destination, { destination = it }, label = { Text("Destination") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true, enabled = !saving)
                OutlinedTextField(miles, { miles = it }, label = { Text("Distance (miles)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, enabled = !saving)
                Row { Checkbox(business, { business = it }, enabled = !saving); Text("Business trip", Modifier.padding(top = 12.dp)) }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp, androidx.compose.ui.Alignment.End)) {
            TextButton(onDismiss, enabled = !saving) { Text("Cancel") }
            Button(enabled = !saving, shape = RoundedCornerShape(12.dp), onClick = {
                try {
                    val day = LocalDate.parse(date)
                    val zone = ZoneId.systemDefault()
                    val from = day.atTime(LocalTime.parse(start)).atZone(zone).toInstant().toEpochMilli()
                    val to = day.atTime(LocalTime.parse(end)).atZone(zone).toInstant().toEpochMilli()
                    val distance = miles.toDoubleOrNull()
                    require(to > from) { "End time must be after start time." }
                    require(distance != null && distance.isFinite() && distance > 0) { "Enter a positive mileage." }
                    require(origin.isNotBlank() && destination.isNotBlank()) { "Enter both locations." }
                    saving = true
                    onSave(day.toString(), from, to, origin.trim(), destination.trim(), distance, business) {
                        saving = false
                        if (it == null) onDismiss() else error = it
                    }
                } catch (e: Exception) { error = e.message ?: "Check date, times and mileage." }
            }) { Text(if (saving) "Saving…" else "Save trip") }
            }
    }
    if (picker == "startTime" || picker == "endTime") {
        val editingStart = picker == "startTime"
        key(picker) {
            ManualTripTimePicker(
                title = if (editingStart) "Start time" else "End time",
                initialTime = LocalTime.parse(if (editingStart) start else end),
                onDismiss = { picker = null },
                onConfirm = { time ->
                    if (editingStart) start = time.toString() else end = time.toString()
                    error = null
                    picker = null
                }
            )
        }
    }
    if (picker == "date") AppFloatingBottomSheet(onDismissRequest = { picker = null }, title = "Trip date") {
        DatePicker(state = dateState, showModeToggle = false, title = null, headline = null)
        Button(onClick = {
            dateState.selectedDateMillis?.let { date = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString() }
            picker = null
        }, modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) { Text("Use date") }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ManualTripTimePicker(
    title: String,
    initialTime: LocalTime,
    onDismiss: () -> Unit,
    onConfirm: (LocalTime) -> Unit
) {
    val use24Hour = android.text.format.DateFormat.is24HourFormat(LocalContext.current)
    val timeState = rememberTimePickerState(
        initialHour = initialTime.hour,
        initialMinute = initialTime.minute,
        is24Hour = use24Hour
    )
    var keyboardMode by rememberSaveable { mutableStateOf(false) }
    AppFloatingBottomSheet(onDismissRequest = onDismiss, title = title) {
        Column(
            Modifier.fillMaxWidth().weight(1f, fill = false)
                .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (keyboardMode) TimeInput(state = timeState) else TimePicker(state = timeState)
            TextButton(onClick = { keyboardMode = !keyboardMode }) {
                Text(if (keyboardMode) "Use clock" else "Use keyboard")
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)
        ) {
            TextButton(onClick = onDismiss) { Text("Cancel") }
            Button(onClick = { onConfirm(LocalTime.of(timeState.hour, timeState.minute)) },
                shape = RoundedCornerShape(12.dp)) { Text("Use time") }
        }
    }
}
