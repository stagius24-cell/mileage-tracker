package com.businesstracker.mileage.receiver

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.businesstracker.mileage.domain.model.BusinessEntity
import com.businesstracker.mileage.domain.model.ClassificationSource
import com.businesstracker.mileage.domain.model.TripPurpose
import com.businesstracker.mileage.domain.repository.TripRepository
import com.businesstracker.mileage.service.NotificationHelper
import com.businesstracker.mileage.worker.MileageSyncWorker
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class TripClassificationReceiver : BroadcastReceiver() {
    @Inject lateinit var tripRepository: TripRepository

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_CLASSIFY) return
        val tripId = intent.getStringExtra(NotificationHelper.EXTRA_TRIP_ID) ?: return
        val category = intent.getStringExtra(EXTRA_CATEGORY)
        if (category != "BUSINESS" && category != "PERSONAL") return
        val result = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val trip = tripRepository.getTripById(tripId) ?: return@launch
                // An old notification must not overwrite a classification already chosen in the app.
                if (trip.classification != "UNREVIEWED") return@launch
                val business = category == "BUSINESS"
                tripRepository.classifyTrip(
                    tripId, category,
                    if (business) BusinessEntity.MY_SUCCULENT_CORNER.displayName else BusinessEntity.PERSONAL.displayName,
                    if (business) TripPurpose.NURSERY_PICKUP else "Personal Drive",
                    trip.notes, ClassificationSource.MANUAL
                )
                MileageSyncWorker.enqueueOneTimeSync(context.applicationContext)
                val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1)
                if (notificationId >= 0) context.getSystemService(NotificationManager::class.java).cancel(notificationId)
            } catch (e: Exception) {
                Log.e("TripClassification", "Unable to classify trip from notification", e)
            } finally {
                result.finish()
            }
        }
    }

    companion object {
        const val ACTION_CLASSIFY = "com.businesstracker.mileage.CLASSIFY_TRIP"
        const val EXTRA_CATEGORY = "category"
        const val EXTRA_NOTIFICATION_ID = "notification_id"
    }
}
