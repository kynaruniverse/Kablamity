package io.github.kynaruniverse.kablamity.debugtools

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class SmokeWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = Result.success()
}