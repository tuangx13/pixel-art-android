package com.codefun.pixelart.ui.coloring

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import androidx.core.graphics.toColorInt
import androidx.core.net.toUri
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseActivity
import com.codefun.pixelart.base.BaseFragment
import com.codefun.pixelart.base.BaseModel
import com.codefun.pixelart.customView.CustomPixelView
import com.codefun.pixelart.customView.GradientStrokeShadowTextView
import com.codefun.pixelart.customView.adapter.SmartAdapter
import com.codefun.pixelart.customView.adapter.smart
import com.codefun.pixelart.data.local.AppPreferences
import com.codefun.pixelart.databinding.FragmentPixelColoringBinding
import com.codefun.pixelart.model.ItemColor
import com.codefun.pixelart.model.PixelData
import com.codefun.pixelart.model.UpdatePuzzleRequest
import com.codefun.pixelart.model.UseToolRequest
import com.codefun.pixelart.ui.MainViewModel
import com.codefun.pixelart.utils.Constant.CREATE
import com.codefun.pixelart.utils.Constant.DAILY
import com.codefun.pixelart.utils.Constant.DETAIL
import com.codefun.pixelart.utils.Constant.LIBRARY
import com.codefun.pixelart.utils.Constant.WORK
import com.codefun.pixelart.utils.DeepLink
import com.codefun.pixelart.utils.DeepLink.DEEPLINK_CONGRATULATION
import com.codefun.pixelart.utils.LogUtils
import com.codefun.pixelart.utils.Query
import com.codefun.pixelart.utils.safeDeepLinkNavigate
import com.codefun.pixelart.utils.safeOnClick
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@AndroidEntryPoint
class PixelColoringFragment : BaseFragment<FragmentPixelColoringBinding, PixelColoringViewModel>() {
    override val viewModel: PixelColoringViewModel by lazy {
        ViewModelProvider(this)[PixelColoringViewModel::class.java]
    }

    private val mainViewModel: MainViewModel by activityViewModels()

    private var colorAdapter = SmartAdapter<BaseModel>()
    private var listColor = mutableListOf<ItemColor>()
    private var puzzleId: Int = 0

    private lateinit var currentColorSelected: ItemColor
    private lateinit var pixelData: PixelData

    private val VIBRATION_DURATION_MS = 100L

    // New variable to hold the current progress
    private var currentProgress: Int = 0

    // Job for the coroutine to manage the auto-update timer
    private var updateJob: Job? = null

    // Variable to store the start time of coloring in milliseconds
    private var startTime: Long = 0L
    private var elapsedTimeSeconds: Long = 0L
    private var userPuzzleId: Int = 0

    override fun initView() {
        super.initView()
        (activity as BaseActivity<*,*>).turnOnAndOffMusic(AppPreferences.isEnableMusic)
        (activity as BaseActivity<*,*>).setColorStatusBar(R.color.white)
        binding.tvQuality2.setColorGradient("#FFFFFF", "#FFFFFF")
        binding.tvQuality2.drawShadow(false)
        binding.tvQuality2.drawStroke(false)
        binding.tvQuality2.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)
        binding.tvQuality2.text = "89"

