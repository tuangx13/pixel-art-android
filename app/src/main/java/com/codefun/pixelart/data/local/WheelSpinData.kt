package com.codefun.pixelart.data.local

import android.graphics.Bitmap
import android.graphics.Typeface
import android.os.Build
import android.os.Parcel
import android.os.Parcelable
import androidx.annotation.RequiresApi

data class WheelSpinData(
    val text: String,
    val textColor: Int,
    val backgroundColor: Int,
    val textFontTypeface: Typeface? = null,
    val icon: Bitmap? = null,
    val iconURL: String? = null
) : Parcelable {

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    constructor(parcel: Parcel) : this(
        parcel.readString() ?: "",
        parcel.readInt(),
        parcel.readInt(),
        readTypeface(parcel),
        parcel.readParcelable(Bitmap::class.java.classLoader, Bitmap::class.java),
        parcel.readString()
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(text)
        parcel.writeInt(textColor)
        parcel.writeInt(backgroundColor)
        writeTypeface(parcel, textFontTypeface)
        parcel.writeParcelable(icon, flags)
        parcel.writeString(iconURL)
    }

    override fun describeContents(): Int = 0

    companion object CREATOR : Parcelable.Creator<WheelSpinData> {
        @RequiresApi(Build.VERSION_CODES.TIRAMISU)
        override fun createFromParcel(parcel: Parcel): WheelSpinData {
            return WheelSpinData(parcel)
        }

        override fun newArray(size: Int): Array<WheelSpinData?> {
            return arrayOfNulls(size)
        }

        private fun writeTypeface(parcel: Parcel, typeface: Typeface?) {
            if (typeface != null) {
                parcel.writeInt(1) // flag tồn tại
                parcel.writeString(typeface.toString()) // lưu dạng string (hoặc có thể lưu style)
            } else {
                parcel.writeInt(0)
            }
        }

        private fun readTypeface(parcel: Parcel): Typeface? {
            return if (parcel.readInt() == 1) {
                Typeface.create(parcel.readString(), Typeface.NORMAL)
            } else null
        }
    }
}
