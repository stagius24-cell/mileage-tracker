package com.businesstracker.mileage.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.*
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.time.*
import java.time.format.DateTimeFormatter

/** Draft selections are committed together. Zone gaps and ambiguous DST times require correction. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DateTimeRangePicker(
    initialDate: LocalDate, initialStart: LocalTime, initialEnd: LocalTime,
    initialOvernight: Boolean = false,
    minDate: LocalDate? = null, maxDate: LocalDate? = null,
    allowOvernight: Boolean = true,
    use24Hour: Boolean = android.text.format.DateFormat.is24HourFormat(LocalContext.current),
    zone: ZoneId = ZoneId.systemDefault(),
    validate: (ZonedDateTime, ZonedDateTime) -> String? = { _, _ -> null },
    onCancel: () -> Unit,
    onApply: (LocalDate, LocalTime, LocalTime, Boolean) -> Unit
) {
    var date by remember { mutableStateOf(initialDate) }
    var month by remember { mutableStateOf(YearMonth.from(initialDate)) }
    var start by remember { mutableStateOf(initialStart) }
    var end by remember { mutableStateOf(initialEnd) }
    var overnight by remember { mutableStateOf(initialOvernight) }
    var calendarExpanded by remember { mutableStateOf(false) }
    var chooseMonth by remember { mutableStateOf(false) }
    val from = date.atTime(start)
    val to = date.plusDays(if (overnight) 1 else 0).atTime(end)
    val offsetsValid = zone.rules.getValidOffsets(from).size == 1 && zone.rules.getValidOffsets(to).size == 1
    val error = when {
        minDate != null && date < minDate -> "Choose a later date."
        maxDate != null && to.toLocalDate() > maxDate -> "Choose an earlier date."
        !offsetsValid -> "This time is skipped or repeated by daylight saving. Choose another time."
        !to.atZone(zone).isAfter(from.atZone(zone)) -> "End must follow start. Select Ends next day for an overnight trip."
        else -> validate(from.atZone(zone), to.atZone(zone))
    }
    val minutes = Duration.between(from.atZone(zone), to.atZone(zone)).toMinutes()
    Dialog(onDismissRequest = onCancel, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.systemBars).imePadding(), contentAlignment = Alignment.BottomCenter) {
            Surface(Modifier.fillMaxWidth().height(maxHeight * 0.85f), shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp), color = MaterialTheme.colorScheme.surface) {
                Column(Modifier.fillMaxSize()) {
                    Box(Modifier.fillMaxWidth().height(16.dp).pointerInput(Unit) {
                        var drag = 0f
                        detectVerticalDragGestures(onDragStart = { drag = 0f }, onDragEnd = { if (drag > 70.dp.toPx()) onCancel() }) { change, amount -> change.consume(); drag += amount }
                    }, contentAlignment = Alignment.Center) {
                        Box(Modifier.size(36.dp, 4.dp).background(MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(2.dp)))
                    }
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Select date & time", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        IconButton(onClick = onCancel) { Icon(Icons.Outlined.Close, contentDescription = "Close") }
                    }
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(onClick = { calendarExpanded = !calendarExpanded }, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(Icons.Outlined.CalendarToday, null, tint = MaterialTheme.colorScheme.primary)
                                Column(Modifier.weight(1f)) {
                                    Text("Trip date", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(date.format(DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy")), style = MaterialTheme.typography.titleSmall)
                                }
                                Icon(Icons.Outlined.ExpandMore, contentDescription = if (calendarExpanded) "Hide calendar" else "Show calendar")
                            }
                        }
                        if (calendarExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Date", modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                            TextButton(onClick = { month = month.minusMonths(1) }) { Text("‹") }
                            TextButton(onClick = { chooseMonth = !chooseMonth }) { Text(month.format(DateTimeFormatter.ofPattern("MMM yyyy")) + " ⌄") }
                            TextButton(onClick = { month = month.plusMonths(1) }) { Text("›") }
                        }
                        if (chooseMonth) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(onClick = { month = month.minusYears(1) }) { Text("‹") }
                                Text(month.year.toString(), modifier = Modifier.weight(1f))
                                TextButton(onClick = { month = month.plusYears(1) }) { Text("›") }
                            }
                            repeat(3) { row -> Row { repeat(4) { col ->
                                val m = row * 4 + col + 1
                                TextButton(onClick = { month = YearMonth.of(month.year, m); chooseMonth = false }, modifier = Modifier.weight(1f)) { Text(Month.of(m).name.take(3), fontSize = 12.sp) }
                            } } }
                        } else {
                            Row { listOf("M", "T", "W", "T", "F", "S", "S").forEach { Text(it, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center, fontSize = 12.sp) } }
                            val first = month.atDay(1).minusDays((month.atDay(1).dayOfWeek.value - 1).toLong())
                            val weeks = (month.atDay(1).dayOfWeek.value - 1 + month.lengthOfMonth() + 6) / 7
                            repeat(weeks) { week -> Row { repeat(7) { day ->
                                val d = first.plusDays((week * 7 + day).toLong())
                                val enabled = (minDate == null || d >= minDate) && (maxDate == null || d <= maxDate)
                                Surface(onClick = { date = d; month = YearMonth.from(d); calendarExpanded = false }, enabled = enabled,
                                    modifier = Modifier.weight(1f).height(36.dp), shape = RoundedCornerShape(10.dp),
                                    border = if (d == LocalDate.now(zone) && d != date) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                                    color = if (d == date) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface) {
                                    Box(contentAlignment = Alignment.Center) { Text(d.dayOfMonth.toString(), fontSize = 13.sp, color = if (d == date) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = if (!enabled) .25f else if (d.month != month.month) .4f else 1f)) }
                                }
                            } } }
                        }
                        }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            TimeWheels("Start", start, use24Hour, { start = it }, Modifier.weight(1f))
                            TimeWheels("End", end, use24Hour, { end = it }, Modifier.weight(1f))
                        }
                        if (allowOvernight) Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Ends next day", fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Switch(overnight, { overnight = it })
                        }
                        Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .4f)) {
                            Text(error ?: "Duration · ${minutes / 60}h ${minutes % 60}m", modifier = Modifier.fillMaxWidth().padding(8.dp), fontSize = 12.sp, color = if (error != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.navigationBarsIgnoringVisibility)
                            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 40.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(12.dp)) { Text("Cancel") }
                        Button(onClick = { onApply(date, start, end, overnight) }, enabled = error == null, modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(12.dp)) { Text("Apply") }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeWheels(label: String, value: LocalTime, use24: Boolean, change: (LocalTime) -> Unit, modifier: Modifier) {
    Surface(modifier, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(Modifier.padding(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Schedule, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
            Row {
                Wheel(if (use24) 24 else 12, if (use24) value.hour else (value.hour + 11) % 12,
                    { if (use24) "%02d".format(it) else (it + 1).toString() },
                    { change(value.withHour(if (use24) it else (it + 1) % 12 + (value.hour / 12) * 12)) }, Modifier.weight(1f))
                Wheel(60, value.minute, { "%02d".format(it) }, { change(value.withMinute(it)) }, Modifier.weight(1f))
                if (!use24) Wheel(2, value.hour / 12, { if (it == 0) "AM" else "PM" }, { change(value.withHour(value.hour % 12 + it * 12)) }, Modifier.weight(1f))
            }
        }
    }
}

@Composable
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
private fun Wheel(count: Int, selected: Int, label: (Int) -> String, change: (Int) -> Unit, modifier: Modifier) {
    val state = rememberLazyListState(initialFirstVisibleItemIndex = selected)
    val latestChange by rememberUpdatedState(change)
    LaunchedEffect(state) {
        snapshotFlow { state.firstVisibleItemIndex }.collect { index ->
            latestChange(index.coerceIn(0, count - 1))
        }
    }
    val isolateScroll = remember { object : NestedScrollConnection {
        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset = available
        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity = available
    } }
    Box(modifier.height(108.dp).nestedScroll(isolateScroll)) {
        Box(Modifier.fillMaxWidth().height(36.dp).align(Alignment.Center).background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = .5f), RoundedCornerShape(6.dp)))
        LazyColumn(modifier = Modifier.fillMaxSize(), state = state, flingBehavior = rememberSnapFlingBehavior(state), contentPadding = PaddingValues(vertical = 36.dp)) {
            items(count) { index -> Box(Modifier.fillMaxWidth().height(36.dp), contentAlignment = Alignment.Center) {
                Text(label(index), maxLines = 1, softWrap = false, fontSize = if (selected == index) 17.sp else 13.sp, fontWeight = if (selected == index) FontWeight.SemiBold else FontWeight.Normal, color = if (selected == index) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
            } }
        }
    }
}
