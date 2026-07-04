package com.ipwatch.widget.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ipwatch.widget.data.IpCheckUseCase

class IpCheckWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        runCatching { IpCheckUseCase(applicationContext).checkOnce() }
        return Result.success()
    }
}
