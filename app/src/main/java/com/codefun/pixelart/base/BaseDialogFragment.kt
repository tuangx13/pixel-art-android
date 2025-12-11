package com.codefun.pixelart.base

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.DialogFragment
import androidx.viewbinding.ViewBinding
import com.codefun.pixelart.R
import com.codefun.pixelart.customView.dialog.ProgressDialog
import com.codefun.pixelart.utils.EventObserver
import com.codefun.pixelart.utils.reflexViewBinding

abstract class BaseDialogFragment<VB : ViewBinding, VM : BaseViewModel> : DialogFragment(),
    BaseView {
    abstract val viewModel: VM
    lateinit var binding: VB

    override fun provideContext(): Context? = requireContext()
    override fun provideRootView(): View? = view
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.DialogTheme)
    }

    private val progressDialog by lazy {
        ProgressDialog(requireContext())
    }

    override fun provideLoading(): ProgressDialog? = progressDialog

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
        initData()
        initView()
        initObserver()
    }

    override fun initData() = Unit

    /**
     *  Set up UI of tool bar , recycle view , button etc....
     * */
    override fun initView() {
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    val consumed = onBackPressed()
                    if (!consumed) {
                        isEnabled = false
                        activity?.onBackPressedDispatcher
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
            if (isLoading) {
                showLoading()
            } else {
                hideLoading()
            }
        }

        viewModel.errorResult.observe(viewLifecycleOwner, EventObserver {
            getMainActivity()?.handleErrorResult(it)
        })
    }

    protected open fun onBackPressed() = false
}