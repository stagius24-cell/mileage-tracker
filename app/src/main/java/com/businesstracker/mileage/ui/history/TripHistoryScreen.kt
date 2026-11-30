package com.businesstracker.mileage.ui.history
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.animation.expandVertically
import androidx.compose.animation.AnimatedVisibility

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.luminance
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.businesstracker.mileage.data.local.entity.TripEntity
import com.businesstracker.mileage.domain.model.BusinessEntity
import com.businesstracker.mileage.domain.model.SortOrder
import com.businesstracker.mileage.domain.model.TripClassification
import com.businesstracker.mileage.domain.model.TripPurpose
import com.businesstracker.mileage.ui.components.AppConfirmationDialog
import com.businesstracker.mileage.ui.components.AppFloatingBottomSheet
import com.businesstracker.mileage.ui.components.FilterTripsBottomSheet
import com.businesstracker.mileage.ui.theme.SlateNeutral
import com.businesstracker.mileage.ui.theme.SpeedRed
import com.businesstracker.mileage.ui.theme.SucculentPrimary
import java.text.SimpleDateFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Date
import java.util.Locale

private data class HistoryFilterOption(val value: String, val label: String)

@Composable
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
fun TripHistoryScreen(
    viewModel: TripHistoryViewModel = hiltViewModel(),
    initialMonthIso: String = "",
    initialCategory: String = "",
    initialStartDate: String = "",
    initialEndDate: String = "",
    initialSelectedTripId: String = "",
    initialOpenConfirmation: Boolean = false,
    onBackToReports: (() -> Unit)? = null,
    onNavigateToSavedLocations: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showManualTrip by remember { mutableStateOf(false) }
    if (showManualTrip) ManualTripDialog(
        savedLocations = state.savedLocations,
        onDismiss = { showManualTrip = false },
        onSave = { date, start, end, origin, destination, route, done ->
            viewModel.addManualTrip(date, start, end, origin, destination, route, done)
        }
    )

    var longPressedTripForOptions by remember { mutableStateOf<TripEntity?>(null) }
    var tripForCategoryEdit by remember { mutableStateOf<TripEntity?>(null) }
    var tripForDeleteConfirm by remember { mutableStateOf<TripEntity?>(null) }

    LaunchedEffect(initialSelectedTripId) {
        if (initialSelectedTripId.isNotBlank()) {
            viewModel.selectTripById(initialSelectedTripId, initialOpenConfirmation)
        }
    }

    LaunchedEffect(state.recentlyDeletedTrip) {
        val deleted = state.recentlyDeletedTrip
        if (deleted != null && state.restoreFailedTrip == null) {
            val result = snackbarHostState.showSnackbar(
                message = "Trip deleted",
                actionLabel = "Undo",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoDeleteTrip()
            } else {
                viewModel.dismissRecentlyDeletedTrip(deleted.id)
            }
        }
    }

    LaunchedEffect(state.restoreFailedTrip) {
        val failed = state.restoreFailedTrip
        if (failed != null) {
            val result = snackbarHostState.showSnackbar(
                message = "Unable to restore trip. Please try again.",
                actionLabel = "Retry",
                duration = SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoDeleteTrip()
            } else {
                viewModel.clearRestoreFailure()
            }
        }
    }

    LaunchedEffect(state.actionErrorMessage) {
        val errorMsg = state.actionErrorMessage
        if (errorMsg != null && state.restoreFailedTrip == null) {
            snackbarHostState.showSnackbar(
                message = errorMsg,
                duration = SnackbarDuration.Short
            )
            viewModel.clearActionErrorMessage()
        }
    }

    LaunchedEffect(initialMonthIso, initialCategory, initialStartDate, initialEndDate) {
        if (initialCategory.isNotBlank() || initialStartDate.isNotBlank() || initialEndDate.isNotBlank() || initialMonthIso.isNotBlank()) {
            if (initialCategory.isNotBlank()) {
                viewModel.setClassificationFilter(initialCategory)
            } else {
                viewModel.setClassificationFilter("ALL")
            }
            if (initialStartDate.isNotBlank() || initialEndDate.isNotBlank()) {
                viewModel.setDateRange(initialStartDate, initialEndDate)
            } else if (initialMonthIso.matches(Regex("\\d{4}-\\d{2}"))) {
                val month = YearMonth.parse(initialMonthIso)
                viewModel.setDateRange(month.atDay(1).toString(), month.atEndOfMonth().toString())
            } else {
                viewModel.setDateRange("", "")
            }
        } else {
            viewModel.clearAllFilters()
        }
    }

    if (state.selectedTripForDetails != null) {
        val selectedTrip = state.selectedTripForDetails!!
        val currentTripIndex = state.trips.indexOfFirst { it.id == selectedTrip.id }
        val onPreviousTrip: (() -> Unit)? = if (currentTripIndex > 0) {
            { viewModel.selectTripForDetails(state.trips[currentTripIndex - 1]) }
        } else null
        val onNextTrip: (() -> Unit)? = if (currentTripIndex >= 0 && currentTripIndex < state.trips.size - 1) {
            { viewModel.selectTripForDetails(state.trips[currentTripIndex + 1]) }
        } else null

        TripDetailScreen(
            trip = selectedTrip,
            onBack = { viewModel.selectTripForDetails(null) },
            onPreviousTrip = onPreviousTrip,
            onNextTrip = onNextTrip,
            onSaveTrip = { id, classification, entity, purpose, notes, onError, onSuccess ->
                viewModel.updateTripDetails(id, classification, entity, purpose, notes, onError, onSuccess)
            },
            onDeleteTrip = { id -> viewModel.deleteTrip(id) },
            onVehicleSelected = { id, vehicleId -> viewModel.updateTripVehicle(id, vehicleId) },
            customPurposes = state.customPurposes,
            smartNames = state.smartNamesMap[selectedTrip.id],
            onSaveLocation = { name, lat, lng, address, radius, icon, pref, entity, onSuccess, onError ->
                viewModel.saveLocationFromTrip(name, lat, lng, address, radius, icon, pref, entity,
                    onSuccess = onSuccess, onError = onError)
            },
            onNavigateToSavedLocations = { locationId ->
                viewModel.selectTripForDetails(null)
                onNavigateToSavedLocations?.invoke(locationId)
            },
            onConfirmSmartSuggestion = viewModel::confirmSmartSuggestion,
            onDismissSmartSuggestion = viewModel::dismissSmartSuggestion
        )
        return
    }

    if (state.selectedTripForConfirmationSheet != null) {
        val sheetTrip = state.selectedTripForConfirmationSheet!!
        com.businesstracker.mileage.ui.smart.SmartClassificationConfirmationSheet(
            tripId = sheetTrip.id,
            startAddress = sheetTrip.startAddress,
            endAddress = sheetTrip.endAddress,
            suggestedCategory = sheetTrip.suggestedClassification ?: "BUSINESS",
            confirmedCount = 5,
            suggestedEntity = sheetTrip.businessEntity.takeIf { sheetTrip.suggestedClassification == "BUSINESS" },
            suggestedPurpose = sheetTrip.purpose.takeIf { sheetTrip.suggestedClassification == "BUSINESS" },
            onConfirm = { cat, ent, pur ->
                viewModel.confirmSmartSuggestion(sheetTrip.id, cat, ent, pur)
                viewModel.dismissConfirmationSheet()
            },
            onChooseOpposite = { opp ->
                val isBiz = opp.equals("BUSINESS", ignoreCase = true)
                viewModel.updateTripDetails(
                    sheetTrip.id,
                    opp,
                    if (isBiz) BusinessEntity.MY_SUCCULENT_CORNER.displayName else BusinessEntity.PERSONAL.displayName,
                    if (isBiz) TripPurpose.NURSERY_PICKUP else "Personal Drive",
                    sheetTrip.notes
                )
                viewModel.dismissConfirmationSheet()
            },
            onDismiss = {
                viewModel.dismissConfirmationSheet()
            }
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        val pageBg = if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) {
            MaterialTheme.colorScheme.background
        } else {
            Color(0xFFEFF3F9)
        }

        val listState = rememberLazyListState()

        var titleHeightPx by remember { mutableFloatStateOf(0f) }
        var titleOffsetPx by remember { mutableFloatStateOf(0f) }
        val density = LocalDensity.current

        val nestedScrollConnection = remember {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    val delta = available.y
                    // When scrolling down (delta < 0, finger dragging up):
                    // First scroll title away until titleOffsetPx reaches -titleHeightPx
                    if (delta < 0 && titleHeightPx > 0f && titleOffsetPx > -titleHeightPx) {
                        val newOffset = (titleOffsetPx + delta).coerceIn(-titleHeightPx, 0f)
                        val consumedY = newOffset - titleOffsetPx
                        titleOffsetPx = newOffset
                        return Offset(0f, consumedY)
                    }
                    return Offset.Zero
                }

                override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                    val delta = available.y
                    // When scrolling up (delta > 0, finger dragging down) and LazyColumn has reached the top:
                    if (delta > 0 && titleHeightPx > 0f && titleOffsetPx < 0f) {
                        val newOffset = (titleOffsetPx + delta).coerceIn(-titleHeightPx, 0f)
                        val consumedY = newOffset - titleOffsetPx
                        titleOffsetPx = newOffset
                        return Offset(0f, consumedY)
                    }
                    return Offset.Zero
                }
            }
        }

        LaunchedEffect(state.searchQuery, state.selectedClassificationFilter, state.startDateFilter, state.endDateFilter, state.sortOrder) {
            listState.scrollToItem(0)
            titleOffsetPx = 0f
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(pageBg)
                .nestedScroll(nestedScrollConnection)
        ) {
            if (state.trips.isEmpty()) {
                HistoryControls(
                    state = state,
                    onSearchChange = viewModel::setSearchQuery,
                    onSortChange = viewModel::setSortOrder,
                    onClassificationChange = viewModel::setClassificationFilter,
                    onVehicleChange = viewModel::setVehicleFilter,
                    onEntityChange = viewModel::setBusinessEntityFilter,
                    onSyncChange = viewModel::setSyncStatusFilter,
                    onClearDateFilter = { viewModel.setDateRange("", "") },
                    onDateRangeChange = viewModel::setDateRange,
                    onApplyFilters = viewModel::applyFilters,
                    onMonthChange = { month ->
                        if (month.isBlank()) viewModel.setDateRange("", "")
                        else {
                            val selected = YearMonth.parse(month)
                            viewModel.setDateRange(selected.atDay(1).toString(), selected.atEndOfMonth().toString())
                        }
                    },
                    onBackToReports = onBackToReports,
                    onAddTrip = { showManualTrip = true },
                    showTitle = true,
                    modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 4.dp)
                )
                EmptyHistory(
                    state = state,
                    onClearSearch = { viewModel.setSearchQuery("") },
                    onClearFilters = { viewModel.clearAllFilters() }
                )
            } else {
                val dateSections = remember(state.trips) {
                    groupTripsByDisplayedDate(state.trips)
                }

                // Top container: Trip History title is placed on top of search bar, collapsible
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(pageBg)
                ) {
                    // Collapsible Trip History Title: scrolls off-screen when scrolling down
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clipToBounds()
                            .then(
                                if (titleHeightPx > 0f) {
                                    val currentHeightDp = with(density) {
                                        ((titleHeightPx + titleOffsetPx).coerceAtLeast(0f)).toDp()
                                    }
                                    Modifier.height(currentHeightDp)
                                } else {
                                    Modifier.wrapContentHeight()
                                }
                            )
                    ) {
                        HistoryTitle(
                            onBackToReports = onBackToReports,
                            onAddTrip = { showManualTrip = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned { coordinates ->
                                    if (titleOffsetPx == 0f && coordinates.size.height > 0) {
                                        titleHeightPx = coordinates.size.height.toFloat()
                                    }
                                }
                                .offset { IntOffset(x = 0, y = titleOffsetPx.roundToInt()) }
                                .padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 4.dp)
                        )
                    }

                    // Pinned Search Bar and Controls: remains pinned at the top while scrolling
                    HistoryControls(
                        state = state,
                        onSearchChange = viewModel::setSearchQuery,
                        onSortChange = viewModel::setSortOrder,
                        onClassificationChange = viewModel::setClassificationFilter,
                        onVehicleChange = viewModel::setVehicleFilter,
                        onEntityChange = viewModel::setBusinessEntityFilter,
                        onSyncChange = viewModel::setSyncStatusFilter,
                        onClearDateFilter = { viewModel.setDateRange("", "") },
                        onDateRangeChange = viewModel::setDateRange,
                        onApplyFilters = viewModel::applyFilters,
                        onMonthChange = { month ->
                            if (month.isBlank()) viewModel.setDateRange("", "")
                            else {
                                val selected = YearMonth.parse(month)
                                viewModel.setDateRange(selected.atDay(1).toString(), selected.atEndOfMonth().toString())
                            }
                        },
                        onBackToReports = onBackToReports,
                        onAddTrip = { showManualTrip = true },
                        showTitle = false,
                        modifier = Modifier.padding(start = 16.dp, top = 0.dp, end = 16.dp, bottom = 2.dp)
                    )
                }

                // Scrolling List: Date headers are sticky directly beneath the pinned search bar
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(7.5.dp)
                ) {
                    dateSections.forEach { group ->
                        stickyHeader(key = "date-header-${group.date}-${group.firstTripId}") {
                            DateSectionHeader(
                                group = group,
                                backgroundColor = pageBg
                            )
                        }
                        item(key = "day-card-${group.date}-${group.firstTripId}") {
                            val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
                            val cardBg = if (isDark) MaterialTheme.colorScheme.surface else Color.White
                            val borderCol = if (isDark) MaterialTheme.colorScheme.outlineVariant else Color(0xFFE8ECEF)
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                shape = RoundedCornerShape(16.dp),
                                color = cardBg,
                                border = BorderStroke(1.dp, borderCol)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    group.trips.forEachIndexed { index, trip ->
                                        CompactTripReceiptRow(
                                            trip = trip,
                                            smartNames = state.smartNamesMap[trip.id],
                                            onClick = { viewModel.selectTripForDetails(trip) },
                                            onLongClick = { longPressedTripForOptions = trip }
                                        )
                                        if (index < group.trips.lastIndex) {
                                            androidx.compose.material3.HorizontalDivider(
                                                color = borderCol.copy(alpha = 0.7f),
                                                modifier = Modifier.padding(horizontal = 12.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        )
    }

    // Long-Press Trip Actions: "Trip options" floating bottom sheet
    if (longPressedTripForOptions != null) {
        val trip = longPressedTripForOptions!!
        AppFloatingBottomSheet(
            onDismissRequest = { longPressedTripForOptions = null },
            title = "Trip options",
            onClose = { longPressedTripForOptions = null }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Edit category action
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .clickable {
                            val target = trip
                            longPressedTripForOptions = null
                            tripForCategoryEdit = target
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = SucculentPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = "Edit category",
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Delete trip action
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SpeedRed.copy(alpha = 0.08f))
                        .clickable {
                            val target = trip
                            longPressedTripForOptions = null
                            tripForDeleteConfirm = target
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = null,
                        tint = SpeedRed,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = "Delete trip",
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.Medium),
                        color = SpeedRed
                    )
                }

                Spacer(Modifier.height(8.dp))
            }
        }
    }

    // Category Selection Bottom Sheet
    if (tripForCategoryEdit != null) {
        val trip = tripForCategoryEdit!!
        val currentCategory = trip.classification
        AppFloatingBottomSheet(
            onDismissRequest = { tripForCategoryEdit = null },
            title = "Edit category",
            onClose = { tripForCategoryEdit = null }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val categories = listOf(
                    TripClassification.BUSINESS.value to "Business",
                    TripClassification.PERSONAL.value to "Personal"
                )

                categories.forEach { (catValue, catLabel) ->
                    val isSelected = currentCategory.equals(catValue, ignoreCase = true)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) SucculentPrimary.copy(alpha = 0.12f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            )
                            .clickable {
                                val isBiz = catValue == TripClassification.BUSINESS.value
                                val targetEntity = if (isBiz) {
                                    if (trip.businessEntity.isNotBlank() && trip.businessEntity != BusinessEntity.PERSONAL.displayName) {
                                        trip.businessEntity
                                    } else {
                                        BusinessEntity.MY_SUCCULENT_CORNER.displayName
                                    }
                                } else {
                                    BusinessEntity.PERSONAL.displayName
                                }
                                val targetPurpose = if (isBiz) {
                                    if (trip.purpose.isNotBlank() && trip.purpose != "Personal" && trip.purpose != "Personal Drive") {
                                        trip.purpose
                                    } else {
                                        TripPurpose.NURSERY_PICKUP
                                    }
                                } else {
                                    "Personal Drive"
                                }

                                viewModel.updateTripDetails(
                                    tripId = trip.id,
                                    classification = catValue,
                                    businessEntity = targetEntity,
                                    purpose = targetPurpose,
                                    notes = trip.notes
                                )
                                tripForCategoryEdit = null
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = catLabel,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 16.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) SucculentPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = SucculentPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
            }
        }
    }

    // Delete Confirmation Dialog
    if (tripForDeleteConfirm != null) {
        val trip = tripForDeleteConfirm!!
        AppConfirmationDialog(
            onDismissRequest = { tripForDeleteConfirm = null },
            title = "Delete this trip?",
            message = "This action cannot be undone. This removes the trip and its route learning from your history.",
            confirmLabel = "Delete",
            dismissLabel = "Cancel",
            onConfirm = {
                viewModel.deleteTrip(trip.id)
                tripForDeleteConfirm = null
            },
            onDismiss = { tripForDeleteConfirm = null },
            isDestructive = true
        )
    }
}

