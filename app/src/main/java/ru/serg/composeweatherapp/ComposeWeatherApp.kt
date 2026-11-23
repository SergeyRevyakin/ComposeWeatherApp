package ru.serg.composeweatherapp

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.util.Log
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import dev.shreyaspatil.permissionFlow.PermissionFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import ru.serg.composeweatherapp.utils.Constants
import ru.serg.datastore.DataStoreDataSource
import ru.serg.work.WorkerManager
import javax.inject.Inject

@HiltAndroidApp
class ComposeWeatherApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var workerManager: WorkerManager

    @Inject
    lateinit var dataStoreDataSource: DataStoreDataSource

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        PermissionFlow.init(this, Dispatchers.Default)
        restoreWeatherWorkerIfBroken()
    }

    // Recovers a periodic worker that died (e.g. failed under the old implementation).
    private fun restoreWeatherWorkerIfBroken() {
        appScope.launch {
            runCatching {
                if (workerManager.isWorkerBroken()) {
                    workerManager.setWeatherWorker(dataStoreDataSource.fetchFrequencyInHours.first())
                }
            }.onFailure { Log.e("ComposeWeatherApp", "Worker restore failed", it) }
        }
    }

    private fun createNotificationChannel() {

        val id = Constants.Notifications.NOTIFICATION_CHANNEL_ID
        val name = Constants.Notifications.NOTIFICATION_CHANNEL
        val descriptionText = Constants.Notifications.NOTIFICATION_CHANNEL_DESCRIPTION
        val importance = NotificationManager.IMPORTANCE_LOW

        val channel = NotificationChannel(id, name, importance).apply {
            description = descriptionText
        }

        val notificationManager: NotificationManager =
            getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory)
            .setMinimumLoggingLevel(Log.DEBUG).build()
}