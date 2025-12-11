package com.codefun.pixelart.ui

import android.view.MotionEvent
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseActivity
import com.codefun.pixelart.customView.LuckyWheelView
import com.codefun.pixelart.data.local.AppPreferences
import com.codefun.pixelart.data.local.AppPreferences.freeSpinsLeft
import com.codefun.pixelart.databinding.ActivityMainBinding
import com.codefun.pixelart.model.Result
import com.codefun.pixelart.model.Result.Code.ERROR_NETWORK_CONNECTION
import com.codefun.pixelart.model.SettingRequest
import com.codefun.pixelart.model.SpinRequest
import com.codefun.pixelart.ui.dailypic.DailyPicFragment
import com.codefun.pixelart.ui.library.LibraryFragment
import com.codefun.pixelart.ui.mywork.MyWorkFragment
import com.codefun.pixelart.ui.rank.RankFragment
import com.codefun.pixelart.ui.shop.ShopDialog
import com.codefun.pixelart.utils.DeepLink.DEEPLINK_COLORING
import com.codefun.pixelart.utils.DeepLink.DEEPLINK_CREATE
import com.codefun.pixelart.utils.DeepLink.DEEPLINK_DAILY_PIC
import com.codefun.pixelart.utils.DeepLink.DEEPLINK_HOME
import com.codefun.pixelart.utils.DeepLink.DEEPLINK_LANGUAGE
import com.codefun.pixelart.utils.DeepLink.DEEPLINK_LIBRARY
import com.codefun.pixelart.utils.DeepLink.DEEPLINK_LOGIN
import com.codefun.pixelart.utils.DeepLink.DEEPLINK_MY_WORK
import com.codefun.pixelart.utils.EventObserver
import com.codefun.pixelart.utils.LogUtils
import com.codefun.pixelart.utils.MainEvent
import com.codefun.pixelart.utils.MainEventDispatcher
import com.codefun.pixelart.utils.navigateAndRemoveAllStack
import com.codefun.pixelart.utils.orZero
import com.codefun.pixelart.utils.safeOnClick
import com.codefun.pixelart.utils.showDailyDialog
import com.codefun.pixelart.utils.showFailDialog
import com.codefun.pixelart.utils.showSettingDialog
import com.codefun.pixelart.utils.showSpinDialog
import com.codefun.pixelart.utils.showSpinInfoDialog
import com.google.android.datatransport.runtime.scheduling.SchedulingConfigModule_ConfigFactory.config
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import java.util.UUID

@AndroidEntryPoint
class MainActivity : BaseActivity<ActivityMainBinding, MainViewModel>() {
    override val viewModel: MainViewModel by viewModels()

    private val navController: NavController by lazy {
        (supportFragmentManager.findFragmentById(R.id.navHostFragment) as NavHostFragment).navController
    }

    private lateinit var luckySpin: LuckyWheelView

    private var sound = 0
    private var music = 0
    private var vibration = 0

    // Flag to track if dialog is showing
    private var isDialogShowing = false

    override fun initView() {
        super.initView()
        fullScreenCall()
        initNavigation()
        binding.tvCoin.setColorGradient("#F72501", "#F72501")
        binding.tvCoin.drawShadow(false)
        binding.tvCoin.drawStroke(false)
        binding.tvCoin.text = AppPreferences.user?.wallet?.coins.orZero().toString()

        binding.ivSetting.safeOnClick {
            turnOnAndOffSound(AppPreferences.isEnableSound)
            isDialogShowing = true
            viewModel.getSetting()
        }
        binding.ivDaily.safeOnClick {
            turnOnAndOffSound(AppPreferences.isEnableSound)
            isDialogShowing = true

            showDailyDialog(
                onClaimClick = {
                    turnOnAndOffSound(AppPreferences.isEnableSound)
                    isDialogShowing = false
                },
                onCancelClick = {
                    turnOnAndOffSound(AppPreferences.isEnableSound)
                    isDialogShowing = false
                }
            )
        }
        binding.ivShop.safeOnClick {
            turnOnAndOffSound(AppPreferences.isEnableSound)
            isDialogShowing = true
            ShopDialog().show(supportFragmentManager, null)
        }
        viewModel.startCooldownTimer()
        binding.ivSpin.safeOnClick {
            turnOnAndOffSound(AppPreferences.isEnableSound)
            isDialogShowing = true
            viewModel.loadWheelData()
        }
        binding.ivAdd.safeOnClick {
            turnOnAndOffSound(AppPreferences.isEnableSound)
            isDialogShowing = true
            ShopDialog().show(supportFragmentManager, null)
        }


    }

