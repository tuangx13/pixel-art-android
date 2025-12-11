package com.codefun.pixelart.utils

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import java.util.UUID
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.SoundPool
import com.codefun.pixelart.R
import com.codefun.pixelart.data.local.AppPreferences
import com.google.android.datatransport.runtime.scheduling.persistence.EventStoreModule_PackageNameFactory.packageName
import com.gun0912.tedpermission.provider.TedPermissionProvider.context
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle
import java.util.concurrent.TimeUnit

object Constant {

    const val LIBRARY = "LIBRARY"
    const val DETAIL = "DETAIL"
    const val WORK = "WORK"
    const val DAILY = "DAILY"
    const val PLAY_DAILY = "PLAYDAILY"
    const val CREATE = "CREATE"
    const val FRAME = "FRAME"
    const val BACKGROUND = "BACKGROUND"
    const val STICKER = "STICKER"
    const val CLICK = "CLICK"
    const val SWITCH = "SWITCH"
    const val ROLL = "ROLL"
    const val COOLDOWN_TIME_MILLIS: Long = 6 * 60 * 60 * 1000L

    const val EMPTY_STRING = ""

    fun generateIdempotencyKey(): String {
        return UUID.randomUUID().toString()
    }

    fun formatStringToDayMonthModern(dateString: String): String {
        val inputFormatter = DateTimeFormatter.ofPattern("uuuu-MM-dd")
            .withResolverStyle(ResolverStyle.STRICT) // Đảm bảo việc phân tích cú pháp nghiêm ngặt

        // Phân tích chuỗi thành đối tượng LocalDate
        val date = LocalDate.parse(dateString, inputFormatter)

        // Định dạng lại thành 'dd/MM'
        val outputFormatter = DateTimeFormatter.ofPattern("dd/MM")

        return date.format(outputFormatter)
    }
}