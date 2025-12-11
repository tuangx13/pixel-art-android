package com.codefun.pixelart.ui.player

import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseViewModel
import com.codefun.pixelart.data.Repository
import com.codefun.pixelart.model.ControlPlayer
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel@Inject constructor(
    private val repository: Repository,
): BaseViewModel() {

    fun getListFrame(): MutableList<ControlPlayer> {
        return mutableListOf<ControlPlayer>().apply {
            add(ControlPlayer(R.drawable.ic_default, true,"default"))
            add(ControlPlayer(R.drawable.iv_frame_1, false))
            add(ControlPlayer(R.drawable.iv_frame_2, false))
            add(ControlPlayer(R.drawable.iv_frame_3, false))
            add(ControlPlayer(R.drawable.iv_frame_4, false))
            add(ControlPlayer(R.drawable.iv_frame_5, false))
            add(ControlPlayer(R.drawable.iv_frame_6, false))
            add(ControlPlayer(R.drawable.iv_frame_7, false))
            add(ControlPlayer(R.drawable.iv_frame_8, false))
            add(ControlPlayer(R.drawable.iv_frame_9, false))
            add(ControlPlayer(R.drawable.iv_frame_10, false))
        }
    }

    fun getListBackGround(): MutableList<ControlPlayer> {
        return mutableListOf<ControlPlayer>().apply {
            add(ControlPlayer(R.drawable.ic_default, true,"default"))
            add(ControlPlayer(R.drawable.iv_background_1, false))
            add(ControlPlayer(R.drawable.iv_background_2, false))
            add(ControlPlayer(R.drawable.iv_background_3, false))
            add(ControlPlayer(R.drawable.iv_background_4, false))
            add(ControlPlayer(R.drawable.iv_background_5, false))
            add(ControlPlayer(R.drawable.iv_background_6, false))
            add(ControlPlayer(R.drawable.iv_background_7, false))
            add(ControlPlayer(R.drawable.iv_background_8, false))
            add(ControlPlayer(R.drawable.iv_background_9, false))
            add(ControlPlayer(R.drawable.iv_background_10, false))
            add(ControlPlayer(R.drawable.iv_background_11, false))
            add(ControlPlayer(R.drawable.iv_background_12, false))
        }
    }

    fun getListSticker(): MutableList<ControlPlayer> {
        return mutableListOf<ControlPlayer>().apply {
            add(ControlPlayer(R.drawable.ic_default, true,"default"))
            add(ControlPlayer(R.drawable.iv_sticker_1, false))
            add(ControlPlayer(R.drawable.iv_sticker_2, false))
            add(ControlPlayer(R.drawable.iv_sticker_3, false))
            add(ControlPlayer(R.drawable.iv_sticker_4, false))
            add(ControlPlayer(R.drawable.iv_sticker_5, false))
            add(ControlPlayer(R.drawable.iv_sticker_6, false))
            add(ControlPlayer(R.drawable.iv_sticker_7, false))
            add(ControlPlayer(R.drawable.iv_sticker_8, false))
            add(ControlPlayer(R.drawable.iv_sticker_9, false))
            add(ControlPlayer(R.drawable.iv_sticker_10, false))
            add(ControlPlayer(R.drawable.iv_sticker_11, false))
            add(ControlPlayer(R.drawable.iv_sticker_12, false))
            add(ControlPlayer(R.drawable.iv_sticker_13, false))
            add(ControlPlayer(R.drawable.iv_sticker_14, false))
        }
    }
}