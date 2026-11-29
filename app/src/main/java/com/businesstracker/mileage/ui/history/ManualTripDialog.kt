package com.businesstracker.mileage.ui.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.*

@Composable
internal fun ManualTripDialog(
    onDismiss: () -> Unit,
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
    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text("Add trip") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(date, { date = it }, label = { Text("Date (YYYY-MM-DD)") }, singleLine = true, enabled = !saving)
                OutlinedTextField(start, { start = it }, label = { Text("Start time (HH:mm)") }, singleLine = true, enabled = !saving)
                OutlinedTextField(end, { end = it }, label = { Text("End time (HH:mm, same day)") }, singleLine = true, enabled = !saving)
                OutlinedTextField(origin, { origin = it }, label = { Text("Starting location") }, singleLine = true, enabled = !saving)
                OutlinedTextField(destination, { destination = it }, label = { Text("Destination") }, singleLine = true, enabled = !saving)
                OutlinedTextField(miles, { miles = it }, label = { Text("Distance (miles)") }, singleLine = true, enabled = !saving)
                Row { Checkbox(business, { business = it }, enabled = !saving); Text("Business trip", Modifier.padding(top = 12.dp)) }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        dismissButton = { TextButton(onDismiss, enabled = !saving) { Text("Cancel") } },
        confirmButton = {
            TextButton(enabled = !saving, onClick = {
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
    )
}
