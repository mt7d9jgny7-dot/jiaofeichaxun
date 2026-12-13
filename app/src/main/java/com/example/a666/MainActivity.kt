package com.example.a666

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Display
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.lifecycleScope
import coil.compose.rememberAsyncImagePainter
import com.example.a666.data.ViolationStore
import com.example.a666.ui.AppNavigation
import com.example.a666.ui.HeatingAppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    /** 查询保活的前台服务需要在通知栏显示进度（Android 13+ 需要运行时授权，未授权也不影响查询） */
    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    @SuppressLint("DiscouragedApi")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        applyHighestRefreshRate()
        askNotificationPermission()

        // 违规记录已迁到独立库 violation.db；首次启动时把主库旧表里的记录搬过去（只搬一次，旧表原样保留）
        lifecycleScope.launch(Dispatchers.IO) {
            ViolationStore.migrateLegacyIfNeeded(this@MainActivity)
        }

        setContent {
            // 在 Compose 内部实例化，确保生命周期与 UI 绑定
            val prefsManager = remember { PrefsManager(this) }
            HeatingAppTheme {
                Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5))) {
                    // 读取状态，设置改变后立刻重组刷新背景
                    val bgName = prefsManager.bgImageName
                    if (bgName.isNotBlank()) {
                        // 自动区分：自定义URI / 内置drawable资源
                        val painter = when {
                            bgName.startsWith("content://") -> rememberAsyncImagePainter(model = bgName)
                            else -> {
                                val resId = resources.getIdentifier(bgName, "drawable", packageName)
                                if (resId != 0) painterResource(id = resId) else null
                            }
                        }

                        if (painter != null) {
                            Image(
                                painter = painter,
                                contentDescription = "背景图",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .alpha(prefsManager.bgAlpha),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                    // 页面导航放在背景图上层
                    AppNavigation(prefsManager)
                }
            }
        }
    }

    /**
     * 请求用设备支持的最高刷新率（90/120/144Hz）。
     * 不少系统/ROM 会把普通应用限在 60Hz，这里显式指定最高刷新率的显示模式，
     * 配合矩阵页只做绘制平移，滑动与惯性动画就能跑满屏幕帧率。
     */
    @Suppress("DEPRECATION")
    private fun applyHighestRefreshRate() {
        runCatching {
            val display: Display? =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) display
                else windowManager.defaultDisplay
            val best = display?.supportedModes?.maxByOrNull { it.refreshRate } ?: return
            // 60Hz 屏幕不用改
            if (best.refreshRate <= 61f) return
            window.attributes = window.attributes.apply { preferredDisplayModeId = best.modeId }
        }
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) return
        runCatching { requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS) }
    }
}
