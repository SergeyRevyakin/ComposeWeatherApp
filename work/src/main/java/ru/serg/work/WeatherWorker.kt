package ru.serg.work

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.await
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import ru.serg.common.NetworkResult
import ru.serg.common.asResult
import ru.serg.model.WeatherItem
import ru.serg.notifications.showDailyForecastNotification
import ru.serg.notifications.showFetchErrorNotification
import ru.serg.notifications.showNotification
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.TimeUnit

@HiltWorker
class WeatherWorker @AssistedInject constructor(
    @Assisted val appContext: Context,
    @Assisted params: WorkerParameters,
    private val workerUseCase: WorkerUseCase,
    private val notificationAvailabilityUseCase: NotificationAvailabilityUseCase
) : CoroutineWorker(appContext, params) {

    companion object {

        private val uniqueWorkName = WeatherWorker::class.java.simpleName
        private const val WORKER_TAG = "weather_worker_tag"
        private const val MAX_RETRIES = 3

        fun setupPeriodicWork(context: Context, interval: Long) {
            Log.e(this::class.simpleName, "Worker interval $interval")

            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val repeatingWork =
                PeriodicWorkRequestBuilder<WeatherWorker>(interval, TimeUnit.HOURS)
                    .addTag(WORKER_TAG)
                    .setConstraints(constraints)
                    .build()


            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                uniqueWorkName,
                ExistingPeriodicWorkPolicy.UPDATE,
                repeatingWork
            )
            Log.e(this::class.simpleName, "Worker set")
        }

        /** Must be called off the main thread. True if the unique work is waiting or running. */
        fun isWeatherWorkerSet(context: Context): Boolean =
            WorkManager.getInstance(context).getWorkInfosForUniqueWork(uniqueWorkName).get()
                .any { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.RUNNING }

        /** True if work exists but is dead (e.g. failed with an older version of the worker). */
        fun isWeatherWorkerBroken(context: Context): Boolean =
            WorkManager.getInstance(context).getWorkInfosForUniqueWork(uniqueWorkName).get()
                .let { infos ->
                    infos.isNotEmpty() && infos.none {
                        it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.RUNNING
                    }
                }

        suspend fun cancelPeriodicWork(context: Context) {
            Log.e(this::class.simpleName, "Worker cancelled")
            WorkManager.getInstance(context).cancelUniqueWork(uniqueWorkName).await()
        }
    }


    override suspend fun doWork(): Result {
        Log.d(WORKER_TAG, "Worker started, attempt $runAttemptCount")
        return try {
            val isSuccess = fetchWeatherForNotification()
            when {
                isSuccess -> Result.success()
                runAttemptCount < MAX_RETRIES -> Result.retry()
                // Never return failure() for periodic work: it would end the whole chain.
                else -> Result.success()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(WORKER_TAG, "Worker failed: ${e.message}", e)
            if (notificationAvailabilityUseCase().first()) {
                showNotification(
                    applicationContext,
                    "Worker failed",
                    e.message + getHour(System.currentTimeMillis())
                )
            }
            if (runAttemptCount < MAX_RETRIES) Result.retry() else Result.success()
        }
    }

    /** Returns true if the fetch succeeded. */
    private suspend fun fetchWeatherForNotification(): Boolean {
        var succeeded = false
        var errorMessage: String? = null
        var data: WeatherItem? = null

        workerUseCase().asResult().collect { networkResult ->
            Log.d(WORKER_TAG, "Worker result $networkResult")
            when (networkResult) {
                is NetworkResult.Success -> {
                    succeeded = true
                    data = networkResult.data
                }

                is NetworkResult.Error -> errorMessage = networkResult.message
                is NetworkResult.Loading -> Unit
            }
        }

        val isNotificationOn = notificationAvailabilityUseCase().first()
        if (succeeded) {
            if (isNotificationOn) {
                onWeatherFetchedSuccessful(data)
                data?.alertMessage?.let { showNotification(applicationContext, "ALERT", it) }
            }
        } else if (isNotificationOn && runAttemptCount >= MAX_RETRIES) {
            onError(errorMessage)
        }
        return succeeded
    }

    private fun onWeatherFetchedSuccessful(weatherItem: WeatherItem?) {
        weatherItem?.let {
            showDailyForecastNotification(applicationContext, weatherItem)
        }
    }

    private fun onError(errorText: String?) {
        showFetchErrorNotification(applicationContext, errorText)
    }

    private fun getHour(l: Long?): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format((l ?: 0L))
}