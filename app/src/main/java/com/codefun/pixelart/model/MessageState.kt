package com.codefun.pixelart.model


class MessageState(val message: String, val showType: ShowType = ShowType.SNACK_BAR) {

    enum class ShowType {
        NORMAL,
        TOAST,
        POP_UP,
        SNACK_BAR,
        CUSTOM
    }
}
