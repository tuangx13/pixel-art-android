package com.codefun.pixelart.model

import android.graphics.Bitmap
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseModel
import com.gun0912.tedpermission.provider.TedPermissionProvider.context

data class SpinData(
    val itemId: Int, // << ĐÃ THÊM: ID của Item từ API
    val text: String,
    val textColor: IntArray,
    val backgroundColor: IntArray,
    val icon: Bitmap? = null,
    val textFontTypeface: Typeface? = ResourcesCompat.getFont(context, R.font.montserrat_extrabold)!!,
    val textSize: Float,
    val startAngle: Float,
    val sweepAngle: Float
): BaseModel()