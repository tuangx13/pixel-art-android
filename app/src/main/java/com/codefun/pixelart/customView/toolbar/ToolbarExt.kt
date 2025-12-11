package com.codefun.pixelart.customView.toolbar

import android.content.Context
import android.content.res.TypedArray
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.EditText
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.isVisible
import androidx.navigation.findNavController
import com.codefun.pixelart.R
import com.codefun.pixelart.databinding.LayoutToolbarExtBinding

class ToolbarExt(context: Context, private var attrs: AttributeSet) :
    ConstraintLayout(context, attrs) {

    private var binding: LayoutToolbarExtBinding

    var onClickBack : (() -> Unit)? = null

    init {
        binding = LayoutToolbarExtBinding.inflate(LayoutInflater.from(context), this, true)
        initView()
    }

    private fun initView() {
        val typedArray: TypedArray = context
            .obtainStyledAttributes(attrs, R.styleable.ToolbarExt)

        val title = typedArray.getString(R.styleable.ToolbarExt_toolbarTitle)
        val isShowSearch = typedArray.getBoolean(R.styleable.ToolbarExt_toolbarShowSearch,false)

        binding.run {
            setTitle(title)
            showSearchLayout(isShowSearch)

            ivBack.setOnClickListener {
                onClickBack?.invoke() ?: kotlin.run { findNavController().popBackStack() }
            }

        }

        typedArray.recycle()
    }

    fun showSearchLayout(isShowing : Boolean = false){
        binding.llSearching.isVisible = isShowing
    }

    fun setTitle(title : String?){
        title?.let {
            binding.txtTitle.text = it
        }
    }

    fun getEdittextSearch() : EditText = binding.input
}

