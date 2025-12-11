package com.codefun.pixelart.base

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.viewbinding.ViewBinding
import com.akexorcist.localizationactivity.ui.LocalizationActivity
import com.codefun.pixelart.R
import com.codefun.pixelart.customView.dialog.ProgressDialog
import com.codefun.pixelart.data.local.AppPreferences
import com.codefun.pixelart.utils.play
import com.codefun.pixelart.utils.playSound
import com.codefun.pixelart.utils.reflexViewBinding
import androidx.core.graphics.ColorUtils
import androidx.core.view.ViewCompat
import com.gun0912.tedpermission.provider.TedPermissionProvider.context

abstract class BaseActivity<VB : ViewBinding,VM : BaseViewModel> : LocalizationActivity(),BaseView {
    abstract val viewModel: VM
    lateinit var binding: VB

    private lateinit var insetsController: WindowInsetsControllerCompat

    private val progressDialog by lazy {
        ProgressDialog(this)
    }

    override fun provideContext(): Context? = this
    override fun provideRootView(): View? = binding.root

    override fun provideLoading(): ProgressDialog? = progressDialog

    private var mediaPlayer: MediaPlayer? = null

    private var soundPool: SoundPool? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        binding = reflexViewBinding(javaClass, layoutInflater)
        setContentView(binding.root)
        setUpMediaPlayer()
        ensureSoundPool()
        initData()
        initView()
        turnOnAndOffMusic(AppPreferences.isEnableMusic)
        // Hiển thị status bar bình thường, nội dung không bị tràn đè lên
        WindowCompat.setDecorFitsSystemWindows(window, true)

        val decorView = window.decorView
        insetsController = WindowInsetsControllerCompat(window, decorView).apply {
            // “Immersive sticky”: vuốt mép để hiện tạm, tự ẩn lại
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        initObserver()
    }

    fun setColorStatusBar(color: Int, hideStatusBar: Boolean = true) {
        if (hideStatusBar) {
            // Ẩn thanh trạng thái nhưng vẫn đổ màu lên nó
            hideStatusBarIconsWithColor(color)
        } else {
            // Cách cũ: hiển thị thanh trạng thái bình thường với màu
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
            window.clearFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS)
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            val resolvedColor = ContextCompat.getColor(this, color)
            window.statusBarColor = resolvedColor

            // Tự động chuyển màu icon status bar (đen/trắng) theo độ sáng nền
            val isLightBackground = ColorUtils.calculateLuminance(resolvedColor) > 0.5
            insetsController.isAppearanceLightStatusBars = isLightBackground

            // Đảm bảo nội dung không bị tràn đè lên thanh trạng thái
            WindowCompat.setDecorFitsSystemWindows(window, true)
        }
    }



    private fun hideSystemBars() {
        insetsController.hide(WindowInsetsCompat.Type.systemBars())
        // Nếu muốn ẩn cả thanh điều hướng nhưng giữ status bar:
        // insetsController.hide(WindowInsetsCompat.Type.navigationBars())
    }

    private fun showSystemBars() {
        insetsController.show(WindowInsetsCompat.Type.systemBars())
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
    }
    /**
     * Ẩn các icon trên thanh trạng thái nhưng vẫn giữ màu nền (Android 11+)
     */
    fun hideStatusBarIconsWithColor(color: Int) {
        // Đặt màu cho thanh trạng thái
        window.statusBarColor = ContextCompat.getColor(this, color)

        // Ẩn các icon trên thanh trạng thái
        insetsController.hide(WindowInsetsCompat.Type.statusBars())

        // Nhưng vẫn giữ không gian của thanh trạng thái
        WindowCompat.setDecorFitsSystemWindows(window, true)

        // Thêm padding cho root view để tránh nội dung bị che khuất
        val rootView = window.decorView.findViewById<View>(android.R.id.content)
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { view, windowInsets ->
            val statusBarHeight = windowInsets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            view.setPadding(0, statusBarHeight, 0, 0)
            WindowInsetsCompat.CONSUMED
        }
    }



    /**
     *  Get visible fragment
     * */
    fun getVisibleFragment(): Fragment? {
        val navHostFragment = supportFragmentManager.fragments.first()
        navHostFragment.childFragmentManager.fragments.forEach { fragment ->
            if (fragment.isVisible) {
                return fragment
            }
        }
        return null
    }

    override fun initData() = Unit
    override fun initView() = Unit
    override fun initObserver() = Unit

    open fun fullScreenCall() {
        //for new api versions.
        val decorView: View = window.decorView
        val uiOptions: Int =
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        decorView.systemUiVisibility = uiOptions
    }

    fun turnOnAndOffMusic(isTurnOn: Boolean) {
        if (isTurnOn) {
            val musicId = resources.getIdentifier("background_music", "raw", packageName)
            mediaPlayer!!.play(this, musicId) {}
        } else {
            mediaPlayer?.stop()
        }
    }

    fun turnOnAndOffSound(isTurnOn: Boolean) {
        if (isTurnOn) {
            // Preload sounds once
            soundPool!!.setOnLoadCompleteListener { _, _, _ ->
                // Mark ready after any load completes; all files are small and load almost instantly
                soundPool?.playSound(AppPreferences.soundIdClick)
            }
        } else {
            soundPool?.stop(AppPreferences.soundIdClick)
/*            soundPool?.release()
            soundPool = null*/
        }
    }

    private fun setUpMediaPlayer() {
        mediaPlayer = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes
                    .Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            isLooping = false
        }
    }

    private fun ensureSoundPool() {
        if (soundPool != null) return

        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(5)
            .setAudioAttributes(attributes)
            .build()

        val id = soundPool!!.load(context, R.raw.click_sound, 1)
        AppPreferences.soundIdClick = id
    }

    override fun onStop() {
        super.onStop()
        mediaPlayer?.stop()
        soundPool?.stop(AppPreferences.soundIdClick)
    }

    override fun onPause() {
        super.onPause()
        mediaPlayer?.stop()
        soundPool?.stop(AppPreferences.soundIdClick)
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        soundPool?.release()
    }
}