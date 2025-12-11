package com.codefun.pixelart.ui.home

import android.Manifest
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.viewModels
import com.codefun.pixelart.base.BaseFragment
import com.codefun.pixelart.customView.DateInputMask
import com.codefun.pixelart.databinding.FragmentHomeBinding
import com.codefun.pixelart.ui.image.ImageTypeBottomSheet
import com.codefun.pixelart.utils.LogUtils
import com.codefun.pixelart.utils.safeOnClick
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : BaseFragment<FragmentHomeBinding, HomeViewModel>() {

    override val viewModel: HomeViewModel by viewModels()
}