package com.codefun.pixelart.utils

import android.R.attr.type
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.media.MediaPlayer
import android.media.SoundPool
import android.net.Uri
import android.view.View
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import com.codefun.pixelart.App
import com.codefun.pixelart.data.local.AppPreferences
import com.codefun.pixelart.data.local.AppPreferences.isSoundPoolReady
import com.codefun.pixelart.data.local.AppPreferences.soundIdClick
import com.codefun.pixelart.data.local.AppPreferences.soundIdRoll
import com.codefun.pixelart.data.local.AppPreferences.soundIdSwitch
import com.codefun.pixelart.utils.Constant.CLICK
import com.codefun.pixelart.utils.Constant.ROLL
import com.codefun.pixelart.utils.Constant.SWITCH
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

fun Long?.orZero() : Long = this ?: 0

fun Int?.orZero() : Int = this ?: 0

fun Double?.orZero() : Double = this ?: 0.0

fun getStringExt(@StringRes stringId : Int): String {
    return App.getString(stringId)
}

fun getApplicationContext(): Context {
    return App.getInstance().applicationContext
}

fun Context.getResizedDrawable(drawableId: Int, newWidth: Int, newHeight: Int): Drawable? {
    val drawable: Drawable? = ContextCompat.getDrawable(this, drawableId)
    drawable ?: return null

    // 1. Tạo Bitmap tại kích thước đích
    val bitmap = try {
        Bitmap.createBitmap(newWidth, newHeight, Bitmap.Config.ARGB_8888)
    } catch (e: Exception) {
        return null
    }

    val canvas = android.graphics.Canvas(bitmap)
    drawable.setBounds(0, 0, newWidth, newHeight)

    // 2. Tắt cờ lọc mượt (Filter) cho Canvas khi vẽ (quan trọng cho Pixel Art)
    // Tạo một Paint mới và set cờ anti-aliasing và filter thành FALSE
    val paint = Paint(Paint.DITHER_FLAG)
    paint.isAntiAlias = false
    paint.isFilterBitmap = false

    // Vẽ Drawable lên Bitmap sử dụng Paint mới
    // Lưu ý: drawable.draw(canvas) không nhận Paint, nên cách này không áp dụng trực tiếp.
    // Chúng ta phải sử dụng cách sau:
    drawable.draw(canvas) // Vẫn dùng draw() mặc định.

    // 3. Tạo BitmapDrawable mới
    val finalDrawable = BitmapDrawable(this.resources, bitmap)

    // 4. TẮT LỌC trên BitmapDrawable (Đây là bước quyết định)
    // Điều này sẽ giữ các cạnh sắc nét khi View vẽ background.
    finalDrawable.paint.isAntiAlias = false
    finalDrawable.paint.isFilterBitmap = false

    return finalDrawable
}

fun View.show() {
    this.visibility = View.VISIBLE
}

fun View.hide() {
    this.visibility = View.GONE
}

fun View.toneDown() {
    this.visibility = View.INVISIBLE
}

inline fun <reified T> genericType() = object : TypeToken<T>() {}.type

fun MediaPlayer.play(
    context: Context,
    source: Int,
    onStart: () -> Unit
) {
    reset()
    val mediaPath = Uri.parse("android.resource://${context.packageName}/${source}")
    setDataSource(context, mediaPath)

    prepareAsync()
    setOnPreparedListener {
        start()
        onStart.invoke()
    }
    isLooping = true
}

fun SoundPool.playSound(
    source: Int,
) {
    if (source != 0) {
        play(source, 1.0f, 1.0f, 1, 0, 1.0f)
    }
}

fun Any.toJson(): String {
    return Gson().toJson(this)
}