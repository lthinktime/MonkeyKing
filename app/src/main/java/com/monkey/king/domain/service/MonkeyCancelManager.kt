package com.monkey.king.domain.service

import android.util.Log
import com.monkey.king.data.models.ConnectionMode
import com.monkey.king.data.repository.AdbRepository
import com.monkey.king.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MonkeyCancelManager @Inject constructor(
    private val adbRepository: AdbRepository,
    @IoDispatcher ioDispatcher: CoroutineDispatcher
) {
    private val scope = CoroutineScope(SupervisorJob() + ioDispatcher)

    @Volatile
    private var currentMode: ConnectionMode? = null

    @Volatile
    private var running: Boolean = false

    fun onTestStart(mode: ConnectionMode) {
        currentMode = mode
        running = true
    }

    fun onTestEnd() {
        running = false
    }

    fun requestCancel() {
        val mode = currentMode ?: return
        if (!running) return
        Log.i("MonkeyCancelManager", "取消 monkey（音量键触发）")
        scope.launch {
            adbRepository.stopMonkey(mode)
        }
    }
}
