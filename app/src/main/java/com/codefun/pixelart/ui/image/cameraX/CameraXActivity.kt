package com.codefun.pixelart.ui.image.cameraX

import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.viewModels
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.codefun.pixelart.base.BaseActivity
import com.codefun.pixelart.base.BaseViewModel
import com.codefun.pixelart.data.local.AppPreferences
import com.codefun.pixelart.databinding.ActivityCameraBinding
import com.codefun.pixelart.ui.MainActivity
import com.codefun.pixelart.utils.Constant
import com.codefun.pixelart.utils.Constant.CLICK
import com.codefun.pixelart.utils.LogUtils
import com.codefun.pixelart.utils.createProgressDrawable
import com.codefun.pixelart.utils.safeOnClick
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@AndroidEntryPoint
class CameraXActivity : BaseActivity<ActivityCameraBinding, BaseViewModel>() {
    override val viewModel: BaseViewModel by viewModels()

    private var imageCapture: ImageCapture? = null
    private lateinit var cameraExecutor: ExecutorService
    private var imageUri: Uri? = null

    override fun initView() {
        binding.btnCameraCapture.safeOnClick {
            turnOnAndOffSound(AppPreferences.isEnableSound)
            takePhoto()
        }

        binding.btnTryAgain.safeOnClick {
            turnOnAndOffSound(AppPreferences.isEnableSound)
            showLayoutCameraX()
        }

        binding.btnAccept.safeOnClick {
            turnOnAndOffSound(AppPreferences.isEnableSound)
            acceptImage()
        }

        cameraExecutor = Executors.newSingleThreadExecutor()
        startCamera()
    }

    private fun displayPreviewImage(imageUri: Uri) {
        showLayoutPreviewImage()
        Glide.with(this)
            .load(imageUri)
            .placeholder(createProgressDrawable())
            .apply(RequestOptions.centerCropTransform())
            .into((binding.imgPreview))
    }

    private fun showLayoutCameraX() {
        binding.run {
            btnCameraCapture.isEnabled = true
            viewCamera.isVisible = true
            btnCameraCapture.isVisible = true
            btnAccept.isVisible = false
            btnTryAgain.isVisible = false
        }
    }

    private fun showLayoutPreviewImage() {
        binding.run {
            viewCamera.isVisible = false
            btnCameraCapture.isVisible = false
            btnAccept.isVisible = true
            btnTryAgain.isVisible = true
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder()
                .build()
                .also {
                    it.setSurfaceProvider(binding.viewCamera.surfaceProvider)
                }

            imageCapture = ImageCapture.Builder()
                .build()

            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                // Unbind use cases before rebinding
                cameraProvider.unbindAll()
                // Bind use cases to camera
                cameraProvider.bindToLifecycle(
                    this, cameraSelector, preview, imageCapture
                )

            } catch (exc: Exception) {
                LogUtils.e( "Use case binding failed")
            }

        }, ContextCompat.getMainExecutor(this))
    }

    private fun takePhoto() {
        binding.btnCameraCapture.isEnabled = false
        val imageCapture = imageCapture ?: return
        val imageContentValue = provideContentValues()
        val outputOptions = ImageCapture.OutputFileOptions.Builder(
                contentResolver,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                imageContentValue
        ).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {
                override fun onError(exc: ImageCaptureException) {
                    LogUtils.e("Photo capture failed: ${exc.message}")
                }

                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    imageUri = output.savedUri
                    imageUri?.let { uri ->
                        displayPreviewImage(uri)
                    }
                }
            })
    }

    private fun provideContentValues(): ContentValues {
        val imageName = SimpleDateFormat(FILENAME_FORMAT, Locale.US).format(System.currentTimeMillis()) + ".jpg"
        val folderName = "MAB"
        val contentValues = ContentValues()

        if (Build.VERSION.SDK_INT >= 29) {
            with(contentValues){
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(MediaStore.Images.Media.DISPLAY_NAME, imageName)
                put(MediaStore.Images.Media.DATE_ADDED, System.currentTimeMillis() / 1000)
                put(MediaStore.Images.Media.DATE_TAKEN, System.currentTimeMillis())
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/" + folderName)
            }
        } else {
            createFolderIfNotExist()
            val path = Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_PICTURES
            ).toString() + "/" + folderName + "/" + imageName
            contentValues.put(MediaStore.Images.Media.DATA, path)
        }

        return contentValues
    }

    private fun acceptImage() {
        val returnIntent = Intent()
        returnIntent.putExtra(IMAGE_URI, imageUri)
        setResult(RESULT_OK, returnIntent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }

    companion object {
        const val IMAGE_URI = "ImageUri"
        private const val FILENAME_FORMAT = "yyyy-MM-dd-HH-mm-ss-SSS"
    }

    private fun createFolderIfNotExist() {
        val file = File(
            Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_PICTURES
            ).toString() + "/" + "Mab"
        )
        if (!file.exists()) {
            if (!file.mkdir()) {
               //"Folder Create -> Failure"
            } else {
               //"Folder Create -> Success"
            }
        }
    }

}