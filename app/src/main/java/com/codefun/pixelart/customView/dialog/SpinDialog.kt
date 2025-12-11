package com.codefun.pixelart.customView.dialog

import android.app.AlertDialog
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.InsetDrawable
import android.os.CountDownTimer
import android.view.LayoutInflater
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.toColorInt
import com.codefun.pixelart.R
import com.codefun.pixelart.customView.constant.RotationStatus
import com.codefun.pixelart.data.local.WheelData
import com.codefun.pixelart.databinding.DialogSpinBinding
import com.codefun.pixelart.model.ConfigResponse
import com.codefun.pixelart.model.ProbabilitiesResponse
import com.codefun.pixelart.utils.safeOnClick
import com.codefun.pixelart.utils.toPixel
import androidx.core.graphics.drawable.toDrawable
import com.codefun.pixelart.customView.LuckyWheelView

class SpinDialog(
    private var context: Context,
    private var isCancelAble: Boolean = false,
    private var cooldownRemaining: Long = 0L,
    private var config: ConfigResponse? = null,
    private var probabilities: ProbabilitiesResponse? = null,
    private var textFinishProcess: String? = null,
    private var textUnlockProcess: String? = null,
    private var onClaimClick: (() -> Unit)? = null,
    private var onRotateWheel: ((LuckyWheelView) -> Unit)? = null,
    private var onCancelClick: (() -> Unit)? = null,
    private var onCompleted: ((String) -> Unit)? = null,
) {
    private val alertDialog: AlertDialog by lazy {
        initAlertDialog()
    }

    private var countDownTimer: CountDownTimer? = null
    private fun initAlertDialog(): AlertDialog {
        val binding = DialogSpinBinding.inflate(LayoutInflater.from(context))
        val builder = AlertDialog.Builder(context).setView(binding.root)
        val inset = InsetDrawable(Color.TRANSPARENT.toDrawable(), 10f.toPixel().toInt())

        return builder.create().apply {
            window?.setBackgroundDrawable(inset)


            binding.run {
                tvFree.setColorGradient("#FFFFFF", "#FFFFFF")
                tvFree.drawShadow(false)
                tvDialogSetting.setColorGradient("#FEE3B1", "#FEE3B1")
                tvDialogSetting.isTextAllCaps(true)
                tvFree.isTextAllCaps(true)
                tvFree.text = context.getString(R.string.free)
                tvDialogSetting.text = context.getString(R.string.lucky_spin)

//                luckyWheelView.setSpinInfo(config = config, properties = probabilities)

                luckyWheelView.drawItemSeparator(false)
                /*                luckyWheelView.setWheelItemSeparatorColor(
                                    separatorColor
                                )*/

                luckyWheelView.drawWheelStroke(true)
                luckyWheelView.setWheelStrokeThickness(45F)
                luckyWheelView.setWheelStrokeColor(
                    strokeColorList
                )

                luckyWheelView.setWheelCenterTextColor(
                    backgroundColorList
                )

                luckyWheelView.setUseRandomCornerPointsColor(false)
                luckyWheelView.setCornerPointsColor(
                    pointColorList
                )

                luckyWheelView.drawCornerPoints(true)

//                luckyWheelView.setWheelData(wheelData = getWheelData())
                luckyWheelView.setSpinInfo(config = config, properties = probabilities)

                luckyWheelView.setRotationCompleteListener { wheelData ->
                    // do something with winner wheel data
                    onCompleted?.invoke(wheelData.text)
                }

                luckyWheelView.setRotationStatusListener { status ->
                    when (status) {
                        RotationStatus.ROTATING -> {

                        }

                        RotationStatus.IDLE -> { // do something
                        }

                        RotationStatus.COMPLETED -> { // do something
                        }

                        RotationStatus.CANCELED -> { // do something
                        }
                    }
                }

                // Xử lý nút quay
                /*                if (cooldownRemaining > 0) {
                                    // Đang trong cooldown: ẩn nút quay/hiện text đếm ngược
                                    binding.tvTimeCount.text = "1 ticket after 06:00:00"
                                    btnRotate.safeOnClick {
                                        onRotateWheel?.invoke(luckyWheelView)
                                    }
                                    startDialogCountdown(binding) // Bắt đầu đếm ngược trong dialog
                                } else {
                                    btnRotate.safeOnClick {
                                        onRotateWheel?.invoke(luckyWheelView)
                                    }
                                }*/

                btnRotate.safeOnClick {
                    onRotateWheel?.invoke(luckyWheelView)
                }

                ivClose.safeOnClick {
                    dismiss()
                    onCancelClick?.invoke()
                }

                setCancelable(isCancelAble)
                setOnDismissListener { onCancelClick?.invoke() }

            }
        }
    }

    private fun startDialogCountdown(binding: DialogSpinBinding) {
        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer(cooldownRemaining, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                binding.tvTimeCount.text = "1 ticket after ${formatTime(millisUntilFinished)}"
            }

            override fun onFinish() {
                binding.tvTimeCount.text = "1 ticket after 00:00:00"
                binding.btnRotate.safeOnClick {
                    onRotateWheel?.invoke(binding.luckyWheelView)
                }
            }
        }.start()
    }

    // Hàm format thời gian (HH:mm:ss)
    private fun formatTime(millis: Long): String {
        // Chuyển miligiây sang tổng số giây
        val totalSeconds = millis / 1000

        // Tính Giờ (HH)
        val hours = totalSeconds / 3600

        // Tính Phút (mm)
        val minutes = (totalSeconds % 3600) / 60

        // Tính Giây (ss)
        val seconds = totalSeconds % 60

        // Định dạng chuỗi theo HH:mm:ss
        // %02d đảm bảo có 2 chữ số (ví dụ: 5 giây -> 05)
        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }


    fun show() {
        if (!alertDialog.isShowing) {
            alertDialog.show()
            alertDialog.window?.decorView?.systemUiVisibility =
                (android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or android.view.View.SYSTEM_UI_FLAG_FULLSCREEN
                        or android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        }
    }

    fun dismiss() {
        countDownTimer?.cancel()
        if (alertDialog.isShowing) {
            alertDialog.dismiss()
        }
    }

    private val backgroundColorList = intArrayOf(
        "#FFD54F".toColorInt(),
        "#FFF2D9".toColorInt(),
    )

    private val separatorColor = intArrayOf(
        Color.GRAY,
    )

    private val pointColorList = intArrayOf(
        Color.WHITE,
        "#FF6F61".toColorInt(),
    )

    private val strokeColorList = intArrayOf(
        "#FFD488".toColorInt(),
    )

    private val textColorList = intArrayOf(
        "#F72501".toColorInt(),
    )

    private fun getWheelData(): ArrayList<WheelData> {
        val dummyWheelData = ArrayList<WheelData>()
        dummyWheelData.add(
            WheelData(
                "x2",
                textColorList,
                backgroundColor = backgroundColorList,
                textFontTypeface = ResourcesCompat.getFont(context, R.font.pay_tone_one)!!,
                icon = BitmapFactory.decodeResource(context.resources, R.drawable.ic_clean)
            )
        )
        dummyWheelData.add(
            WheelData(
                "x1",
                textColorList,
                backgroundColor = backgroundColorList,
                textFontTypeface = ResourcesCompat.getFont(context, R.font.pay_tone_one)!!,
                icon = BitmapFactory.decodeResource(context.resources, R.drawable.ic_bomb)
            )
        )
        dummyWheelData.add(
            WheelData(
                "x2",
                textColorList,
                backgroundColor = backgroundColorList,
                textFontTypeface = ResourcesCompat.getFont(context, R.font.pay_tone_one)!!,
                icon = BitmapFactory.decodeResource(context.resources, R.drawable.ic_clean)
            )
        )
        dummyWheelData.add(
            WheelData(
                "x1",
                textColorList,
                backgroundColor = backgroundColorList,
                textFontTypeface = ResourcesCompat.getFont(context, R.font.pay_tone_one)!!,
                icon = BitmapFactory.decodeResource(context.resources, R.drawable.ic_bomb)
            )
        )
        dummyWheelData.add(
            WheelData(
                "x2",
                textColorList,
                backgroundColor = backgroundColorList,
                textFontTypeface = ResourcesCompat.getFont(context, R.font.pay_tone_one)!!,
                icon = BitmapFactory.decodeResource(context.resources, R.drawable.ic_clean)
            )
        )
        dummyWheelData.add(
            WheelData(
                "x1",
                textColorList,
                backgroundColor = backgroundColorList,
                textFontTypeface = ResourcesCompat.getFont(context, R.font.pay_tone_one)!!,
                icon = BitmapFactory.decodeResource(context.resources, R.drawable.ic_bomb)
            )
        )
        dummyWheelData.add(
            WheelData(
                "x2",
                textColorList,
                backgroundColor = backgroundColorList,
                textFontTypeface = ResourcesCompat.getFont(context, R.font.pay_tone_one)!!,
                icon = BitmapFactory.decodeResource(context.resources, R.drawable.ic_clean)
            )
        )
        dummyWheelData.add(
            WheelData(
                "x1",
                textColorList,
                backgroundColor = backgroundColorList,
                textFontTypeface = ResourcesCompat.getFont(context, R.font.pay_tone_one)!!,
                icon = BitmapFactory.decodeResource(context.resources, R.drawable.ic_bomb)
            )
        )
        dummyWheelData.add(
            WheelData(
                "x2",
                textColorList,
                backgroundColor = backgroundColorList,
                textFontTypeface = ResourcesCompat.getFont(context, R.font.pay_tone_one)!!,
                icon = BitmapFactory.decodeResource(context.resources, R.drawable.ic_clean)
            )
        )
        dummyWheelData.add(
            WheelData(
                "x1",
                textColorList,
                backgroundColor = backgroundColorList,
                textFontTypeface = ResourcesCompat.getFont(context, R.font.pay_tone_one)!!,
                icon = BitmapFactory.decodeResource(context.resources, R.drawable.ic_bomb)
            )
        )
        /* (0..7).forEach {
             val item = WheelData(
                 text = "Item\n#${it + 1}",
                 textColor = intArrayOf(
                     textColorList[Random.nextInt(8)],
                 ),
                 backgroundColor = intArrayOf(
                     backgroundColorList[Random.nextInt(8)],
                 ),
                 icon = BitmapFactory.decodeResource(context.resources, R.drawable.favorite_24dp),
             )
             dummyWheelData.add(item)
         }*/
        return dummyWheelData
    }
}