    private fun initNavigation() {
        val inflater = navController.navInflater
        val graph = inflater.inflate(R.navigation.nav_graph)
        navController.graph = graph

        binding.bottomNavigation.setOnNavigationItemSelectedListener { itemId ->
            LogUtils.d("Selected item: $itemId")
            if (itemId == binding.bottomNavigation.getSelectedItemId()) {
                return@setOnNavigationItemSelectedListener false
            }
            navController.navigateAndRemoveAllStack(viewModel.getTargetUri(itemId).toUri())
            true
        }
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        val view: View? = currentFocus
        val ret = super.dispatchTouchEvent(event)
        if (view is EditText) {
            currentFocus?.let {
                val w: View = it
                val scrcoords = IntArray(2)
                w.getLocationOnScreen(scrcoords)
                val x: Float = event.rawX + w.left - scrcoords[0]
                val y: Float = event.rawY + w.top - scrcoords[1]
                if (event.action == MotionEvent.ACTION_UP
                    && (x < w.left || x >= w.right || y < w.top || y > w.bottom)
                ) {
                    hideKeyboard()
                }
            }
        }
        return ret
    }

    override fun initObserver() {
        supportFragmentManager.registerFragmentLifecycleCallbacks(
            object : FragmentManager.FragmentLifecycleCallbacks() {
                override fun onFragmentResumed(fm: FragmentManager, f: Fragment) {
                    super.onFragmentResumed(fm, f)
                    checkToShowBottomBar()
                }

                override fun onFragmentPaused(fm: FragmentManager, f: Fragment) {
                    super.onFragmentPaused(fm, f)
                    checkToShowBottomBar()
                }
            },
            true,
        )

        MainEventDispatcher.listener.onEach {
            when (it) {
                is MainEvent.ShowToastMessage -> showMessage(it.message)
                is MainEvent.InitLibraryScreen -> navigateToLibraryFlow()
                is MainEvent.InitOnboardScreen -> navigateToOnboardFlow()
                is MainEvent.UpdateUserCoin -> {
                    AppPreferences.wallet?.coins = it.coins
                    binding.tvCoin.text = it.coins.toString()
                }
                is MainEvent.Logout -> navigateToAuthFlow()
                else -> Unit
            }
        }.launchIn(lifecycleScope)

        viewModel.errorResult.observe(this, EventObserver {
            handleErrorResult(it)
        })

        viewModel.settingFlow.onEach {
            sound = it.sound ?: 0
            music = it.music ?: 0
            vibration = it.vibration ?: 0
            if (it.sound == 1) AppPreferences.isEnableSound =
                true else AppPreferences.isEnableSound = false
            if (it.music == 1) AppPreferences.isEnableMusic =
                true else AppPreferences.isEnableMusic = false
            if (it.vibration == 1) AppPreferences.isEnableVibrate =
                true else AppPreferences.isEnableVibrate = false

            showSettingDialog(
                onSoundClick = {
                    LogUtils.e("====> Sound Click")
                    turnOnAndOffSound(AppPreferences.isEnableSound)
                    if (sound == 1) {
                        AppPreferences.isEnableSound = false
                    } else {
                        AppPreferences.isEnableSound = true
                    }
                    viewModel.changeSetting(
                        SettingRequest(
                            sound = if (sound == 1) 0 else 1,
                            music = music,
                            vibration = vibration
                        )
                    )
                },
                onMusicClick = {
                    LogUtils.e("====> Music Click")
                    turnOnAndOffSound(AppPreferences.isEnableSound)
                    if (music == 1) {
                        AppPreferences.isEnableMusic = false
                    } else {
                        AppPreferences.isEnableMusic = true
                    }
                    viewModel.changeSetting(
                        SettingRequest(
                            sound = sound,
                            music = if (music == 1) 0 else 1,
                            vibration = vibration
                        )
                    )
                },
                onVibrationClick = {
                    LogUtils.e("====> Vibration Click")
                    turnOnAndOffSound(AppPreferences.isEnableSound)
                    if (vibration == 1) {
                        AppPreferences.isEnableVibrate = false
                    } else {
                        AppPreferences.isEnableVibrate = true
                    }
                    viewModel.changeSetting(
                        SettingRequest(
                            sound = sound,
                            music = music,
                            vibration = if (vibration == 1) 0 else 1
                        )
                    )
                },
                onCancelClick = {
                    turnOnAndOffSound(AppPreferences.isEnableSound)
                    isDialogShowing = false
                },
                sound = sound,
                music = music,
                vibration = vibration
            )
        }.launchIn(lifecycleScope)

        viewModel.changeSettingFlow.onEach {
            LogUtils.e("====> Message ${it}")
        }.launchIn(lifecycleScope)

        viewModel.infoSpin.onEach {
            LogUtils.e("====> Spin ${it}")
            AppPreferences.freeSpinsLeft = it.freeSpinsLeft ?: 0
            luckySpin.setRotateRandomTarget(false)
            luckySpin.setTarget((it.won?.itemId?.minus(1)) ?: 1)
            luckySpin.rotateWheel()
        }.launchIn(lifecycleScope)

        viewModel.cooldownRemaining.onEach { remainingTime ->
            LogUtils.e("====> Cooldown $remainingTime")
        }.launchIn(lifecycleScope)

        viewModel.wheelData.onEach { (config, probabilities) ->
            LogUtils.e("====> WheelData $config - $probabilities")
            AppPreferences.freeSpinsLeft = config.freeSpinsLeft ?: 0
            showSpinDialog(
                cooldownRemaining = viewModel.cooldownRemaining.value,
                onClaimClick = {
                    turnOnAndOffSound(AppPreferences.isEnableSound)
                },
                onCancelClick = {
                    turnOnAndOffSound(AppPreferences.isEnableSound)
                    isDialogShowing = false
                },
                onRotateWheel = { spin ->
                    turnOnAndOffSound(AppPreferences.isEnableSound)
                    luckySpin = spin
                    if (AppPreferences.freeSpinsLeft == 0) {
                       showMessage(getString(R.string.no_free_spin_left))
                    } else {
                        viewModel.getInfoSpin(
                            SpinRequest(
                                "daily",
                                "FREE",
                                generateIdempotencyKey()
                            )
                        )
                    }
                },
                onCompleted = { reward ->
                    viewModel.getUserWallet()
                    showSpinInfoDialog(
                        textAward = reward,
                        onCancelClick = {
                            turnOnAndOffSound(AppPreferences.isEnableSound)
                            isDialogShowing = false
                        }
                    )
                },
                config = config,
                probabilities = probabilities
            )
        }.launchIn(lifecycleScope)
        viewModel.userWallet.onEach {
            AppPreferences.wallet = it
            binding.tvCoin.text = it?.coins.toString()
        }.launchIn(lifecycleScope)
    }

