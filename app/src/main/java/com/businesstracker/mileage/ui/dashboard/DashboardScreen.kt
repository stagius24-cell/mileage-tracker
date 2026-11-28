package com.businesstracker.mileage.ui.dashboard

import com.businesstracker.mileage.ui.components.IllustratedVehicleBackground
import com.businesstracker.mileage.ui.components.RoadHighwayIcon
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.KeyboardArrowDown

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BrightnessLow
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.GpsNotFixed
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.TextButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.foundation.lazy.LazyRow
import com.businesstracker.mileage.domain.model.TimeFilter
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.businesstracker.mileage.service.TrackingServiceState
import com.businesstracker.mileage.ui.components.AppFloatingBottomSheet
import com.businesstracker.mileage.ui.components.FilterTripsBottomSheet
import com.businesstracker.mileage.ui.components.SwipeableTripCard
import com.businesstracker.mileage.ui.theme.AmoledBlack
import com.businesstracker.mileage.ui.theme.HighAccuracyGreen
import com.businesstracker.mileage.ui.theme.SlateNeutral
import com.businesstracker.mileage.ui.theme.SpeedRed
import com.businesstracker.mileage.ui.theme.SucculentPrimary
import com.businesstracker.mileage.ui.theme.WeakGpsAmber
import java.time.LocalDate
import java.time.format.TextStyle as DateTextStyle
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
    onNavigateToReports: (() -> Unit)? = null,
    onNavigateToHistory: ((category: String, startDate: String, endDate: String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val serviceState by viewModel.serviceState.collectAsStateWithLifecycle()
    val savedVehicles by viewModel.savedVehicles.collectAsStateWithLifecycle()
    var showFilterSheet by remember { mutableStateOf(false) }
    var isAmoledDimmed by remember { mutableStateOf(false) }
    var showActiveVehiclePicker by remember { mutableStateOf(false) }
    var selectedIdleVehicleId by remember { mutableStateOf<String?>(null) }
    val selectedIdleVehicle = remember(savedVehicles, selectedIdleVehicleId) {
        savedVehicles.firstOrNull { it.id == selectedIdleVehicleId } ?: savedVehicles.firstOrNull()
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) MaterialTheme.colorScheme.background else Color(0xFFF3F6FA)),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Trackr-Style Header: "Dashboard" on left, compact Month/Year pill + Filter icon on right
            item {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Dashboard",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            val isLiveOrRecovery = serviceState.isTracking || serviceState.isRecoveryRequired

            if (isLiveOrRecovery) {
                item {
                    DriveTrackingTable(
                        serviceState = serviceState,
                        isAutoTrackingEnabled = state.isAutoTrackingEnabled,
                        fallbackVehicleName = selectedIdleVehicle?.name,
                        onStart = { viewModel.startManualTracking() },
                        onPause = { viewModel.pauseTracking() },
                        onResume = { viewModel.resumeTracking() },
                        onEnd = { viewModel.endTracking() },
                        onSelectVehicle = if (savedVehicles.isNotEmpty()) {
                            { showActiveVehiclePicker = true }
                        } else null
                    )
                }
            }

            item {
                val (startDate, endDate) = state.timeFilter.toDateRange(
                    customStartDate = state.customStartDate,
                    customEndDate = state.customEndDate
                )
                val periodLabel = when {
                    state.selectedMonths.size > 1 -> "${state.selectedMonths.size} months"
                    state.selectedMonths.size == 1 -> {
                        val m = state.selectedMonths.first()
                        try {
                            val d = LocalDate.parse("$m-01")
                            "${d.month.getDisplayName(DateTextStyle.FULL, Locale.getDefault())} ${d.year}"
                        } catch (_: Exception) {
                            m
                        }
                    }
                    state.timeFilter == TimeFilter.CUSTOM && state.selectedMonthName.isNotBlank() ->
                        "${state.selectedMonthName} ${state.selectedYear}"
                    state.timeFilter == TimeFilter.THIS_MONTH ->
                        "${state.selectedMonthName} ${state.selectedYear}"
                    else -> state.timeFilter.displayName
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Monthly mileage",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Surface(
                            onClick = { showFilterSheet = true },
                            shape = RoundedCornerShape(10.dp),
                            color = if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) MaterialTheme.colorScheme.surface else Color.White,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = periodLabel,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Select period",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                    MileageBreakdownCard(
                        summary = state.summary,
                        periodLabel = periodLabel,
                        onCategoryClick = if (onNavigateToHistory != null) {
                            { category -> onNavigateToHistory(category, startDate, endDate) }
                        } else null,
                        onDeductionClick = onNavigateToReports
                    )
                }
            }

            if (!isLiveOrRecovery) {
                item {
                    DriveTrackingTable(
                        serviceState = serviceState,
                        isAutoTrackingEnabled = state.isAutoTrackingEnabled,
                        fallbackVehicleName = selectedIdleVehicle?.name,
                        onStart = { viewModel.startManualTracking() },
                        onPause = { viewModel.pauseTracking() },
                        onResume = { viewModel.resumeTracking() },
                        onEnd = { viewModel.endTracking() },
                        onSelectVehicle = if (savedVehicles.isNotEmpty()) {
                            { showActiveVehiclePicker = true }
                        } else null
                    )
                }
            }

            // Section: Trips to Review (Hidden by default when 0 to review, only appears if actual drives exist)
            if (state.unreviewedTrips.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Trips to Review",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = state.unreviewedTrips.size.toString(),
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                items(state.unreviewedTrips, key = { it.id }) { trip ->
                    SwipeableTripCard(
                        trip = trip,
                        onClassifyBusiness = { id, entity, purpose ->
                            viewModel.classifyTripAsBusiness(id, entity, purpose)
                        },
                        onClassifyPersonal = { id ->
                            viewModel.classifyTripAsPersonal(id)
                        },
                        isProcessing = state.processingTripIds.contains(trip.id),
                        customPurposes = state.customPurposes,
                        onAddCustomPurpose = { purpose -> viewModel.addCustomPurpose(purpose) }
                    )
                }
            }

            if (state.isUndoAvailable && state.lastClassifiedTrip != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Drive classified as ${state.lastClassificationLabel ?: state.lastClassifiedTrip?.classification}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            TextButton(onClick = { viewModel.undoLastClassification() }) {
                                Icon(Icons.Default.Undo, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Undo")
                            }
                        }
                    }
                }
            }

        }

        // AMOLED Dim Screen Overlay (Double-tap to wake)
        AnimatedVisibility(
            visible = isAmoledDimmed,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AmoledBlack)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = { isAmoledDimmed = false }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = String.format(Locale.US, "%.2f", serviceState.distanceMiles),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 72.sp,
                            fontWeight = FontWeight.Black
                        ),
                        color = Color.White.copy(alpha = 0.35f)
                    )
                    Text(
                        text = "MILES",
                        style = MaterialTheme.typography.titleMedium,
                        letterSpacing = 2.sp,
                        color = Color.White.copy(alpha = 0.25f)
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                    Text(
                        text = "Double-tap to wake screen",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.2f)
                    )
                }
            }
        }
    }

    if (showFilterSheet) {
        var pendingTimeFilter by remember {
            mutableStateOf(
                state.timeFilter.takeIf { it == TimeFilter.TODAY || it == TimeFilter.THIS_WEEK }
            )
        }
        FilterTripsBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            title = "Filter dashboard",
            initialSelectedMonths = state.selectedMonths,
            availableYears = state.availableMonths.mapNotNull { it.take(4).toIntOrNull() }.distinct(),
            showVehicleFilter = false,
            showTripTypeFilter = false,
            showMissingPurposeToggle = false,
            showQuickTimePresets = true,
            initialTimeFilter = pendingTimeFilter,
            onApplyTimeFilter = { tf -> pendingTimeFilter = tf },
            onApplyFilters = { months, _, _, _ ->
                viewModel.applyDashboardFilters(months, pendingTimeFilter)
            }
        )
    }

    if (showActiveVehiclePicker) {
        AppFloatingBottomSheet(
            onDismissRequest = { showActiveVehiclePicker = false },
            title = "Select Trip Vehicle",
            onClose = { showActiveVehiclePicker = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                savedVehicles.forEach { vehicle ->
                    val selected = serviceState.vehicleId == vehicle.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selected) SucculentPrimary.copy(alpha = 0.12f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            )
                            .clickable {
                                selectedIdleVehicleId = vehicle.id
                                viewModel.selectActiveTripVehicle(vehicle.id)
                                showActiveVehiclePicker = false
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = vehicle.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = vehicle.bluetoothDeviceName?.let { "Bluetooth · $it" } ?: "Saved vehicle",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (selected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Selected vehicle",
                                tint = SucculentPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (serviceState.vehicleId == null) SucculentPrimary.copy(alpha = 0.12f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        )
                        .clickable {
                            viewModel.selectActiveTripVehicle(null)
                            showActiveVehiclePicker = false
                        }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Unknown vehicle",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (serviceState.vehicleId == null) FontWeight.SemiBold else FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    if (serviceState.vehicleId == null) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Selected Unknown vehicle",
                            tint = SucculentPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DriveTrackingTable(
    serviceState: TrackingServiceState,
    isAutoTrackingEnabled: Boolean,
    fallbackVehicleName: String? = null,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onEnd: () -> Unit,
    onSelectVehicle: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val cardColor = if (isDark) MaterialTheme.colorScheme.surface else Color.White
    val dividerColor = if (isDark) MaterialTheme.colorScheme.outlineVariant else Color(0xFFE2E8F0)
    val mutedColor = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFF64748B)
    val isActiveOrRecovery = serviceState.isTracking || serviceState.isRecoveryRequired

    val formattedDuration = remember(serviceState.durationMillis) {
        val hours = TimeUnit.MILLISECONDS.toHours(serviceState.durationMillis)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(serviceState.durationMillis) % 60
        val seconds = TimeUnit.MILLISECONDS.toSeconds(serviceState.durationMillis) % 60
        if (hours > 0) {
            String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        border = BorderStroke(1.dp, dividerColor.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        if (!isActiveOrRecovery) {
            // Compact Ready to Drive Card when idle
            val displayVehicleName = serviceState.vehicleName ?: fallbackVehicleName ?: "Select vehicle"
            val vehicleDrawable = when {
                displayVehicleName.contains("Model 3", ignoreCase = true) -> com.businesstracker.mileage.R.drawable.vehicle_tesla_model_3
                displayVehicleName.contains("Model Y", ignoreCase = true) -> com.businesstracker.mileage.R.drawable.vehicle_tesla_model_y
                else -> null
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        onClick = { onSelectVehicle?.invoke() },
                        enabled = onSelectVehicle != null,
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        color = if (vehicleDrawable != null) Color.White else SucculentPrimary.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, dividerColor)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (vehicleDrawable != null) {
                                androidx.compose.foundation.Image(
                                    painter = androidx.compose.ui.res.painterResource(id = vehicleDrawable),
                                    contentDescription = "Vehicle: $displayVehicleName",
                                    contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(3.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.DirectionsCar,
                                    contentDescription = null,
                                    tint = SucculentPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier
                            .weight(1f)
                            .then(if (onSelectVehicle != null) Modifier.clickable(onClick = onSelectVehicle) else Modifier)
                    ) {
                        Text(
                            text = "Ready to drive",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = displayVehicleName,
                                fontSize = 12.sp,
                                color = mutedColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (onSelectVehicle != null) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Select vehicle",
                                    tint = mutedColor,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = onStart,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SucculentPrimary,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Start trip",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                HorizontalDivider(color = dividerColor.copy(alpha = 0.7f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(
                                    if (isAutoTrackingEnabled) SucculentPrimary else mutedColor,
                                    CircleShape
                                )
                        )
                        Text(
                            text = if (isAutoTrackingEnabled) "Auto-tracking on" else "Auto-tracking off",
                            fontSize = 12.sp,
                            color = if (isAutoTrackingEnabled) SucculentPrimary else mutedColor,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bluetooth,
                            contentDescription = null,
                            tint = mutedColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Auto-stop enabled",
                            fontSize = 12.sp,
                            color = mutedColor
                        )
                    }
                }
            }
        } else {
            val vehicleName = serviceState.vehicleName ?: "Unknown vehicle"
            val accuracy = serviceState.lastWaypoint?.accuracy
            val (gpsLabel, gpsColor) = when {
                accuracy == null || !accuracy.isFinite() || accuracy < 0f -> "No GPS fix" to mutedColor
                accuracy <= 20f -> "GPS strong" to if (isDark) HighAccuracyGreen else Color(0xFF146B46)
                else -> "GPS weak" to if (isDark) WeakGpsAmber else Color(0xFF925300)
            }
            val endColor = if (isDark) MaterialTheme.colorScheme.error else Color(0xFFB42328)
            Column(Modifier.fillMaxWidth()) {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val speed = String.format(Locale.US, "%.0f", serviceState.currentSpeedMph)
                    val mileage = String.format(Locale.US, "%.2f", serviceState.distanceMiles)
                    val metricStyle = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 19.sp, fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"
                    )
                    val metricLabelStyle = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.sp, fontWeight = FontWeight.Medium
                    )
                    val unitStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 19.sp, fontWeight = FontWeight.Medium)
                    val speedUnitStyle = metricStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    val mileageStyle = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 42.sp, lineHeight = 45.sp, fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"
                    )
                    val gpsStyle = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                    val measurer = rememberTextMeasurer()
                    val density = LocalDensity.current
                    fun textWidth(text: String, style: TextStyle) = with(density) {
                        measurer.measure(text, style, softWrap = false).size.width.toDp()
                    }
                    val durationWidth = 27.dp + maxOf(
                        textWidth("Duration", metricLabelStyle),
                        textWidth("88:88", metricStyle),
                        textWidth(formattedDuration, metricStyle)
                    )
                    val speedWidth = 27.dp + maxOf(
                        textWidth("Live speed", metricLabelStyle),
                        textWidth("888", metricStyle) + 3.dp + textWidth("mph", speedUnitStyle),
                        textWidth(speed, metricStyle) + 3.dp + textWidth("mph", speedUnitStyle)
                    )
                    val gpsWidth = 24.dp + listOf("GPS strong", "GPS weak", "No GPS fix").maxOf { textWidth(it, gpsStyle) }
                    val metricsWidth = durationWidth + speedWidth + 17.dp
                    val availableWidth = maxWidth - 28.dp
                    val gpsNeedsOwnRow = metricsWidth + gpsWidth + 8.dp > availableWidth
                    val stackMetrics = metricsWidth > availableWidth
                    val mileageWidth = (47.dp + textWidth(mileage, mileageStyle) + textWidth("mi", unitStyle))
                        .coerceAtMost((availableWidth - 48.dp).coerceAtLeast(1.dp))
                    val metricRightEdge = if (stackMetrics) maxOf(durationWidth, speedWidth) else metricsWidth
                    val clearWidth = 24.dp + maxOf(mileageWidth, metricRightEdge.coerceAtMost(availableWidth))

                    Box {
                        IllustratedVehicleBackground(
                            vehicleName = vehicleName,
                            surface = cardColor,
                            clearWidth = clearWidth,
                            clearBottomInset = 36.dp,
                            modifier = Modifier.matchParentSize(),
                            fadeBottom = true
                        )
                        Column(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 14.dp)) {
                            val accent = if (isDark) HighAccuracyGreen else Color(0xFF168354)
                            val durationMetric: @Composable () -> Unit = {
                                ActiveDriveMetric(
                                    Icons.Outlined.Schedule, "Duration", formattedDuration,
                                    metricStyle, metricLabelStyle, accent, mutedColor,
                                    modifier = Modifier.width(durationWidth)
                                )
                            }
                            val speedMetric: @Composable () -> Unit = {
                                ActiveDriveMetric(
                                    Icons.Outlined.Speed, "Live speed", speed,
                                    metricStyle, metricLabelStyle, accent, mutedColor,
                                    modifier = Modifier.width(speedWidth),
                                    unit = "mph", unitStyle = speedUnitStyle
                                )
                            }
                            if (gpsNeedsOwnRow) {
                                Spacer(Modifier.height(with(density) {
                                    measurer.measure(gpsLabel, gpsStyle).size.height.toDp()
                                } + 14.dp))
                            }
                            if (stackMetrics) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    durationMetric()
                                    speedMetric()
                                }
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    durationMetric()
                                    Box(Modifier.height(30.dp).width(1.dp).background(dividerColor))
                                    speedMetric()
                                }
                            }

                            Spacer(Modifier.height(18.dp))
                            Row(
                                Modifier.fillMaxWidth().heightIn(min = 99.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(Modifier.width(mileageWidth)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RoadHighwayIcon(
                                            modifier = Modifier.size(32.dp),
                                            tint = if (isDark) mutedColor else Color(0xFF52677F)
                                        )
                                        Spacer(Modifier.width(9.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(mileage, modifier = Modifier.alignByBaseline().weight(1f, fill = false),
                                                style = mileageStyle)
                                            Text("mi", modifier = Modifier.alignByBaseline(), style = unitStyle, color = mutedColor)
                                        }
                                    }
                                    Text("Live mileage", modifier = Modifier.padding(start = 41.dp), fontSize = 13.sp, color = mutedColor)
                                    val driveStatus = when {
                                        serviceState.isRecoveryRequired -> "Drive interrupted"
                                        serviceState.isPaused -> "Drive paused"
                                        serviceState.isCandidate -> "Checking for driving"
                                        else -> null
                                    }
                                    if (driveStatus != null) {
                                        Text(driveStatus, modifier = Modifier.padding(start = 41.dp), fontSize = 11.sp, color = mutedColor)
                                    }
                                }
                                if (onSelectVehicle != null) {
                                    Box(
                                        Modifier.weight(1f).height(99.dp)
                                            .semantics { contentDescription = "Vehicle: $vehicleName" }
                                            .clickable(role = Role.Button, onClickLabel = "Select vehicle", onClick = onSelectVehicle)
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                        }
                        Row(
                            modifier = Modifier.align(Alignment.TopEnd).padding(top = 14.dp, end = 14.dp)
                                .clip(CircleShape)
                                .background(cardColor.copy(alpha = 0.93f))
                                .background(gpsColor.copy(alpha = 0.11f))
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(gpsColor))
                            Text(gpsLabel, style = gpsStyle, color = gpsColor)
                        }
                    }
                }
                Column(
                    Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = dividerColor.copy(alpha = 0.8f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { if (serviceState.isPaused) onResume() else onPause() },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, dividerColor),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Icon(
                                imageVector = if (serviceState.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (serviceState.isPaused) "Resume" else "Pause",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Button(
                            onClick = onEnd,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDark) SpeedRed.copy(alpha = 0.18f) else Color(0xFFFDECEC),
                                contentColor = endColor
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = endColor
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "End trip",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = endColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveDriveMetric(
    icon: ImageVector,
    label: String,
    value: String,
    valueStyle: TextStyle,
    labelStyle: TextStyle,
    accent: Color,
    muted: Color,
    modifier: Modifier = Modifier,
    unit: String? = null,
    unitStyle: TextStyle = valueStyle
) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        Column {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(value, modifier = Modifier.alignByBaseline().weight(1f, fill = false), style = valueStyle)
                if (unit != null) {
                    Text(unit, modifier = Modifier.alignByBaseline(), style = unitStyle, color = muted)
                }
            }
            Text(label, style = labelStyle, color = muted)
        }
    }
}

@Composable
private fun TableMetricCell(
    label: String,
    value: String,
    subValue: String? = null,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                letterSpacing = 1.sp,
                fontWeight = FontWeight.Bold
            ),
            color = SlateNeutral
        )
        if (!subValue.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subValue,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = SlateNeutral.copy(alpha = 0.7f)
            )
        }
    }
}
