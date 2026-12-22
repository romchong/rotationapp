package com.example.model

import android.content.pm.ActivityInfo
import android.view.Surface
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.PhonelinkSetup
import androidx.compose.material.icons.rounded.ScreenLockLandscape
import androidx.compose.material.icons.rounded.ScreenLockPortrait
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.StayCurrentLandscape
import androidx.compose.material.icons.rounded.StayCurrentPortrait
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.ui.graphics.vector.ImageVector

enum class OrientationMode(
    val key: String,
    val activityOrientation: Int,
    val systemAutoRotate: Int?,
    val systemUserRotation: Int?,
    val isLandscapePreferred: Boolean,
    val icon: ImageVector,
    val labelKm: String,
    val labelEn: String,
    val shortKm: String,
    val shortEn: String,
    val descKm: String,
    val descEn: String,
    val requiresOverlay: Boolean = true,
) {
    AUTO_LANDSCAPE(
        key = "auto_landscape",
        activityOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE,
        systemAutoRotate = 1,
        systemUserRotation = Surface.ROTATION_90,
        isLandscapePreferred = true,
        icon = Icons.Rounded.StayCurrentLandscape,
        labelKm = "ផ្ដេកស្វ័យប្រវត្តិ",
        labelEn = "Auto Landscape",
        shortKm = "ផ្ដេកអូតូ",
        shortEn = "Auto Land",
        descKm = "បង្វិលផ្ដេកឆ្វេង-ស្ដាំតាមទិសដៅឧបករណ៍",
        descEn = "Rotates left or right landscape using sensors",
    ),
    FORCE_LANDSCAPE(
        key = "force_landscape",
        activityOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE,
        systemAutoRotate = 0,
        systemUserRotation = Surface.ROTATION_90,
        isLandscapePreferred = true,
        icon = Icons.Rounded.ScreenLockLandscape,
        labelKm = "ចាក់សោផ្ដេក",
        labelEn = "Force Landscape",
        shortKm = "ផ្ដេក",
        shortEn = "Landscape",
        descKm = "បង្ខំគ្រប់កម្មវិធីឱ្យផ្ដេកជាប់ (90°)",
        descEn = "Locks all apps in standard landscape (90°)",
    ),
    REVERSE_LANDSCAPE(
        key = "reverse_landscape",
        activityOrientation = ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE,
        systemAutoRotate = 0,
        systemUserRotation = Surface.ROTATION_270,
        isLandscapePreferred = true,
        icon = Icons.Rounded.ScreenLockLandscape,
        labelKm = "ផ្ដេកបញ្ច្រាស",
        labelEn = "Reverse Landscape",
        shortKm = "ផ្ដេក 270°",
        shortEn = "Rev Land",
        descKm = "ចាក់សោផ្ដេកទិសផ្ទុយ (270°)",
        descEn = "Locks all apps in inverted landscape (270°)",
    ),
    FULL_SENSOR(
        key = "full_sensor",
        activityOrientation = ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR,
        systemAutoRotate = 1,
        systemUserRotation = null,
        isLandscapePreferred = false,
        icon = Icons.Rounded.ScreenRotation,
        labelKm = "បង្វិល 360°",
        labelEn = "Full Sensor",
        shortKm = "360°",
        shortEn = "Full 360°",
        descKm = "អនុញ្ញាតបង្វិលគ្រប់ទិសទាំង 4 លើគ្រប់កម្មវិធី",
        descEn = "Forces all 4 orientations on every app",
    ),
    AUTO_ROTATE(
        key = "auto_rotate",
        activityOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR,
        systemAutoRotate = 1,
        systemUserRotation = null,
        isLandscapePreferred = false,
        icon = Icons.Rounded.AutoMode,
        labelKm = "ស្វ័យប្រវត្តិទូទៅ",
        labelEn = "Auto Rotate",
        shortKm = "អូតូ",
        shortEn = "Auto",
        descKm = "បង្វិលស្វ័យប្រវត្តិតាមសេនស័រ (លើកលែងបញ្ច្រាស)",
        descEn = "Rotates smoothly via sensor (upright & sides)",
    ),
    PORTRAIT(
        key = "portrait",
        activityOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
        systemAutoRotate = 0,
        systemUserRotation = Surface.ROTATION_0,
        isLandscapePreferred = false,
        icon = Icons.Rounded.StayCurrentPortrait,
        labelKm = "បញ្ឈរ",
        labelEn = "Portrait",
        shortKm = "បញ្ឈរ",
        shortEn = "Portrait",
        descKm = "ចាក់សោកម្មវិធីឱ្យនៅបញ្ឈរធម្មតា (0°)",
        descEn = "Locks apps in upright portrait (0°)",
    ),
    REVERSE_PORTRAIT(
        key = "reverse_portrait",
        activityOrientation = ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT,
        systemAutoRotate = 0,
        systemUserRotation = Surface.ROTATION_180,
        isLandscapePreferred = false,
        icon = Icons.Rounded.ScreenLockPortrait,
        labelKm = "បញ្ឈរបញ្ច្រាស",
        labelEn = "Reverse Portrait",
        shortKm = "បញ្ឈរ 180°",
        shortEn = "Rev Port",
        descKm = "ចាក់សោកម្មវិធីឱ្យបញ្ឈរបញ្ច្រាស (180°)",
        descEn = "Locks apps upside down (180°)",
    ),
    SYSTEM_DEFAULT(
        key = "system_default",
        activityOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED,
        systemAutoRotate = null,
        systemUserRotation = null,
        isLandscapePreferred = false,
        icon = Icons.Rounded.PhonelinkSetup,
        labelKm = "តាមប្រព័ន្ធដើម",
        labelEn = "System Default",
        shortKm = "ប្រព័ន្ធ",
        shortEn = "Default",
        descKm = "ឱ្យកម្មវិធីនីមួយៗប្រើទិសដើមរបស់ខ្លួន",
        descEn = "Follows each app's native orientation",
        requiresOverlay = false,
    );

    fun label(isKhmer: Boolean): String = if (isKhmer) labelKm else labelEn
    fun shortLabel(isKhmer: Boolean): String = if (isKhmer) shortKm else shortEn
    fun description(isKhmer: Boolean): String = if (isKhmer) descKm else descEn

    companion object {
        fun fromKey(key: String?): OrientationMode =
            entries.firstOrNull { it.key == key } ?: AUTO_LANDSCAPE
    }
}
