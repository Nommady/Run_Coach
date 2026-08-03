package com.jorge.runcoach.wear

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import androidx.health.services.client.ExerciseUpdateCallback
import androidx.health.services.client.HealthServices
import androidx.health.services.client.data.Availability
import androidx.health.services.client.data.DataType
import androidx.health.services.client.data.ExerciseConfig
import androidx.health.services.client.data.ExerciseLapSummary
import androidx.health.services.client.data.ExerciseType
import androidx.health.services.client.data.ExerciseUpdate
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * Serviço em foreground no relógio:
 *  1. Inicia um exercício RUNNING via Health Services
 *  2. Recebe atualizações de velocidade / FC
 *  3. Passa pro CoachEngine e envia o conselho pro celular via MessageClient
 */
class RunTrackingService : LifecycleService() {

    private val coach = CoachEngine()
    private lateinit var messagePath: String

    override fun onCreate() {
        super.onCreate()
        messagePath = "/runcoach/advice"
        startForeground(NOTIF_ID, buildNotification())
        startExercise()
    }

    private fun startExercise() {
        val client = HealthServices.getClient(this).exerciseClient

        val config = ExerciseConfig(
            exerciseType = ExerciseType.RUNNING,
            dataTypes = setOf(DataType.SPEED, DataType.HEART_RATE_BPM, DataType.DISTANCE_TOTAL),
            isAutoPauseAndResumeEnabled = true,
            isGpsEnabled = true,
        )

        val callback = object : ExerciseUpdateCallback {
            override fun onExerciseUpdateReceived(update: ExerciseUpdate) {
                val speedSamples = update.latestMetrics.getData(DataType.SPEED)
                val latestSpeed = speedSamples.lastOrNull()?.value ?: return
                coach.evaluate(latestSpeed)?.let { advice ->
                    sendToPhone(advice.name)
                }
            }

            override fun onLapSummaryReceived(lapSummary: ExerciseLapSummary) {}
            override fun onRegistered() {}
            override fun onRegistrationFailed(throwable: Throwable) {}
            override fun onAvailabilityChanged(dataType: DataType<*, *>, availability: Availability) {}
        }

        lifecycleScope.launch {
            client.setUpdateCallback(callback)
            client.startExerciseAsync(config).await()
        }
    }

    private fun sendToPhone(advice: String) {
        lifecycleScope.launch {
            val nodes = Wearable.getNodeClient(this@RunTrackingService)
                .connectedNodes.await()
            nodes.forEach { node ->
                Wearable.getMessageClient(this@RunTrackingService)
                    .sendMessage(node.id, messagePath, advice.toByteArray())
            }
        }
    }

    override fun onDestroy() {
        val client = HealthServices.getClient(this).exerciseClient
        lifecycleScope.launch { client.endExerciseAsync().await() }
        super.onDestroy()
    }

    private fun buildNotification(): Notification {
        val channelId = "run_tracking"
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(channelId, "Corrida", NotificationManager.IMPORTANCE_LOW)
        )
        return Notification.Builder(this, channelId)
            .setContentTitle("RunCoach")
            .setContentText("Monitorando sua corrida")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .build()
    }

    companion object { private const val NOTIF_ID = 1 }
}