    fun generateIdempotencyKey(): String {
        return UUID.randomUUID().toString()
    }

    fun handleErrorResult(result: Result<*>) {
        val title: String
        val message: String
        when (result.error?.code) {
            ERROR_NETWORK_CONNECTION -> {
                title = getString(R.string.connection_error_message)
                message = getString(R.string.please_check_your_connection)
            }

            else -> {
                title = getString(R.string.common_error_message, result.error?.code)
                message = result.error?.message.orEmpty()
            }
        }

        showFailDialog(title, message, onCancelClick = {
            isDialogShowing = false
        })
    }

    fun checkToShowBottomBar() {
        getVisibleFragment()?.let {
            val fragmentName = it::class.java.simpleName
            if (fragmentName != FRAGMENT_MANAGER) {
                val needShowBottomBar = libraryTabNames.containsKey(fragmentName)
                binding.bottomNavigation.isVisible = needShowBottomBar
                binding.layoutBgControl.isVisible = needShowBottomBar
                if (fragmentName == MyWorkFragment::class.java.simpleName) {
                    binding.layoutBgControl.background =
                        ContextCompat.getDrawable(this, R.drawable.bg_control_top)
                    binding.layoutBgControl.backgroundTintList =
                        ContextCompat.getColorStateList(this, R.color.white)
                } else {
                    binding.layoutBgControl.backgroundTintList =
                        ContextCompat.getColorStateList(this, R.color.colorItemBottomNavigate)
                }
            }

            try {
                binding.bottomNavigation.setSelectedItem(libraryTabNames.getValue(fragmentName))
            } catch (e: Exception) {
                LogUtils.e(e.message)
            }
        }
    }

    private fun navigateToLibraryFlow() {
        navController.navigateAndRemoveAllStack(DEEPLINK_LIBRARY.toUri())
    }

    private fun navigateToMyWorkFlow() {
        navController.navigateAndRemoveAllStack(DEEPLINK_MY_WORK.toUri())
    }

    private fun navigateToDailyPicFlow() {
        navController.navigateAndRemoveAllStack(DEEPLINK_DAILY_PIC.toUri())
    }

    private fun navigateToCreateFlow() {
        navController.navigateAndRemoveAllStack(DEEPLINK_CREATE.toUri())
    }

    private fun navigateToHomeFlow() {
        navController.navigateAndRemoveAllStack(DEEPLINK_HOME.toUri())
    }

    private fun navigateToOnboardFlow() {
        navController.navigateAndRemoveAllStack(DEEPLINK_LANGUAGE.toUri())
    }

    private fun navigateToColoringFlow() {
        navController.navigateAndRemoveAllStack(DEEPLINK_COLORING.toUri())
    }

    private fun navigateToAuthFlow() {
        navController.navigateAndRemoveAllStack(DEEPLINK_LOGIN.toUri())
    }


    companion object {
        const val FRAGMENT_MANAGER = "SupportRequestManagerFragment"
        private const val EXIT_APP_MSG_DURATION = 2000L

        val libraryTabNames = mapOf(
            LibraryFragment::class.java.simpleName to R.id.llLibrary,
            MyWorkFragment::class.java.simpleName to R.id.llMyWork,
            DailyPicFragment::class.java.simpleName to R.id.llDailyPic,
            RankFragment::class.java.simpleName to R.id.llRank
        )
    }
}