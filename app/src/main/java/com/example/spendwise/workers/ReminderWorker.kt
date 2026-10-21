package com.example.spendwise.workers

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.util.Calendar

class ReminderWorker(
    context: Context, workerParams: WorkerParameters
) : Worker(context, workerParams) {

    companion object {
        const val WORK_NAME = "BudgetReminderWork"

        fun calculateInitialDelay(): Long {
            val currentTime = Calendar.getInstance()
            val dueDate = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 21) // Raat ke 9 baje ka time
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
            }
            return if (currentTime.before(dueDate)) {
                dueDate.timeInMillis - currentTime.timeInMillis
            } else {
                dueDate.add(Calendar.DAY_OF_MONTH, 1)
                dueDate.timeInMillis - currentTime.timeInMillis
            }
        }
    }

    override fun doWork(): Result {
        val notificationHelper = NotificationHelper(applicationContext)

        notificationHelper.showNotification(
            title = "SpendWise Reminder",
            message = "Don't forget to log today's expenses and check your budget!"
        )

        return Result.success()
    }
}