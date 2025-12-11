package com.codefun.pixelart.customView.bottomNavigation

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.core.view.isVisible
import androidx.fragment.app.FragmentActivity
import com.codefun.pixelart.R
import com.codefun.pixelart.databinding.LayoutBottomNavigationBinding
import com.codefun.pixelart.utils.MainEventDispatcher.listener

class BottomNavigationGradient @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private val binding =
        LayoutBottomNavigationBinding.inflate(LayoutInflater.from(context), this, true)

    private var selectedItemId: Int? = R.id.llLibrary

    private var listener: ((Int) -> Boolean)? = null
//    private var listener: OnNavigationItemSelectedListener? = null

    fun setOnNavigationItemSelectedListener(listener: (Int) -> Boolean) {
        this.listener = listener
    }

    /*    fun setOnNavigationItemSelectedListener(listener: OnNavigationItemSelectedListener) {
            this.listener = listener
        }*/

    /*    fun setOnNavigationItemSelectedListener(listener: (Int) -> Unit) {
            this.listener = object : OnNavigationItemSelectedListener {
                override fun onSelectedItem(itemId: Int) {
                    listener(itemId)
                }
            }
        }*/

    init {
        binding.llLibrary.performClick()
        // Ở đây bạn có thể set up event cho các item
        binding.llLibrary.setOnClickListener {
            val handled = listener?.invoke(R.id.llLibrary) ?: true
            if (handled && selectedItemId != R.id.llLibrary) {
                setSelectedItem(R.id.llLibrary)
            }
        }

        binding.llMyWork.setOnClickListener {
            val handled = listener?.invoke(R.id.llMyWork) ?: true
            if (handled && selectedItemId != R.id.llMyWork) {
                setSelectedItem(R.id.llMyWork)
            }
        }

        binding.llDailyPic.setOnClickListener {
            val handled = listener?.invoke(R.id.llDailyPic) ?: true
            if (handled && selectedItemId != R.id.llDailyPic) {
                setSelectedItem(R.id.llDailyPic)
            }
        }

        binding.llRank.setOnClickListener {
            val handled = listener?.invoke(R.id.llRank) ?: true
            if (handled && selectedItemId != R.id.llRank) {
                setSelectedItem(R.id.llRank)
            }
        }
    }

    /*    fun animateIndicatorTo(itemView: View) {
            val targetX = itemView.left.toFloat()
            binding.indicator.animate()
                .x(targetX)   // dịch chuyển theo trục X
                .setDuration(300) // thời gian animation
                .start()
        }*/

    /*    fun setSelectedItem(itemId: Int) {
            selectedItemId = itemId
            updateSelectedItemState()

            val targetView = when(itemId) {
                R.id.llLibrary -> binding.llLibrary
                R.id.llMyWork -> binding.llMyWork
                R.id.llDailyPic -> binding.llDailyPic
                R.id.llCreate -> binding.llCreate
                else -> null
            }

            targetView?.let { animateIndicatorTo(it) }
        }*/


    fun setSelectedItem(itemId: Int) {
        selectedItemId = itemId
        updateSelectedItemState()
        binding.llLibrary.isSelected = itemId == R.id.llLibrary
        binding.llMyWork.isSelected = itemId == R.id.llMyWork
        binding.llDailyPic.isSelected = itemId == R.id.llDailyPic
        binding.llRank.isSelected = itemId == R.id.llRank
    }

    fun getSelectedItemId(): Int? = selectedItemId

    fun updateSelectedItemState() {
        when (selectedItemId) {
            R.id.llLibrary -> {
                binding.tvLibrary.setColorGradient("#FDDA99", "#FDDA99")
                binding.tvLibrary.drawShadow(false)
                binding.tvLibrary.drawStroke(true)
                binding.tvLibrary.text = context.getString(R.string.library)
                binding.tvMyWork.setColorGradient("#893A26", "#893A26")
                binding.tvMyWork.drawShadow(false)
                binding.tvMyWork.drawStroke(false)
                binding.tvMyWork.text = context.getString(R.string.my_work)
                binding.tvDailyPic.setColorGradient("#893A26", "#893A26")
                binding.tvDailyPic.drawShadow(false)
                binding.tvDailyPic.drawStroke(false)
                binding.tvDailyPic.text = context.getString(R.string.daily_pic)
                binding.tvCreate.setColorGradient("#893A26", "#893A26")
                binding.tvCreate.drawShadow(false)
                binding.tvCreate.drawStroke(false)
                binding.tvCreate.text = context.getString(R.string.rank)
            }

            R.id.llMyWork -> {
                binding.tvLibrary.setColorGradient("#893A26", "#893A26")
                binding.tvLibrary.drawShadow(false)
                binding.tvLibrary.drawStroke(false)
                binding.tvLibrary.text = context.getString(R.string.library)
                binding.tvMyWork.setColorGradient("#FDDA99", "#FDDA99")
                binding.tvMyWork.drawShadow(false)
                binding.tvMyWork.drawStroke(true)
                binding.tvMyWork.text = context.getString(R.string.my_work)
                binding.tvDailyPic.setColorGradient("#893A26", "#893A26")
                binding.tvDailyPic.drawShadow(false)
                binding.tvDailyPic.drawStroke(false)
                binding.tvDailyPic.text = context.getString(R.string.daily_pic)
                binding.tvCreate.setColorGradient("#893A26", "#893A26")
                binding.tvCreate.drawShadow(false)
                binding.tvCreate.drawStroke(false)
                binding.tvCreate.text = context.getString(R.string.rank)
            }

            R.id.llDailyPic -> {
                binding.tvLibrary.setColorGradient("#893A26", "#893A26")
                binding.tvLibrary.drawShadow(false)
                binding.tvLibrary.drawStroke(false)
                binding.tvLibrary.text = context.getString(R.string.library)
                binding.tvMyWork.setColorGradient("#893A26", "#893A26")
                binding.tvMyWork.drawShadow(false)
                binding.tvMyWork.drawStroke(false)
                binding.tvMyWork.text = context.getString(R.string.my_work)
                binding.tvDailyPic.setColorGradient("#FDDA99", "#FDDA99")
                binding.tvDailyPic.drawShadow(false)
                binding.tvDailyPic.drawStroke(true)
                binding.tvDailyPic.text = context.getString(R.string.daily_pic)
                binding.tvCreate.setColorGradient("#893A26", "#893A26")
                binding.tvCreate.drawShadow(false)
                binding.tvCreate.drawStroke(false)
                binding.tvCreate.text = context.getString(R.string.rank)
            }

            R.id.llRank -> {
                binding.tvLibrary.setColorGradient("#893A26", "#893A26")
                binding.tvLibrary.drawShadow(false)
                binding.tvLibrary.drawStroke(false)
                binding.tvLibrary.text = context.getString(R.string.library)
                binding.tvMyWork.setColorGradient("#893A26", "#893A26")
                binding.tvMyWork.drawShadow(false)
                binding.tvMyWork.drawStroke(false)
                binding.tvMyWork.text = context.getString(R.string.my_work)
                binding.tvDailyPic.setColorGradient("#893A26", "#893A26")
                binding.tvDailyPic.drawShadow(false)
                binding.tvDailyPic.drawStroke(false)
                binding.tvDailyPic.text = context.getString(R.string.daily_pic)
                binding.tvCreate.setColorGradient("#FDDA99", "#FDDA99")
                binding.tvCreate.drawShadow(false)
                binding.tvCreate.drawStroke(true)
                binding.tvCreate.text = context.getString(R.string.rank)
            }
        }
    }

    fun initBannerAds(activity: FragmentActivity) {
        // Ads removed - method kept for compatibility
    }
}