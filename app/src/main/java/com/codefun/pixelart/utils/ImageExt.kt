package com.codefun.pixelart.utils

import android.graphics.drawable.Drawable
import android.widget.ImageView
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.codefun.pixelart.R

fun ImageView.loadImage(
    imagePath: String,
    imagePlaceholder: Drawable? = ContextCompat.getDrawable(context, R.drawable.ic_heart),
    requestOption: RequestOptions = RequestOptions().override(getScreenWidth(), getScreenHeight()),
    errorImage: Drawable? = ContextCompat.getDrawable(context, R.drawable.ic_heart)
) {
    Glide.with(context)
        .load(imagePath)
        .placeholder(imagePlaceholder)
        .apply(requestOption)
        .error(errorImage)
        .into((this))
}

fun ImageView.loadImage(
    imageDrawable: Int?,
    imagePlaceholder: Drawable? = ContextCompat.getDrawable(context, R.drawable.ic_heart),
    requestOption: RequestOptions = RequestOptions().override(getScreenWidth(), getScreenHeight()),
    errorImage: Drawable? = ContextCompat.getDrawable(context, R.drawable.ic_heart)
) {
    Glide.with(context)
        .load(imageDrawable)
        .placeholder(imagePlaceholder)
        .apply(requestOption)
        .error(errorImage)
        .into((this))
}