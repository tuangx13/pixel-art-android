package com.codefun.pixelart.ui.mywork

import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import androidx.core.net.toUri
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseActivity
import com.codefun.pixelart.base.BaseFragment
import com.codefun.pixelart.base.BaseModel
import com.codefun.pixelart.customView.GradientStrokeShadowTextView
import com.codefun.pixelart.customView.adapter.SmartAdapter
import com.codefun.pixelart.customView.adapter.smart
import com.codefun.pixelart.data.local.AppPreferences
import com.codefun.pixelart.databinding.FragmentMyWorkBinding
import com.codefun.pixelart.model.CreatePuzzleResponse
import com.codefun.pixelart.model.MessageState
import com.codefun.pixelart.model.MyWorkResponse
import com.codefun.pixelart.model.Puzzle
import com.codefun.pixelart.ui.MainViewModel
import com.codefun.pixelart.ui.image.ImageTypeBottomSheet
import com.codefun.pixelart.utils.Constant.CREATE
import com.codefun.pixelart.utils.Constant.WORK
import com.codefun.pixelart.utils.DeepLink
import com.codefun.pixelart.utils.LogUtils
import com.codefun.pixelart.utils.MainEvent
import com.codefun.pixelart.utils.State
import com.codefun.pixelart.utils.hide
import com.codefun.pixelart.utils.safeDeepLinkNavigate
import com.codefun.pixelart.utils.safeOnClick
import com.codefun.pixelart.utils.show
import com.codefun.pixelart.utils.showFailDialog
import com.codefun.pixelart.utils.showSuccessDialog
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.io.File

@AndroidEntryPoint
class MyWorkFragment: BaseFragment<FragmentMyWorkBinding, MyWorkViewModel>() {
    override val viewModel: MyWorkViewModel by lazy {
        ViewModelProvider(this)[MyWorkViewModel::class.java]
    }
    private var listMyWork = mutableListOf<MyWorkResponse>()
    private var emptylist = mutableListOf<CreatePuzzleResponse>()
    private var listCreate = mutableListOf(CreatePuzzleResponse(id = -1,previewUrl = "create"))

    private val mainViewModel: MainViewModel by activityViewModels()

    private var currentProgress: Int =  0
    private var claimed: Int =  0
    private lateinit var adapterMyWork: SmartAdapter<BaseModel>
    private lateinit var adapterCreate: SmartAdapter<BaseModel>