        binding.tvQuality3.setColorGradient("#FFFFFF", "#FFFFFF")
        binding.tvQuality3.drawShadow(false)
        binding.tvQuality3.drawStroke(false)
        binding.tvQuality3.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)
        binding.tvQuality3.text = "89"

        binding.tvCoin.setColorGradient("#F72501", "#F72501")
        binding.tvCoin.drawShadow(false)
        binding.tvCoin.drawStroke(false)

        binding.seekbarColoring.isClickable = false

        binding.llCleanAll.safeOnClick {
            (activity as BaseActivity<*,*>).turnOnAndOffSound(AppPreferences.isEnableSound)
            binding.pixelView.setCleanAll(true)
        }

        binding.ivBack.safeOnClick {
            // GỌI API KHI HOÀN THÀNH
            (activity as BaseActivity<*,*>).turnOnAndOffSound(AppPreferences.isEnableSound)
            AppPreferences.isBack = true
            viewModel.updatePuzzles(
                userPuzzleId,
                UpdatePuzzleRequest(
                    puzzleId,
                    currentProgress,
                    elapsedTimeSeconds.toInt(),
                    binding.pixelView.getPaintedBitsetBase64()
                )
            )
        }
        binding.pixelView.apply {
            setProgressListener(object : CustomPixelView.ProgressListener {
                // ĐÃ SỬA TÊN METHOD TRONG CUSTOMVIEW
                override fun onProgressChanged(progress: Int) {
                    // 1. Cập nhật progress tổng
                    currentProgress = progress
                    binding.seekbarColoring.progress = progress

                    // 2. KIỂM TRA GIÁ TRỊ TỔNG
                    if (progress == 100) {
                        LogUtils.e("Puzzle FINISHED! Progress: $progress")
                        mainViewModel.getUserWallet()
                        binding.seekbarColoring.thumbOffset = -3
                        updateJob?.cancel()

                        // GỌI API KHI HOÀN THÀNH
                        viewModel.updatePuzzles(
                            userPuzzleId,
                            UpdatePuzzleRequest(
                                puzzleId,
                                currentProgress,
                                elapsedTimeSeconds.toInt(),
                                binding.pixelView.getPaintedBitsetBase64()
                            )
                        )
                        viewModel.finishPuzzle(userPuzzleId)
                    } else {
                        binding.seekbarColoring.thumbOffset = 0
                    }
                }

                // Nhận danh sách tiến trình của TỪNG MÀU
                override fun onColorProgressListUpdated(progressList: List<CustomPixelView.ColorProgress>) {
                    listColor.forEach { itemColor ->
                        // Tìm ColorProgress tương ứng bằng mã màu
                        val progressItem = progressList.find {
                            it.color == itemColor.color.toColorInt()
                        }

                        progressItem?.let {
                            // Cập nhật tiến trình của từng màu
                            itemColor.progress = it.progress

                            // ĐỒNG BỘ: Kiểm tra nếu tiến trình là 100% (hoàn thành)
                            if (it.progress == 100 && !itemColor.isComplete) {
                                itemColor.isComplete = true
                                LogUtils.d(
                                    "ColoringFragment",
                                    "Color ${itemColor.color} completed via progress update."
                                )

                                // Tự động chọn màu tiếp theo (chỉ gọi khi vừa hoàn thành)
                                selectNextUncompletedColor()
                            }
                        }
                    }
                    colorAdapter.update(listColor)
                }
            })
            setCompletionListener(object : CustomPixelView.ColorCompletionListener {
                // Nhận mã màu của màu vừa hoàn thành
                override fun onColorCompleted(color: Int) {
                    // Cập nhật trạng thái hoàn thành và tự động chọn màu tiếp theo
                    selectColorCompleted(color)
                }
            })
            /*            setSweepCompletionListener(object : CustomPixelView.SweepCompletionListener {
                            override fun onSweepCompleted() {
                                binding.frameClean.isSelected = false
                                binding.frameBoom.isSelected = false
                                binding.frameFind.isSelected = false
                                binding.pixelView.setBombMode(false)
                                binding.pixelView.setSweepMode(false)
                                binding.pixelView.setSearchMode(false)
                            }

                        })*/
        }

        binding.frameBoom.safeOnClick {
            (activity as BaseActivity<*,*>).turnOnAndOffSound(AppPreferences.isEnableSound)
            AppPreferences.wallet?.coins?.let {
                if (it  >= 20) {
                    mainViewModel.userTool(AppPreferences.user?.id?:0, UseToolRequest(tool = "boom"))
                    mainViewModel.getUserWallet()
                    if (binding.frameBoom.isSelected) {
                        binding.frameBoom.isSelected = false
                        binding.frameClean.isSelected = false
                        binding.frameFind.isSelected = false
                        binding.pixelView.setBombMode(false)
                        binding.pixelView.setSweepMode(false)
                        binding.pixelView.setSearchMode(false)
                    } else {
                        binding.frameBoom.isSelected = true
                        binding.frameClean.isSelected = false
                        binding.frameFind.isSelected = false
                        binding.pixelView.setBombMode(true)
                        binding.pixelView.setSweepMode(false)
                        binding.pixelView.setSearchMode(false)
                    }
                } else {
                    Toast.makeText(requireContext(), "Not enough coins", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.frameClean.safeOnClick {
            (activity as BaseActivity<*,*>).turnOnAndOffSound(AppPreferences.isEnableSound)
            AppPreferences.wallet?.coins?.let {
                if (it >= 10) {
                    mainViewModel.userTool(AppPreferences.user?.id?:0, UseToolRequest(tool = "fill"))
                    mainViewModel.getUserWallet()
                    if (binding.frameClean.isSelected) {
                        binding.frameClean.isSelected = false
                        binding.frameBoom.isSelected = false
                        binding.frameFind.isSelected = false
                        binding.pixelView.setBombMode(false)
                        binding.pixelView.setSweepMode(false)
                        binding.pixelView.setSearchMode(false)
                    } else {
                        binding.frameClean.isSelected = true
                        binding.frameBoom.isSelected = false
                        binding.frameFind.isSelected = false
                        binding.pixelView.setBombMode(false)
                        binding.pixelView.setSweepMode(true)
                        binding.pixelView.setSearchMode(false)
                    }
                } else {
                    Toast.makeText(requireContext(), "Not enough coins", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.frameFind.safeOnClick {
            (activity as BaseActivity<*,*>).turnOnAndOffSound(AppPreferences.isEnableSound)
            AppPreferences.wallet?.coins?.let {
                if (it >= 30) {
                    mainViewModel.userTool(AppPreferences.user?.id?:0, UseToolRequest(tool = "find"))
                    mainViewModel.getUserWallet()
                    if (binding.frameFind.isSelected) {
                        binding.frameFind.isSelected = false
                        binding.frameBoom.isSelected = false
                        binding.frameClean.isSelected = false
                        binding.pixelView.setBombMode(false)
                        binding.pixelView.setSweepMode(false)
                        binding.pixelView.setSearchMode(false)
                    } else {
                        binding.frameFind.isSelected = true
                        binding.frameBoom.isSelected = false
                        binding.frameClean.isSelected = false
                        binding.pixelView.setBombMode(false)
                        binding.pixelView.setSweepMode(false)
                        binding.pixelView.setSearchMode(true)
                    }
                } else {
                    Toast.makeText(requireContext(), "Not enough coins", Toast.LENGTH_SHORT).show()
                }
            }
        }
        mainViewModel.getUserWallet()
    }

    // Stop the timer when the fragment's view is destroyed
    override fun onDestroyView() {
        super.onDestroyView()
        updateJob?.cancel()
    }

    override fun initObserver() {
        super.initObserver()
        /* viewLifecycleOwner.lifecycleScope.launch {
                    viewModel.puzzleId.collect {
                        puzzleId = it
                    }
                }*/
        viewModel.updatePuzzles.onEach {
            LogUtils.e("====> Update Puzzle ${it}")
            if (AppPreferences.isBack) {
                AppPreferences.isBack = false
                when (AppPreferences.startFragment) {
                    DAILY -> findNavController().safeDeepLinkNavigate(DeepLink.DEEPLINK_DAILY_PIC.toUri())
                    DETAIL -> findNavController().safeDeepLinkNavigate(DeepLink.DEEPLINK_DETAIL_PACK.toUri())
                    LIBRARY -> findNavController().safeDeepLinkNavigate(DeepLink.DEEPLINK_LIBRARY.toUri())
                    WORK -> findNavController().safeDeepLinkNavigate(DeepLink.DEEPLINK_MY_WORK.toUri())
                    CREATE -> findNavController().safeDeepLinkNavigate(DeepLink.DEEPLINK_MY_WORK.toUri())
                    else -> findNavController().safeDeepLinkNavigate(DeepLink.DEEPLINK_LIBRARY.toUri())
                }
            }
        }.launchIn(viewLifecycleOwner.lifecycleScope)

        viewModel.finishPuzzle.onEach {
            val deeplink = DEEPLINK_CONGRATULATION.toUri().buildUpon()
                .appendQueryParameter(Query.PUZZLE_ID,it.id?.toString())
                .appendQueryParameter(Query.USER_PUZZLE_ID,userPuzzleId.toString())
                .appendQueryParameter(Query.COIN_REWARD,it.coins?.toString())
                .build()
            findNavController().safeDeepLinkNavigate(deeplink)
        }.launchIn(viewLifecycleOwner.lifecycleScope)
    }


    override fun initData() {
        super.initData()
        mainViewModel.detailProgress.onEach {
            userPuzzleId = it.userPuzzle?.id ?: 0
            puzzleId = it.userPuzzle?.puzzleId ?: 0
            binding.seekbarColoring.progress = it.userPuzzle?.percent ?: 0
            pixelData = PixelData(it.userPuzzle?.id, it.puzzle?.gridW, it.puzzle?.gridH, it.puzzle?.paletteJson, it.puzzle?.cells, userPuzzle = it.userPuzzle)

            val colors = it.puzzle?.paletteJson
            colors?.forEach {
                listColor.add(ItemColor(colors.indexOf(it) + 1, it, 0))
            }
            colorAdapter = smart {
                items = listColor
                itemViewOf = PixelColorViewHolder(onClickItem = ::selectColorByPosition)
            }

            binding.rcvColor.adapter = colorAdapter
            binding.rcvColor.layoutManager =
                LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)


            binding.pixelView.apply {
                setPencilMode(true)
                setZoomMode(true)
                setPixelData(pixelData)

                // Cần chọn màu đầu tiên SAU KHI listColor đã được tạo
                if (listColor.isNotEmpty()) {
                    selectColorByPosition(0)
                }
            }

            // Set the start time and begin the auto-update timer
            startTime = System.currentTimeMillis()
            startProgressUpdateTimer()
        }.launchIn(viewLifecycleOwner.lifecycleScope)
        mainViewModel.playPuzzleFlow.onEach {
            userPuzzleId = it.process?.id ?: 0
            puzzleId = it.process?.puzzleId ?: 0
            binding.seekbarColoring.progress = it.process?.percent ?: 0
            LogUtils.e("====> userPuzzleId = ${userPuzzleId}")
            LogUtils.e("====> puzzleId = ${puzzleId}")
            pixelData = PixelData(it.id, it.gridW, it.gridH, it.paletteJson, it.cells, it.process)
            val colors = it.paletteJson
            colors?.forEach {
                listColor.add(ItemColor(colors.indexOf(it) + 1, it, 0))
            }
            colorAdapter = smart {
                items = listColor
                itemViewOf = PixelColorViewHolder(onClickItem = ::selectColorByPosition)
            }

            binding.rcvColor.adapter = colorAdapter
            binding.rcvColor.layoutManager =
                LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)


            binding.pixelView.apply {
                setPencilMode(true)
                setZoomMode(true)
                setPixelData(pixelData)

                // Cần chọn màu đầu tiên SAU KHI listColor đã được tạo
                if (listColor.isNotEmpty()) {
                    selectColorByPosition(0)
                }
            }

            // Set the start time and begin the auto-update timer
            startTime = System.currentTimeMillis()
            startProgressUpdateTimer()

        }.launchIn(viewLifecycleOwner.lifecycleScope)
        mainViewModel.userTool.onEach {
            mainViewModel.getUserWallet()
        }.launchIn(viewLifecycleOwner.lifecycleScope)
        mainViewModel.userWallet.onEach {
            AppPreferences.wallet = it
            binding.tvCoin.text = it.coins.toString()
        }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun selectColorByPosition(position: Int) {
        (activity as BaseActivity<*,*>).turnOnAndOffSound(AppPreferences.isEnableSound)
        if (position < 0 || position >= listColor.size) return

        val selectedItem = listColor[position]
        // Tránh chọn màu đã hoàn thành (nếu nó được gọi thủ công)
        if (selectedItem.isComplete) {
            // Thử chọn màu tiếp theo nếu màu này đã hoàn thành
            selectNextUncompletedColor()
            return
        }

        listColor.forEach { color ->
            color.isSelected = false
        }

        selectedItem.isSelected = true
        // Cần đảm bảo `selectedItem` là `currentColorSelected`
        currentColorSelected = selectedItem
        binding.pixelView.setSelectedColor(selectedItem.color.toColorInt())
        colorAdapter.update(listColor)
    }

    // Hàm này được gọi khi hoàn thành một màu (từ listener trong View)
    private fun selectColorCompleted(colorInt: Int) {
        val completedItem = listColor.find { it.color.toColorInt() == colorInt }
        completedItem?.let {
            // Đảm bảo trạng thái isComplete được cập nhật và item không còn được chọn
            if (!it.isComplete) {
                it.isComplete = true
                LogUtils.d(
                    "ColoringFragment",
                    "Color ${it.color} completed via completion listener."
                )
            }
            it.isSelected = false

            // Item.progress đã được cập nhật qua onColorProgressListUpdated,
            // nhưng set cứng 100% để đảm bảo đồng bộ
            it.progress = 100
            if (AppPreferences.isEnableVibrate) {
                vibratePhone()
            }
            colorAdapter.update(listColor)

            // Tự động chọn màu chưa hoàn thành tiếp theo
            selectNextUncompletedColor()
        }
    }

    // Hàm tách biệt logic chọn màu tiếp theo
    private fun selectNextUncompletedColor() {
        val nextUncompletedColor = listColor.firstOrNull { item -> !item.isComplete }
        nextUncompletedColor?.let { nextItem ->
            val position = listColor.indexOf(nextItem)
            if (position != -1) {
                if (binding.pixelView.isSweepMode()) {
                    binding.frameClean.isSelected = false
                    binding.frameBoom.isSelected = false
                    binding.frameFind.isSelected = false
                    binding.pixelView.setBombMode(false)
                    binding.pixelView.setSweepMode(false)
                    binding.pixelView.setSearchMode(false)
                    return
                }
                selectColorByPosition(position)
            }
        }
    }

    /**
     * Starts a coroutine that runs a timer to update the puzzle progress every 5 minutes.
     * The task will automatically be cancelled when the fragment's view is destroyed.
     */
    private fun startProgressUpdateTimer() {
        // Cancel any existing job to avoid multiple timers running
        updateJob?.cancel()

        // Launch a new coroutine in the fragment's lifecycle scope
        updateJob = viewLifecycleOwner.lifecycleScope.launch {
            // Delay for 5 minutes (300,000 milliseconds)
            val updateIntervalMillis = 5 * 60 * 1000L
            while (isActive) {
                delay(updateIntervalMillis)

                // Calculate elapsed time in seconds
                elapsedTimeSeconds = (System.currentTimeMillis() - startTime) / 1000

                // Call the API with the current puzzle ID, progress, and elapsed time
                viewModel.updatePuzzles(
                    userPuzzleId,
                    UpdatePuzzleRequest(
                        puzzleId,
                        currentProgress,
                        elapsedTimeSeconds.toInt(),
                        binding.pixelView.getPaintedBitsetBase64()
                    )
                )
            }
        }
    }

    private fun vibratePhone() {
        val context = context ?: return
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager =
                context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

        vibrator?.let {
            if (it.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    it.vibrate(
                        VibrationEffect.createOneShot(
                            VIBRATION_DURATION_MS,
                            VibrationEffect.DEFAULT_AMPLITUDE
                        )
                    )
                } else {
                    @Suppress("DEPRECATION")
                    it.vibrate(VIBRATION_DURATION_MS)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        (activity as BaseActivity<*,*>).turnOnAndOffMusic(AppPreferences.isEnableMusic)
        (activity as BaseActivity<*,*>).setColorStatusBar(R.color.white)
    }

    override fun onStop() {
        super.onStop()
        (activity as BaseActivity<*,*>).turnOnAndOffMusic(false)
    }
}