@Composable
private fun HistoryControls(
    state: TripHistoryUiState,
    onSearchChange: (String) -> Unit,
    onSortChange: (SortOrder) -> Unit,
    onClassificationChange: (String) -> Unit,
    onVehicleChange: (String) -> Unit,
    onEntityChange: (String) -> Unit,
    onSyncChange: (String) -> Unit,
    onClearDateFilter: () -> Unit,
    onDateRangeChange: (String, String) -> Unit,
    onMonthChange: (String) -> Unit,
    onApplyFilters: (Set<String>, Set<String>, Set<String>, Boolean) -> Unit,
    onBackToReports: (() -> Unit)?,
    onAddTrip: () -> Unit,
    showTitle: Boolean,
    modifier: Modifier = Modifier
) {
    val activeFilterCount = (if (state.selectedMonths.isNotEmpty() || state.startDateFilter.isNotBlank() || state.endDateFilter.isNotBlank()) 1 else 0) +
        (if (state.selectedVehicles.isNotEmpty() || state.selectedVehicleFilter != "ALL") 1 else 0) +
        (if (state.selectedTripTypes.isNotEmpty() || state.selectedClassificationFilter != "ALL") 1 else 0) +
        (if (state.onlyMissingPurpose) 1 else 0)
    val hasActiveFilter = activeFilterCount > 0

    var showFilterSheet by remember { mutableStateOf(false) }
    var openPicker by remember { mutableStateOf<String?>(null) }
    var choseAllMonths by remember { mutableStateOf(false) }
    var choseAllCategories by remember { mutableStateOf(false) }
    var choseAllVehicles by remember { mutableStateOf(false) }

    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (showTitle) HistoryTitle(onBackToReports, onAddTrip = onAddTrip)

        // Search Bar (Always Visible) & Clean Lucide-Style Outline Filter Toggle Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Search Bar: White background with softly rounded corners, subtle border
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
                shape = RoundedCornerShape(22.dp),
                color = if (dark) MaterialTheme.colorScheme.surface else Color.White,
                border = BorderStroke(1.dp, if (dark) MaterialTheme.colorScheme.outline.copy(alpha = 0.25f) else Color(0xFFE2E8F0)),
                shadowElevation = if (dark) 0.dp else 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp),
                        tint = if (dark) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFF94A3B8)
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (state.searchQuery.isEmpty()) {
                            Text(
                                text = "Search trips",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                                color = if (dark) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f) else Color(0xFF94A3B8),
                                maxLines = 1
                            )
                        }
                        BasicTextField(
                            value = state.searchQuery,
                            onValueChange = onSearchChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 14.sp,
                                color = if (dark) MaterialTheme.colorScheme.onSurface else Color(0xFF1E293B)
                            ),
                            cursorBrush = SolidColor(SucculentPrimary),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (state.searchQuery.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .clickable { onSearchChange("") },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Clear search",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Filter Toggle Button:
            // No background color, no colored square, no outline border button.
            // Simple outline funnel/filter icon with >= 48dp invisible touch target.
            // Muted gray default, subtle green when active or expanded, optional tiny green dot indicator.
            val filterIconTint = if (hasActiveFilter || showFilterSheet) SucculentPrimary else (if (dark) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFF94A3B8))
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable { showFilterSheet = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = "Filter trips",
                    tint = filterIconTint,
                    modifier = Modifier.size(24.dp)
                )
                if (activeFilterCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 6.dp, end = 6.dp)
                            .size(16.dp)
                            .background(SucculentPrimary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = activeFilterCount.toString(),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (showFilterSheet) {
            val availableYears = remember(state.availableMonths) {
                state.availableMonths.mapNotNull { it.take(4).toIntOrNull() }.distinct().sortedDescending()
            }
            val initialMonths = remember(state.selectedMonths, state.startDateFilter) {
                if (state.selectedMonths.isNotEmpty()) {
                    state.selectedMonths
                } else if (state.startDateFilter.length >= 7) {
                    setOf(state.startDateFilter.take(7))
                } else {
                    emptySet()
                }
            }
            val initialVehicles = remember(state.selectedVehicles, state.selectedVehicleFilter) {
                if (state.selectedVehicles.isNotEmpty()) {
                    state.selectedVehicles
                } else if (state.selectedVehicleFilter != "ALL") {
                    setOf(state.selectedVehicleFilter)
                } else {
                    emptySet()
                }
            }
            val initialTripTypes = remember(state.selectedTripTypes, state.selectedClassificationFilter) {
                if (state.selectedTripTypes.isNotEmpty()) {
                    state.selectedTripTypes
                } else if (state.selectedClassificationFilter != "ALL") {
                    setOf(state.selectedClassificationFilter)
                } else {
                    emptySet()
                }
            }
            FilterTripsBottomSheet(
                onDismissRequest = { showFilterSheet = false },
                initialSelectedMonths = initialMonths,
                availableYears = availableYears,
                vehicles = state.vehicles,
                initialSelectedVehicles = initialVehicles,
                initialSelectedTripTypes = initialTripTypes,
                initialOnlyMissingPurpose = state.onlyMissingPurpose,
                onApplyFilters = { months, vehicles, tripTypes, onlyMissingPurpose ->
                    onApplyFilters(months, vehicles, tripTypes, onlyMissingPurpose)
                }
            )
        }

        // Mobile-optimized swipeable bottom sheet for filters
        if (openPicker != null) {
            val picker = openPicker!!
            val todayStr = LocalDate.now().toString()
            val mondayStr = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toString()
            val sundayStr = LocalDate.now().with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY)).toString()
            val monthStart = LocalDate.now().withDayOfMonth(1).toString()
            val monthEnd = LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth()).toString()

            val options: List<Pair<String, String>> = when (picker) {
                "Dates" -> listOf(
                    "All dates" to "ALL",
                    "Today" to "TODAY",
                    "This Week" to "THIS_WEEK",
                    "This Month" to "THIS_MONTH"
                ) + state.availableMonths.map { formatMonthFilter("$it-01") to it }
                "Category" -> listOf(
                    "All" to "ALL",
                    "Business" to "BUSINESS",
                    "Personal" to "PERSONAL"
                )
                "Vehicle" -> {
                    val list = mutableListOf<Pair<String, String>>()
                    list.add("All vehicles" to "ALL")
                    state.vehicles.forEach { v ->
                        list.add(v.name to v.id)
                    }
                    list.add("Unknown vehicle" to "UNKNOWN")
                    list
                }
                else -> listOf(
                    "Newest first" to SortOrder.NEWEST_FIRST.name,
                    "Oldest first" to SortOrder.OLDEST_FIRST.name,
                    "High to low" to SortOrder.HIGHEST_MILEAGE.name,
                    "Low to high" to SortOrder.LOWEST_MILEAGE.name,
                    "Most money" to SortOrder.MOST_MONEY.name,
                    "Least money" to SortOrder.LEAST_MONEY.name
                )
            }

            val sheetTitle = when (picker) {
                "Dates" -> "Filter by date"
                "Category" -> "Filter by category"
                "Vehicle" -> "Filter by vehicle"
                else -> "Sort trips"
            }

            AppFloatingBottomSheet(
                onDismissRequest = { openPicker = null },
                title = sheetTitle,
                onClose = { openPicker = null }
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                ) {
                    items(options.size) { index ->
                        val (label, value) = options[index]
                        val selected = when (picker) {
                            "Dates" -> when (value) {
                                "ALL", "" -> state.startDateFilter.isBlank() && state.endDateFilter.isBlank()
                                "TODAY" -> state.startDateFilter == todayStr && state.endDateFilter == todayStr
                                "THIS_WEEK" -> state.startDateFilter == mondayStr && state.endDateFilter == sundayStr
                                "THIS_MONTH" -> state.startDateFilter == monthStart && state.endDateFilter == monthEnd
                                else -> state.startDateFilter.startsWith(value) && value.isNotEmpty()
                            }
                            "Category" -> state.selectedClassificationFilter == value
                            "Vehicle" -> state.selectedVehicleFilter == value
                            else -> state.sortOrder.name == value
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .clickable {
                                    when (picker) {
                                        "Dates" -> {
                                            when (value) {
                                                "ALL", "" -> { choseAllMonths = true; onClearDateFilter() }
                                                "TODAY" -> { choseAllMonths = false; onDateRangeChange(todayStr, todayStr) }
                                                "THIS_WEEK" -> { choseAllMonths = false; onDateRangeChange(mondayStr, sundayStr) }
                                                "THIS_MONTH" -> { choseAllMonths = false; onDateRangeChange(monthStart, monthEnd) }
                                                else -> { choseAllMonths = false; onMonthChange(value) }
                                            }
                                        }
                                        "Category" -> {
                                            choseAllCategories = value == "ALL"
                                            onClassificationChange(value)
                                        }
                                        "Vehicle" -> {
                                            choseAllVehicles = value == "ALL"
                                            onVehicleChange(value)
                                        }
                                        else -> onSortChange(SortOrder.valueOf(value))
                                    }
                                    openPicker = null
                                }
                                .padding(horizontal = 24.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                modifier = Modifier.weight(1f),
                                color = if (selected) SucculentPrimary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            )
                            if (selected) Icon(Icons.Default.Check, contentDescription = "Selected", tint = SucculentPrimary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactPillFilterButton(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    // Inactive: White (or dark surface in dark mode), subtle light gray border, dark gray icon/text
    // Active: Extremely light sage green background, subtle green border, dark green icon/text
    val bgColor = if (isActive) {
        if (dark) Color(0xFF163824) else Color(0xFFE8F5E9)
    } else {
        if (dark) MaterialTheme.colorScheme.surface else Color.White
    }

    val borderColor = if (isActive) {
        if (dark) SucculentPrimary.copy(alpha = 0.6f) else Color(0xFFA5D6A7)
    } else {
        if (dark) MaterialTheme.colorScheme.outline.copy(alpha = 0.25f) else Color(0xFFE2E8F0)
    }

    val contentColor = if (isActive) {
        if (dark) Color(0xFF86EFAC) else Color(0xFF1B5E20)
    } else {
        if (dark) MaterialTheme.colorScheme.onSurface else Color(0xFF334155)
    }

    Surface(
        modifier = modifier
            .height(38.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = if (dark || isActive) 0.dp else 1.dp
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    lineHeight = 14.sp
                ),
                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HistoryTitle(
    onBackToReports: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onAddTrip: () -> Unit
) {
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val primaryText = if (dark) MaterialTheme.colorScheme.onSurface else Color(0xFF192A40)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBackToReports != null) {
            IconButton(onClick = onBackToReports, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = primaryText, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(4.dp))
        }
        Text("All trips", style = MaterialTheme.typography.headlineSmall.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold), color = primaryText)
        Spacer(Modifier.weight(1f))
        IconButton(onClick = onAddTrip, modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(SucculentPrimary.copy(alpha = 0.13f))) {
            Icon(Icons.Default.Add, contentDescription = "Add trip", tint = SucculentPrimary)
        }
    }
}

@Composable
private fun SortFilterPill(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) SucculentPrimary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

internal data class DateGroup(
    val date: String,
    val firstTripId: String,
    val formattedDate: String,
    val tripCount: Int,
    val totalMiles: Double,
    val summaryText: String,
    val trips: List<TripEntity>
)

internal fun groupTripsByDisplayedDate(trips: List<TripEntity>): List<DateGroup> {
    val groups = mutableListOf<MutableList<TripEntity>>()
    trips.forEach { trip ->
        val currentGroup = groups.lastOrNull()
        if (currentGroup?.lastOrNull()?.date == trip.date) {
            currentGroup.add(trip)
        } else {
            groups.add(mutableListOf(trip))
        }
    }
    return groups.map { groupList ->
        val first = groupList.first()
        val miles = groupList.sumOf { it.totalDistanceMiles }
        DateGroup(
            date = first.date,
            firstTripId = first.id,
            formattedDate = formatHistoryDate(first.date),
            tripCount = groupList.size,
            totalMiles = miles,
            summaryText = "${groupList.size} ${if (groupList.size == 1) "drive" else "drives"} · ${formatMiles(miles)} mi",
            trips = groupList
        )
    }
}

@Composable
private fun DateSectionHeader(
    group: DateGroup,
    backgroundColor: Color
) {
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val titleColor = if (dark) MaterialTheme.colorScheme.onSurface else Color(0xFF192A40)
    val summaryColor = if (dark) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFF718096)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .padding(horizontal = 16.dp, vertical = 4.5.dp)
            .heightIn(min = 36.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = group.formattedDate,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
            fontWeight = FontWeight.SemiBold,
            color = titleColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = group.summaryText,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
            fontWeight = FontWeight.Medium,
            color = summaryColor,
            maxLines = 1
        )
    }
}

@Composable
private fun EmptyHistory(
    state: TripHistoryUiState,
    onClearSearch: () -> Unit,
    onClearFilters: () -> Unit
) {
    val isFilterActive = state.selectedClassificationFilter != "ALL" ||
        state.selectedBusinessEntityFilter != "ALL" ||
        state.selectedVehicleFilter != "ALL" ||
        state.selectedSyncStatusFilter != "ALL" ||
        state.startDateFilter.isNotBlank() ||
        state.endDateFilter.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when {
            state.totalRecordedTripsCount == 0 -> {
                Text(
                    "No trips recorded yet",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Your drives will appear here automatically.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
            state.searchQuery.isNotBlank() -> {
                Text(
                    "No matching results",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "No trips match your search \"${state.searchQuery}\".",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                OutlinedButton(
                    onClick = onClearSearch,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Clear Search")
                }
            }
            isFilterActive -> {
                Text(
                    "No matching trips",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "No trips match the selected filters.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                OutlinedButton(
                    onClick = onClearFilters,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Clear Filters")
                }
            }
            else -> {
                Text(
                    "No trips found",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Try changing the search or filters.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun formatMiles(miles: Double): String = String.format(Locale.US, "%.1f", miles)

private fun formatCurrency(amount: Double): String = String.format(Locale.US, "$%.2f", amount)

internal fun formatHistoryDate(date: String): String {
    return runCatching {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        val formatter = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
        formatter.format(requireNotNull(parser.parse(date)))
    }.getOrDefault(date)
}

private fun formatMonthFilter(startDate: String): String {
    return runCatching {
        val month = YearMonth.parse(startDate.take(7), DateTimeFormatter.ofPattern("yyyy-MM"))
        "${month.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())} ${month.year}"
    }.getOrDefault(startDate.take(7))
}

internal fun formatDateRangeFilter(startDate: String, endDate: String): String {
    if (startDate.isBlank() && endDate.isBlank()) return "Dates"
    val now = LocalDate.now()
    val todayStr = now.toString()
    val yesterdayStr = now.minusDays(1).toString()
    val mondayStr = now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toString()
    val sundayStr = now.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY)).toString()
    val monthStart = now.withDayOfMonth(1).toString()
    val monthEnd = now.withDayOfMonth(now.lengthOfMonth()).toString()
    val yearStart = "${now.year}-01-01"
    val yearEnd = "${now.year}-12-31"

    if (startDate == endDate && startDate.isNotBlank()) {
        if (startDate == todayStr) return "Today"
        if (startDate == yesterdayStr) return "Yesterday"
        return runCatching {
            val d = LocalDate.parse(startDate)
            "${d.month.getDisplayName(TextStyle.SHORT, Locale.US)} ${d.dayOfMonth}"
        }.getOrDefault(startDate)
    }

    if (startDate == mondayStr && endDate == sundayStr) return "This Week"
    if (startDate == monthStart && endDate == monthEnd) return "This Month"
    if (startDate == yearStart && endDate == yearEnd) return "This Year"

    // Check if it's a full calendar month
    if (startDate.endsWith("-01") && startDate.take(7) == endDate.take(7)) {
        return runCatching {
            val ym = YearMonth.parse(startDate.take(7))
            "${ym.month.getDisplayName(TextStyle.SHORT, Locale.US)} ${ym.year}"
        }.getOrDefault(startDate.take(7))
    }

    return runCatching {
        val s = LocalDate.parse(startDate)
        val e = LocalDate.parse(endDate)
        val sMonth = s.month.getDisplayName(TextStyle.SHORT, Locale.US)
        val eMonth = e.month.getDisplayName(TextStyle.SHORT, Locale.US)
        if (s.year == e.year) {
            if (s.month == e.month) "$sMonth ${s.dayOfMonth}–${e.dayOfMonth}"
            else "$sMonth ${s.dayOfMonth} – $eMonth ${e.dayOfMonth}"
        } else {
            "$sMonth ${s.dayOfMonth}, ${s.year} – $eMonth ${e.dayOfMonth}, ${e.year}"
        }
    }.getOrDefault(if (startDate == endDate) startDate else "$startDate to $endDate")
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CompactTripReceiptRow(
    trip: TripEntity,
    smartNames: com.businesstracker.mileage.domain.usecase.SmartTripNames?,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val primaryText = if (isDark) MaterialTheme.colorScheme.onSurface else Color(0xFF172536)
    val mutedText = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFF64748B)
    val emeraldAccent = if (isDark) Color(0xFF43D99A) else Color(0xFF168354)

    val startLabel = remember(trip.id, smartNames, trip.startAddress) {
        smartNames?.startLocation?.name?.takeIf { it.isNotBlank() }
            ?: trip.startAddress?.substringBefore(",")?.trim()?.takeIf { it.isNotBlank() }
            ?: "Start location"
    }
    val endLabel = remember(trip.id, smartNames, trip.endAddress) {
        smartNames?.endLocation?.name?.takeIf { it.isNotBlank() }
            ?: trip.endAddress?.substringBefore(",")?.trim()?.takeIf { it.isNotBlank() }
            ?: "Destination"
    }
    val timeFormatter = remember { SimpleDateFormat("h:mm a", Locale.US) }
    val startTimeStr = remember(trip.startTime) { timeFormatter.format(Date(trip.startTime)) }
    val endTimeStr = remember(trip.endTime) { timeFormatter.format(Date(trip.endTime)) }

    val (classLabel, chipBg, chipText) = when (trip.classification) {
        TripClassification.BUSINESS.value -> Triple(
            "Business",
            if (isDark) SucculentPrimary.copy(alpha = 0.16f) else Color(0xFFEDF5F0),
            emeraldAccent
        )
        TripClassification.PERSONAL.value -> Triple(
            "Personal",
            if (isDark) Color(0xFF3B82F6).copy(alpha = 0.16f) else Color(0xFFEFF6FF),
            if (isDark) Color(0xFF93C5FD) else Color(0xFF2563EB)
        )
        else -> Triple(
            "Unclassified",
            if (isDark) Color(0xFFF59E0B).copy(alpha = 0.16f) else Color(0xFFFEF3C7),
            if (isDark) Color(0xFFFCD34D) else Color(0xFFB45309)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        // Row 1: Mileage + unit (left) | Classification chip + chevron (right)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = String.format(Locale.US, "%.1f", trip.totalDistanceMiles),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = primaryText
                )
                Text(
                    text = "mi",
                    fontSize = 12.sp,
                    color = mutedText,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = chipBg
                ) {
                    Text(
                        text = classLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = chipText,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open trip details",
                    tint = mutedText,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Row 2: Origin marker + name + departure timestamp
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            com.businesstracker.mileage.ui.components.StartBeaconIcon(
                size = 16.dp,
                tint = emeraldAccent
            )
            Text(
                text = startLabel,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = primaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = startTimeStr,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = mutedText
            )
        }

        // Row 3: Destination pin + name + arrival timestamp
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            com.businesstracker.mileage.ui.components.EndPinIcon(
                size = 16.dp,
                tint = Color(0xFFD7737D),
                fillColor = MaterialTheme.colorScheme.surface
            )
            Text(
                text = endLabel,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = primaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = endTimeStr,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = mutedText
            )
        }
    }
}
