package com.codefun.pixelart.base

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.util.DisplayMetrics
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver.*
import android.widget.EditText
import androidx.activity.OnBackPressedCallback
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewbinding.ViewBinding
import com.codefun.pixelart.R
import com.codefun.pixelart.utils.EventObserver
import com.codefun.pixelart.utils.getScreenHeight
import com.codefun.pixelart.utils.getScreenWidth
import com.codefun.pixelart.utils.reflexViewBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

abstract class BaseBottomSheetDialogFragment<VB : ViewBinding, VM : BaseViewModel> :
    BottomSheetDialogFragment(),
    BaseView {
    abstract val viewModel: VM
    lateinit var binding: VB

    private var windowInsets: WindowInsetsCompat? = null

    override fun provideContext(): Context? = context
    override fun provideRootView(): View? = binding.root
    override fun getTheme(): Int = R.style.BottomSheetDialogTheme

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return object : BottomSheetDialog(requireContext(), theme) {
            override fun onCreate(savedInstanceState: Bundle?) {
                super.onCreate(savedInstanceState)
                setOnShowListener {
                    val bottomSheet =
                        findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
                    bottomSheet?.setBackgroundColor(Color.TRANSPARENT)
                }
            }

            override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
                val view: View? = currentFocus
                val ret = super.dispatchTouchEvent(ev)
                if (view is EditText) {
                    currentFocus?.let {
                        val w: View = it
                        val scrcoords = IntArray(2)
                        w.getLocationOnScreen(scrcoords)
                        val x: Float = ev.rawX + w.left - scrcoords[0]
                        val y: Float = ev.rawY + w.top - scrcoords[1]
                        if (ev.action == MotionEvent.ACTION_UP
                            && (x < w.left || x >= w.right || y < w.top || y > w.bottom)
                        ) {
                            hideKeyboard()
                        }
                    }
                }
                return ret
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = reflexViewBinding(javaClass, layoutInflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ViewCompat.setOnApplyWindowInsetsListener(
            view
        ) { _: View?, insets: WindowInsetsCompat ->
            windowInsets = insets
            insets
        }

        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    val consumed = onBackPressed()
                    if (!consumed) {
                        isEnabled = false
                        activity?.onBackPressed()
                    }
                }
            }
        )

        setupLayoutParams()
        initData()
        initView()
        initObserver()
    }

    override fun initData() = Unit

    override fun initView() {
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    val consumed = onBackPressed()
                    if (!consumed) {
                        isEnabled = false
                        activity?.onBackPressed()
                    }
                }
            }
        )
    }

    /**
     *  Set up observer data from view model
     * */
    override fun initObserver() {
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            if (isLoading) showLoading() else hideLoading()
        }

        viewModel.errorResult.observe(viewLifecycleOwner, EventObserver {
            getMainActivity()?.handleErrorResult(it)
        })
    }

    fun setHeightPercent(percentHeightDevice: Double = DEFAULT_HEIGHT) {
        binding.root.layoutParams.run {
            width = getScreenWidth()
            height = (getScreenHeight().toFloat() * percentHeightDevice).toInt()
        }
    }

    private fun setupLayoutParams() {
        dialog?.setOnShowListener {
            val bottomSheetDialog = it as BottomSheetDialog
            val bottomSheet =
                bottomSheetDialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)

            bottomSheet?.let { sheet ->
                // Bước 1: ép layout về WRAP_CONTENT
                sheet.layoutParams.height = ViewGroup.LayoutParams.WRAP_CONTENT
                sheet.requestLayout()

                // Bước 2: Đợi layout xong rồi mới áp dụng behavior
                sheet.viewTreeObserver.addOnGlobalLayoutListener(object : OnGlobalLayoutListener {
                    override fun onGlobalLayout() {
                        sheet.viewTreeObserver.removeOnGlobalLayoutListener(this)

                        BottomSheetBehavior.from(sheet).apply {
                            isDraggable = false
                            skipCollapsed = true
//                            state = BottomSheetBehavior.STATE_EXPANDED
                        }
                    }
                })
            }
        }
    }

    open fun getWindowHeight(): Int {
        val displayMetrics = DisplayMetrics()
        requireActivity().windowManager.defaultDisplay.getMetrics(displayMetrics)
        var height = displayMetrics.heightPixels
        windowInsets?.let {
            height += it.getInsets(WindowInsetsCompat.Type.systemBars()).top
            height += it.getInsets(WindowInsetsCompat.Type.systemBars()).bottom
        }
        return height
    }

    protected fun setCancelable() {
        isCancelable = false
        dialog?.setOnKeyListener { dialog, keyCode, _ ->
            if (keyCode == KeyEvent.KEYCODE_BACK) {
                dialog.dismiss()
            }
            true
        }

        // handle touching outside of the dialog
        val touchOutsideView =
            dialog?.window?.decorView?.findViewById<View>(com.google.android.material.R.id.touch_outside)
        touchOutsideView?.setOnClickListener { null }
    }

    protected open fun onBackPressed() = false

    override fun onDestroyView() {
        hideLoading()
        super.onDestroyView()
    }

    companion object {
        const val DEFAULT_HEIGHT = 0.9
    }
}