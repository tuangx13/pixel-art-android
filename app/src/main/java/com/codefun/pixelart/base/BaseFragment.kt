package com.codefun.pixelart.base

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.viewbinding.ViewBinding
import com.codefun.pixelart.customView.dialog.ProgressDialog
import com.codefun.pixelart.model.EdgeToEdgePaddingFlags
import com.codefun.pixelart.utils.BindingReflex.reflexViewBinding
import com.codefun.pixelart.utils.EventObserver
import com.codefun.pixelart.utils.LogUtils

abstract class BaseFragment<VB : ViewBinding ,VM : BaseViewModel> : Fragment(), BaseView {
    abstract val viewModel : VM
    lateinit var binding: VB

    override fun provideContext(): Context? = requireContext()

    override fun provideRootView(): View? = view

    private val progressDialog by lazy {
        ProgressDialog(requireContext())
    }

    override fun provideLoading(): ProgressDialog? = progressDialog
    /**
     * Default padding on all 4 sides on android 15 and above
     * */
    open fun getEdgeToEdgePaddingFlags() = EdgeToEdgePaddingFlags()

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
        applyEdgeToEdgePaddingIfNeeded()
        initData()
        initView()
        initObserver()
    }

    override fun initData() = Unit

    override fun initView(){
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    val consumed = onBackPressed()
                    if (!consumed) {
                        isEnabled = false
                        activity?.onBackPressedDispatcher?.onBackPressed()
                    }
                }
            }
        )
    }

    /**
     *  Set up observer data from view model
     * */
    override fun initObserver(){
        viewModel.isLoading.observe(viewLifecycleOwner){ isLoading ->
            if (isLoading){
                showLoading()
            }else{
                hideLoading()
            }
        }

        viewModel.errorResult.observe(viewLifecycleOwner, EventObserver {
            getMainActivity()?.handleErrorResult(it)
        })
    }

    private fun applyEdgeToEdgePaddingIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return

        val flags = getEdgeToEdgePaddingFlags()
        val activityRootView = requireActivity().window.decorView.findViewById<View>(
            android.R.id.content
        )
        ViewCompat.setOnApplyWindowInsetsListener(activityRootView) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
                        or WindowInsetsCompat.Type.displayCutout()
                        or WindowInsetsCompat.Type.ime()
            )

            view.setPadding(
                if (flags.useLeftPadding) bars.left else 0,
                if (flags.useTopPadding) bars.top else 0,
                if (flags.useRightPadding) bars.right else 0,
                if (flags.useBottomPadding) bars.bottom else 0
            )
            insets
        }

        ViewCompat.requestApplyInsets(binding.root)
    }

    protected open fun onBackPressed() = false

    override fun onDestroyView() {
        super.onDestroyView()

        // Prevent memory leaks
        if (!this::binding.isInitialized) return
        // Optional: clear listeners here if any
    }
}