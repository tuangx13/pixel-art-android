package com.codefun.pixelart.ui.language

import android.widget.Toast
import androidx.core.net.toUri
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseActivity
import com.codefun.pixelart.base.BaseFragment
import com.codefun.pixelart.base.BaseModel
import com.codefun.pixelart.customView.adapter.SmartAdapter
import com.codefun.pixelart.customView.adapter.smart
import com.codefun.pixelart.data.local.AppPreferences
import com.codefun.pixelart.databinding.FragmentLanguageBinding
import com.codefun.pixelart.model.Language
import com.codefun.pixelart.utils.DeepLink
import com.codefun.pixelart.utils.LogUtils
import com.codefun.pixelart.utils.safeDeepLinkNavigate
import com.codefun.pixelart.utils.safeOnClick
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LanguageFragment : BaseFragment<FragmentLanguageBinding, LanguageViewModel>() {
    override val viewModel: LanguageViewModel by lazy {
        ViewModelProvider(this)[LanguageViewModel::class.java]
    }

    private var listLanguage = mutableListOf<Language>()
    private lateinit var adapterLanguage: SmartAdapter<BaseModel>
    private lateinit var currentLanguageSelected: Language

    override fun initData() {
        super.initData()
        listLanguage = viewModel.getListLanguage()
        currentLanguageSelected = AppPreferences.currentLanguage ?: Language(
            getString(R.string.language_english),
            true,
            "en",
            R.drawable.flag_en,
        )
    }

    override fun initView() {
        super.initView()
        (activity as BaseActivity<*,*>).turnOnAndOffMusic(false)
        (activity as BaseActivity<*,*>).setColorStatusBar(R.color.color_FFF0E0)
        binding.tvDone.text = getString(R.string.done)
        initRecycleView()

        binding.tvTitle.setColorGradient("#FFFFC7", "#FE9D5B")
        binding.tvTitle.text = getString(R.string.select_language)


        binding.tvDone.safeOnClick {
            (activity as BaseActivity<*,*>).turnOnAndOffSound(AppPreferences.isEnableSound)
            if (isVerifySuccess()) {
                AppPreferences.currentLanguage = currentLanguageSelected
                currentLanguageSelected.value?.let { language -> changeLanguage(language) }
                gotoMain()
            } else {
                Toast.makeText(context, getString(R.string.please_select_language), Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Thay đổi phương thức isVerifySuccess()
    private fun isVerifySuccess(): Boolean {
        // Kiểm tra xem đã có ngôn ngữ nào được chọn chưa
        return listLanguage.any { it.isSelected }
    }
    private fun gotoMain() {
        findNavController().safeDeepLinkNavigate(DeepLink.DEEPLINK_ONBOARD.toUri())
    }
    /**
     *  setup recycle view
     * */
    private fun initRecycleView() {
        adapterLanguage = smart {
            items = listLanguage
            itemViewOf = LanguageViewHolder(
                onClickItem = ::selectLanguageByPosition
            )
        }

        binding.rcvLanguage.apply {
            adapter = adapterLanguage
            layoutManager = LinearLayoutManager(context)
        }
    }

    /**
    *  Handle logic when user select language
    * */
    private fun selectLanguageByPosition(position: Int) {
        // unselect all language
        listLanguage.forEach { language ->
            if (language.isSelected) {
                language.isSelected = false
            }
        }

        // set language selected
        currentLanguageSelected = listLanguage[position]
        listLanguage[position].isSelected = true
        adapterLanguage.update(listLanguage)
    }

    /**
     *  Change language of device
     * */
    private fun changeLanguage(language: String) {
        getMainActivity()?.setLanguage(language)
    }

    override fun onResume() {
        super.onResume()
        (activity as BaseActivity<*,*>).turnOnAndOffMusic(false)
    }
}
