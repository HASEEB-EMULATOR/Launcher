package com.example.data

import android.app.Activity
import android.app.ActivityOptions
import android.app.role.RoleManager
import android.bluetooth.BluetoothManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import android.view.KeyEvent
import android.view.View
import android.view.Window
import com.example.model.AppCategory
import com.example.model.AppItem
import com.example.model.ControlCenterState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SystemControlRepository(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val wifiManager =
        context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager

    private var torchCameraId: String? = null
    private var lastKnownTorchState = false

    init {
        findTorchCameraId()
    }

    private fun findTorchCameraId() {
        runCatching {
            for (id in cameraManager.cameraIdList) {
                val chars = cameraManager.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val facing = chars.get(CameraCharacteristics.LENS_FACING)
                if (hasFlash && facing == CameraCharacteristics.LENS_FACING_BACK) {
                    torchCameraId = id
                    return
                }
            }
            for (id in cameraManager.cameraIdList) {
                val chars = cameraManager.getCameraCharacteristics(id)
                if (chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true) {
                    torchCameraId = id
                    return
                }
            }
        }
    }

    suspend fun loadInstalledApps(): List<AppItem> = withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                intent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(intent, 0)
        }

        resolveInfos
            .asSequence()
            .filter { it.activityInfo.packageName != context.packageName }
            .distinctBy { it.activityInfo.packageName }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val appInfo = info.activityInfo.applicationInfo
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val label = info.loadLabel(packageManager)?.toString()?.trim().orEmpty()
                    .ifEmpty { pkg }
                val icon = runCatching { info.loadIcon(packageManager) }.getOrNull()
                AppItem(
                    packageName = pkg,
                    activityName = info.activityInfo.name,
                    label = label,
                    icon = icon,
                    isSystemApp = isSystem,
                    category = classifyApp(pkg, label, appInfo)
                )
            }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    private fun classifyApp(
        pkg: String,
        label: String,
        appInfo: ApplicationInfo
    ): AppCategory {
        val lower = "$pkg $label".lowercase()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            when (appInfo.category) {
                ApplicationInfo.CATEGORY_SOCIAL -> return AppCategory.COMMUNICATION
                ApplicationInfo.CATEGORY_AUDIO,
                ApplicationInfo.CATEGORY_VIDEO,
                ApplicationInfo.CATEGORY_IMAGE,
                ApplicationInfo.CATEGORY_GAME -> return AppCategory.MEDIA
                ApplicationInfo.CATEGORY_PRODUCTIVITY,
                ApplicationInfo.CATEGORY_MAPS -> return AppCategory.TOOLS
            }
        }
        return when {
            listOf("dialer", "phone", "messaging", "sms", "whatsapp", "telegram", "mail", "gmail", "chat", "contacts")
                .any { lower.contains(it) } -> AppCategory.COMMUNICATION
            listOf("camera", "gallery", "photos", "music", "spotify", "youtube", "video", "player")
                .any { lower.contains(it) } -> AppCategory.MEDIA
            listOf("settings", "calc", "clock", "calendar", "files", "browser", "chrome", "maps", "notes")
                .any { lower.contains(it) } -> AppCategory.TOOLS
            else -> AppCategory.OTHER
        }
    }

    suspend fun loadAvailableLaunchers(): List<AppItem> = withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val infos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                intent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        infos
            .distinctBy { it.activityInfo.packageName }
            .map { info ->
                AppItem(
                    packageName = info.activityInfo.packageName,
                    activityName = info.activityInfo.name,
                    label = info.loadLabel(packageManager)?.toString()?.trim().orEmpty()
                        .ifEmpty { info.activityInfo.packageName },
                    icon = runCatching { info.loadIcon(packageManager) }.getOrNull(),
                    isSystemApp = true,
                    category = AppCategory.TOOLS
                )
            }
    }

    fun getDefaultLauncherInfo(): Pair<Boolean, String> {
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.resolveActivity(
                homeIntent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        val resolvedPkg = resolved?.activityInfo?.packageName
        val isUs = resolvedPkg == context.packageName
        val label = resolved?.loadLabel(packageManager)?.toString()?.trim()
            ?.takeIf { it.isNotBlank() && it != "Android System" }
            ?: "System Chooser"
        return isUs to label
    }

    fun createSwitchLauncherIntent(): Intent {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null &&
                roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
                !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
            ) {
                return roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
            }
        }
        return Intent(Settings.ACTION_HOME_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun switchToLauncherHome(launcher: AppItem): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                component = ComponentName(launcher.packageName, launcher.activityName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun launchApp(app: AppItem, sourceView: View? = null): Boolean {
        return runCatching {
            val launchIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(app.packageName, app.activityName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
            val options = if (sourceView != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    ActivityOptions.makeClipRevealAnimation(
                        sourceView,
                        0,
                        0,
                        sourceView.width.coerceAtLeast(1),
                        sourceView.height.coerceAtLeast(1)
                    ).toBundle()
                } else {
                    ActivityOptions.makeScaleUpAnimation(
                        sourceView,
                        0,
                        0,
                        sourceView.width.coerceAtLeast(1),
                        sourceView.height.coerceAtLeast(1)
                    ).toBundle()
                }
            } else {
                null
            }
            context.startActivity(launchIntent, options)
            true
        }.getOrElse {
            runCatching {
                val fallback = packageManager.getLaunchIntentForPackage(app.packageName)
                if (fallback != null) {
                    fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(fallback)
                    true
                } else {
                    false
                }
            }.getOrDefault(false)
        }
    }

    fun openAppInfo(packageName: String) {
        runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun readControlCenterState(currentBrightness: Float): ControlCenterState {
        val wifiEnabled = runCatching { wifiManager?.isWifiEnabled == true }.getOrDefault(false)

        val caps = runCatching {
            connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)
        }.getOrNull()
        val mobileActive = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true

        val btEnabled = runCatching {
            val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            btManager?.adapter?.isEnabled == true
        }.getOrDefault(false)

        val airplane = runCatching {
            Settings.Global.getInt(context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) == 1
        }.getOrDefault(false)

        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val volFraction = (curVol.toFloat() / maxVol.toFloat()).coerceIn(0f, 1f)

        val ringer = runCatching { audioManager.ringerMode }.getOrDefault(AudioManager.RINGER_MODE_NORMAL)

        val autoRotate = runCatching {
            Settings.System.getInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 0) == 1
        }.getOrDefault(false)

        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, 88) ?: 88
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100)?.coerceAtLeast(1) ?: 100
        val pct = ((level * 100f) / scale).toInt().coerceIn(0, 100)
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val isPlaying = runCatching { audioManager.isMusicActive }.getOrDefault(false)

        return ControlCenterState(
            wifiEnabled = wifiEnabled,
            wifiName = if (wifiEnabled) "Connected" else "Off",
            mobileDataEnabled = mobileActive || !airplane,
            bluetoothEnabled = btEnabled,
            airplaneMode = airplane,
            flashlightOn = lastKnownTorchState,
            hasFlashlight = torchCameraId != null,
            ringerMode = ringer,
            autoRotateEnabled = autoRotate,
            brightness = currentBrightness,
            volume = volFraction,
            isMediaPlaying = isPlaying,
            batteryLevel = pct,
            isCharging = isCharging
        )
    }

    fun toggleFlashlight(): Boolean {
        val id = torchCameraId ?: return false
        return runCatching {
            val next = !lastKnownTorchState
            cameraManager.setTorchMode(id, next)
            lastKnownTorchState = next
            true
        }.getOrDefault(false)
    }

    fun setMediaVolume(fraction: Float) {
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = (fraction.coerceIn(0f, 1f) * maxVol).toInt()
        runCatching {
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        }
    }

    fun applyWindowBrightness(window: Window?, fraction: Float) {
        val clamped = fraction.coerceIn(0.05f, 1f)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Settings.System.canWrite(context)) {
            runCatching {
                Settings.System.putInt(
                    context.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS_MODE,
                    Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
                )
                Settings.System.putInt(
                    context.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS,
                    (clamped * 255).toInt().coerceIn(10, 255)
                )
            }
        }
        window?.let { win ->
            val attrs = win.attributes
            attrs.screenBrightness = clamped
            win.attributes = attrs
        }
    }

    fun cycleRingerMode(): Int {
        val next = when (audioManager.ringerMode) {
            AudioManager.RINGER_MODE_NORMAL -> AudioManager.RINGER_MODE_VIBRATE
            AudioManager.RINGER_MODE_VIBRATE -> AudioManager.RINGER_MODE_SILENT
            else -> AudioManager.RINGER_MODE_NORMAL
        }
        return runCatching {
            audioManager.ringerMode = next
            audioManager.ringerMode
        }.getOrElse {
            openSettingsPanel(Settings.ACTION_SOUND_SETTINGS)
            audioManager.ringerMode
        }
    }

    fun dispatchMediaKey(keyCode: Int) {
        runCatching {
            val down = KeyEvent(KeyEvent.ACTION_DOWN, keyCode)
            val up = KeyEvent(KeyEvent.ACTION_UP, keyCode)
            audioManager.dispatchMediaKeyEvent(down)
            audioManager.dispatchMediaKeyEvent(up)
        }
    }

    fun openWifiPanel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            openSettingsPanel(Settings.Panel.ACTION_WIFI)
        } else {
            @Suppress("DEPRECATION")
            val toggled = runCatching {
                wifiManager?.let {
                    it.isWifiEnabled = !it.isWifiEnabled
                    true
                } ?: false
            }.getOrDefault(false)
            if (!toggled) openSettingsPanel(Settings.ACTION_WIFI_SETTINGS)
        }
    }

    fun openInternetPanel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            openSettingsPanel(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
        } else {
            openSettingsPanel(Settings.ACTION_WIRELESS_SETTINGS)
        }
    }

    fun openBluetoothSettings() {
        openSettingsPanel(Settings.ACTION_BLUETOOTH_SETTINGS)
    }

    fun openAirplaneSettings() {
        openSettingsPanel(Settings.ACTION_AIRPLANE_MODE_SETTINGS)
    }

    fun openDisplaySettings() {
        openSettingsPanel(Settings.ACTION_DISPLAY_SETTINGS)
    }

    fun openCamera() {
        val intent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
            .onFailure {
                val fallback = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                runCatching { context.startActivity(fallback) }
            }
    }

    fun openCalculator() {
        val intent = Intent.makeMainSelectorActivity(
            Intent.ACTION_MAIN,
            Intent.CATEGORY_APP_CALCULATOR
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openSystemSettings() {
        openSettingsPanel(Settings.ACTION_SETTINGS)
    }

    fun openSettingsPanel(action: String) {
        runCatching {
            val intent = Intent(action).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun getDeviceModelLabel(): String {
        val manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() }
        val model = Build.MODEL
        return if (model.startsWith(manufacturer, ignoreCase = true)) model else "$manufacturer $model"
    }
}