    override fun initView() {
        super.initView()
        initMultiItemView()
        initAdapter()
        (activity as BaseActivity<*,*>).turnOnAndOffMusic(AppPreferences.isEnableMusic)
        (activity as BaseActivity<*,*>).setColorStatusBar(R.color.white)
        binding.llMyWork.isSelected = true
        binding.llCreate.isSelected = false
        binding.rcvWork.show()
        binding.rcvCreate.hide()
        if (binding.llMyWork.isSelected) {
            binding.tvTitle.setColorGradient("#FDDA99","#FDDA99")
            binding.tvTitle.drawShadow(false)
            binding.tvTitle.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)
            binding.tvTitle.text = context?.getString(R.string.my_work)
        } else {
            binding.tvTitle.setColorGradient("#893A26","#893A26")
            binding.tvTitle.drawShadow(false)
            binding.tvTitle.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)
            binding.tvTitle.text = context?.getString(R.string.my_work)
        }

        if (binding.llCreate.isSelected) {
            binding.tvCreate.setColorGradient("#FDDA99","#FDDA99")
            binding.tvCreate.drawShadow(false)
            binding.tvCreate.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)
            binding.tvCreate.text = context?.getString(R.string.create)
        } else {
            binding.tvCreate.setColorGradient("#893A26","#893A26")
            binding.tvCreate.drawShadow(false)
            binding.tvCreate.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)
            binding.tvCreate.text = context?.getString(R.string.create)
        }

        binding.llMyWork.safeOnClick {
            (activity as BaseActivity<*,*>).turnOnAndOffSound(AppPreferences.isEnableSound)
            binding.llMyWork.isSelected = true
            binding.llCreate.isSelected = false
            binding.rcvWork.show()
            binding.rcvCreate.hide()
            if (binding.llMyWork.isSelected) {
                binding.tvTitle.setColorGradient("#FDDA99","#FDDA99")
                binding.tvTitle.drawShadow(false)
                binding.tvTitle.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)
                binding.tvTitle.text = context?.getString(R.string.my_work)

                binding.tvCreate.setColorGradient("#893A26","#893A26")
                binding.tvCreate.drawShadow(false)
                binding.tvCreate.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)
                binding.tvCreate.text = context?.getString(R.string.create)
            } else {
                binding.tvTitle.setColorGradient("#893A26","#893A26")
                binding.tvTitle.drawShadow(false)
                binding.tvTitle.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)
                binding.tvTitle.text = context?.getString(R.string.my_work)

                binding.tvCreate.setColorGradient("#FDDA99","#FDDA99")
                binding.tvCreate.drawShadow(false)
                binding.tvCreate.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)
                binding.tvCreate.text = context?.getString(R.string.create)
            }
        }

        binding.llCreate.safeOnClick {
            (activity as BaseActivity<*,*>).turnOnAndOffSound(AppPreferences.isEnableSound)
            binding.llCreate.isSelected = true
            binding.llMyWork.isSelected = false
            binding.rcvWork.hide()
            binding.rcvCreate.show()
            if (binding.llCreate.isSelected) {
                binding.tvCreate.setColorGradient("#FDDA99","#FDDA99")
                binding.tvCreate.drawShadow(false)
                binding.tvCreate.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)
                binding.tvCreate.text = context?.getString(R.string.create)

                binding.tvTitle.setColorGradient("#893A26","#893A26")
                binding.tvTitle.drawShadow(false)
                binding.tvTitle.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)
                binding.tvTitle.text = context?.getString(R.string.my_work)
            } else {
                binding.tvCreate.setColorGradient("#893A26","#893A26")
                binding.tvCreate.drawShadow(false)
                binding.tvCreate.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)
                binding.tvCreate.text = context?.getString(R.string.create)

                binding.tvTitle.setColorGradient("#FDDA99","#FDDA99")
                binding.tvTitle.drawShadow(false)
                binding.tvTitle.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)
                binding.tvTitle.text = context?.getString(R.string.my_work)
            }
        }
    }

    override fun initData() {
        super.initData()
       viewModel.getMyPuzzles()
        mainViewModel.getCreatePuzzle()
    }

    private fun initAdapter() {
        binding.rcvWork.layoutManager = GridLayoutManager(context,2, GridLayoutManager.VERTICAL, false)
        binding.rcvWork.adapter = adapterMyWork

        binding.rcvCreate.layoutManager = GridLayoutManager(context,2, GridLayoutManager.VERTICAL, false)
        binding.rcvCreate.adapter = adapterCreate
    }

    private fun initMultiItemView() {
        viewLifecycleOwner.lifecycleScope.launch {
            mainViewModel.showCreateDialog.collect {
                if (it == State.SUCCESS.value) {
                    requireContext().showSuccessDialog()
                }
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            mainViewModel.showErrorDialog.collect {
                if (it == State.FAIL.value) {
                    requireContext().showFailDialog()
                }
            }
        }

        adapterMyWork = smart {
            items = listMyWork
            itemViewOf = MyWorkViewHolder(onClickItem = { position, type ->
                (activity as BaseActivity<*,*>).turnOnAndOffSound(AppPreferences.isEnableSound)
                AppPreferences.startFragment = WORK
                LogUtils.e("listMyWork[position].id = ${listMyWork[position].id}")
                mainViewModel.getDetailProgress(listMyWork[position].id ?: 0)
            })
        }

        adapterCreate = smart {
            items = listCreate
            itemViewOf = CreateViewHolder(onClickItem = { position, id ->
                (activity as BaseActivity<*,*>).turnOnAndOffSound(AppPreferences.isEnableSound)
                if (id == -1) {
                    ImageTypeBottomSheet(
                        onMultiImageSelect = {
                            LogUtils.e("====> image path $it")
                        },
                        onImageSelect = {
                            LogUtils.e("====> image path $it")
                            var imageFile: File?
                            // Nếu lỗi, thử chuyển đổi từ Uri
                            val uri = it.toString().toUri()
                            val realPath = getPathFromUri(requireContext(), uri)
                            imageFile = if (realPath != null) File(realPath) else null

                            if (imageFile != null && imageFile.exists()) {
                                mainViewModel.createPuzzle(imageFile)
                            } else {
                                LogUtils.e("Lỗi: Không thể tìm thấy file hoặc đường dẫn không hợp lệ")
                                // Hiển thị thông báo lỗi cho người dùng
                            }
                        }
                    ).show(childFragmentManager, null)
                } else {
                    AppPreferences.startFragment = CREATE
                    mainViewModel.playPuzzle(listCreate[position].id ?: 0)
                }
            })
        }
    }

    fun getPathFromUri(context: Context, uri: Uri): String? {
        var realPath: String? = null
        val projection = arrayOf(MediaStore.Images.Media.DATA)
        val cursor = context.contentResolver.query(uri, projection, null, null, null)
        cursor?.use {
            val columnIndex = it.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
            if (it.moveToFirst()) {
                realPath = it.getString(columnIndex)
            }
        }
        return realPath
    }

    override fun initObserver() {
        super.initObserver()
        // Trong initObserver() hoặc initMultiItemView(), thay thế logic cũ:
        viewLifecycleOwner.lifecycleScope.launch {
            mainViewModel.isWaitingForPuzzle.collect { isWaiting ->
                // Bỏ qua nếu không phải tab "Create" đang được chọn
                if (!binding.llCreate.isSelected) return@collect

                // Luôn làm sạch list trước khi thêm/xóa trạng thái
                listCreate.clear()
                listCreate.add(CreatePuzzleResponse(id = -1, previewUrl = "create"))
                listCreate.addAll(emptylist) // Giả định ViewModel có lưu dữ liệu cuối

                if (isWaiting) {
                    // Thêm item loading
                    listCreate.add(CreatePuzzleResponse(id = 1000, previewUrl = "loading"))
                }

                adapterCreate.update(listCreate)
            }
        }
        mainViewModel.playPuzzleFlow.onEach {
            mainViewModel.playPuzzle(it.id?:0)
            currentProgress = it.process?.percent ?: 0
            claimed = it.process?.claimed ?: 0
            if (currentProgress == 100 || claimed == 1) {
                findNavController().safeDeepLinkNavigate(DeepLink.DEEPLINK_COLORING_COMPLETE.toUri())
            } else {
                findNavController().safeDeepLinkNavigate(DeepLink.DEEPLINK_COLORING.toUri())
            }
        }.launchIn(viewLifecycleOwner.lifecycleScope)
        mainViewModel.detailProgress.onEach {
            LogUtils.e("it.userPuzzle?.puzzleId = ${it.userPuzzle?.id}")
            mainViewModel.getDetailProgress(it.userPuzzle?.id ?: 0)
            currentProgress = it.userPuzzle?.percent?: 0
            claimed = it.userPuzzle?.claimed ?: 0
            if (currentProgress == 100 || claimed == 1) {
                findNavController().safeDeepLinkNavigate(DeepLink.DEEPLINK_COLORING_COMPLETE.toUri())
            } else {
                findNavController().safeDeepLinkNavigate(DeepLink.DEEPLINK_COLORING.toUri())
            }
        }.launchIn(viewLifecycleOwner.lifecycleScope)
        viewModel.myWorkFlow.onEach {
            LogUtils.e("====> Puzzles ${it}")
            listMyWork.clear()
            listMyWork.addAll(it.orEmpty())
            adapterMyWork.update(listMyWork)
        }.launchIn(viewLifecycleOwner.lifecycleScope)
        mainViewModel.getCreatePuzzleFlow.onEach {
            LogUtils.e("====>Get Create Puzzles ${it}")
            if (AppPreferences.isLoading) {
                emptylist.clear()
                emptylist.addAll(it.orEmpty())
                listCreate.clear()
                listCreate.add(CreatePuzzleResponse(id = -1,previewUrl = "create"))
                listCreate.addAll(it.orEmpty())
                listCreate.add(CreatePuzzleResponse(id = 1000, previewUrl = "loading"))
                adapterCreate.update(listCreate)
            } else {
                emptylist.clear()
                emptylist.addAll(it.orEmpty())
                listCreate.clear()
                listCreate.add(CreatePuzzleResponse(id = -1,previewUrl = "create"))
                listCreate.addAll(it.orEmpty())
                adapterCreate.update(listCreate)
            }
        }.launchIn(viewLifecycleOwner.lifecycleScope)
        mainViewModel.createPuzzleFlow.onEach {
            LogUtils.e("====> Create Puzzles ${it}")
            showMessage(getString(R.string.please_wait_a_moment))
//            mainViewModel.startWaitingAndFetchingPuzzle()
        }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    override fun onResume() {
        super.onResume()
        (activity as BaseActivity<*,*>).turnOnAndOffMusic(AppPreferences.isEnableMusic)
    }

    override fun onStop() {
        super.onStop()
        (activity as BaseActivity<*,*>).turnOnAndOffMusic(false)
    }
}