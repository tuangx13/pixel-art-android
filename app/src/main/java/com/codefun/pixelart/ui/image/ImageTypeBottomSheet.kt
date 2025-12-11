package com.codefun.pixelart.ui.image

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.fragment.app.viewModels
import com.codefun.pixelart.base.BaseBottomSheetDialogFragment
import com.codefun.pixelart.databinding.BottomsheetImageTypeBinding
import com.sangcomz.fishbun.FishBun
import com.sangcomz.fishbun.FishBun.Companion.INTENT_PATH
import com.sangcomz.fishbun.adapter.image.impl.GlideAdapter
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseActivity
import com.codefun.pixelart.customView.dialog.ProgressDialog
import com.codefun.pixelart.data.local.AppPreferences
import com.codefun.pixelart.ui.MainActivity
import com.codefun.pixelart.utils.safeOnClick
import com.codefun.pixelart.ui.image.cameraX.CameraXActivity
import com.codefun.pixelart.ui.image.cameraX.CameraXActivity.Companion.IMAGE_URI
import com.codefun.pixelart.utils.Constant
import com.codefun.pixelart.utils.Constant.CLICK
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ImageTypeBottomSheet(
    private var isMultiSelect: Boolean = false,
    private var maxSelection: Int = 1,
    private var onImageSelect: ((Uri) -> Unit)? = null,
    private var onMultiImageSelect: ((ArrayList<Uri>) -> Unit)? = null,
    private var onCancelListener: (() -> Unit)? = null
) : BaseBottomSheetDialogFragment<BottomsheetImageTypeBinding, ImageTypeViewModel>() {
    override val viewModel: ImageTypeViewModel by viewModels()
    private val progressDialog by lazy {
        ProgressDialog(requireContext())
    }

    override fun provideLoading(): ProgressDialog? = progressDialog

    override fun initView() {
        super.initView()

        binding.ivClose.safeOnClick {
            (activity as MainActivity).turnOnAndOffSound(AppPreferences.isEnableSound)
            dismiss()
        }

        binding.llCamera.safeOnClick {
            (activity as MainActivity).turnOnAndOffSound(AppPreferences.isEnableSound)
            requestPermission(permissions = arrayOf(
                Manifest.permission.CAMERA
            ), onPermissionGranted = {
                takePhotoFromCamera()
            }, onPermissionDenied = {})
        }

        binding.llGallery.safeOnClick {
            (activity as MainActivity).turnOnAndOffSound(AppPreferences.isEnableSound)
            requestPermission(getPermissionType(),
                onPermissionGranted = {
                    pickImageFromGallery()
                }, onPermissionDenied = {})
        }
    }

    /**
     * Pick image from gallery
     * */
    private fun pickImageFromGallery() {
        FishBun.with(this).setImageAdapter(GlideAdapter()).apply {
            if (!isMultiSelect) {
                setMaxCount(1)
                setReachLimitAutomaticClose(true)
            } else {
                setIsShowCount(true)
                setMaxCount(maxSelection)
            }
            setPickerSpanCount(PICKER_SPAN_COUNT)
                .setButtonInAlbumActivity(true)
                .setAllViewTitle(getString(R.string.all))
                .setIsUseDetailView(false)
                .setActionBarColor(
                    requireContext().getColor(R.color.main_color),
                    requireContext().getColor(R.color.main_color)
                )
                .setActionBarTitle(getString(R.string.choose_image))
                .textOnImagesSelectionLimitReached(getString(R.string.max_image))
                .textOnNothingSelected(getString(R.string.not_selected_image))
                .setSelectCircleStrokeColor(requireContext().getColor(R.color.main_color))
                .startAlbumWithOnActivityResult(FishBun.FISHBUN_REQUEST_CODE)
        }
    }

    /**
     * Pick image from camera
     * */
    private fun takePhotoFromCamera() {
        val intent = Intent(requireActivity(), CameraXActivity::class.java)
        startActivityForResult(intent, REQUEST_CODE_IMAGE_CAMERA)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        try {
            if (resultCode == Activity.RESULT_OK) {
                when (requestCode) {
                    REQUEST_CODE_IMAGE_CAMERA -> handleReceiveImageFromCamera(data)
                    FishBun.FISHBUN_REQUEST_CODE -> handleReceiveImageFromGallery(data)
                }
            }
            if (resultCode == Activity.RESULT_CANCELED) {
                when (requestCode) {
                    REQUEST_CODE_IMAGE_CAMERA -> onCancelListener?.invoke()
                    FishBun.FISHBUN_REQUEST_CODE -> onCancelListener?.invoke()
                }
            }
        } catch (e: Exception) {
            Toast.makeText(
                requireContext(),
                "Something went wrong : ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    /**
     *  Handle receiver data image from camera
     * */
    private fun handleReceiveImageFromCamera(data: Intent?) {
        data?.getParcelableExtra<Uri>(IMAGE_URI)?.let { returnedUri ->
            if (!isMultiSelect) {
                onImageSelect?.invoke(returnedUri)
            } else {
                onMultiImageSelect?.invoke(arrayListOf(returnedUri))
            }
            dismissAllowingStateLoss()
        }
    }

    /**
     *  Handle receiver data image from gallery
     * */
    private fun handleReceiveImageFromGallery(data: Intent?) {
        val listImageChooser = data?.getParcelableArrayListExtra<Uri>(INTENT_PATH)
        listImageChooser?.let {
            if (isMultiSelect) {
                onMultiImageSelect?.invoke(it)
            } else {
                listImageChooser.getOrNull(0)
                    ?.let { uri -> onImageSelect?.invoke(uri) }
            }
        }
        dismissAllowingStateLoss()
    }

    override fun onResume() {
        super.onResume()
        (activity as BaseActivity<*,*>).turnOnAndOffMusic(AppPreferences.isEnableMusic)
    }

    override fun onStop() {
        super.onStop()
        (activity as BaseActivity<*,*>).turnOnAndOffMusic(false)
    }

    /**
     * get permission type based on the device OS version
     */
    private fun getPermissionType(): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        }
    }

    companion object {
        const val PICKER_SPAN_COUNT = 3
        const val REQUEST_CODE_IMAGE_CAMERA = 9999
    }
}