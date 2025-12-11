package com.codefun.pixelart.ui.player

import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.codefun.pixelart.base.BaseFragment
import com.codefun.pixelart.base.BaseModel
import com.codefun.pixelart.base.BaseViewModel
import com.codefun.pixelart.customView.adapter.SmartAdapter
import com.codefun.pixelart.customView.adapter.smart
import com.codefun.pixelart.databinding.FragmentPageControlPlayerBinding
import com.codefun.pixelart.model.ControlPlayer

class PagerPlayerControlFragment(
    private var listPlayer: MutableList<ControlPlayer>,
    val onClickItem: ((Int) -> Unit)? = null,
): BaseFragment<FragmentPageControlPlayerBinding, BaseViewModel>() {
    override val viewModel: BaseViewModel by viewModels()
    private lateinit var adapterPlayer: SmartAdapter<BaseModel>

    override fun initView() {
        super.initView()
        binding.run {
            adapterPlayer = smart {
                items = listPlayer
                itemViewOf = ControlPlayerViewHolder(onClickItem = {
                    selectPlayerByPosition(position = it)
                    onClickItem?.invoke(it)
                })
            }
            rcvControlPlayer.apply {
               layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
               adapter = adapterPlayer
            }
            selectPlayerByPosition(0)
        }
    }

     fun selectPlayerByPosition(position: Int) {
        // unselect all language
        listPlayer.forEach { language ->
            if (language.isSelected) {
                language.isSelected = false
            }
        }
        // set language selected
        listPlayer[position].isSelected = true
        adapterPlayer.update(listPlayer)
    }
}