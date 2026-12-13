package com.example.a666

import android.app.Application
import com.example.a666.logic.OnlineQueryRunner
import com.example.a666.logic.QueryForegroundService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * 跟着查询的运行状态自动开关保活前台服务：
 * 开查 → 起前台服务 + WakeLock + WifiLock；跑完 / 暂停 / 停止 → 关掉，不常驻耗电。
 */
class A666App : Application() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        scope.launch {
            OnlineQueryRunner.running.collect { running ->
                if (running) QueryForegroundService.start(this@A666App)
                else QueryForegroundService.stop(this@A666App)
            }
        }
    }
}
