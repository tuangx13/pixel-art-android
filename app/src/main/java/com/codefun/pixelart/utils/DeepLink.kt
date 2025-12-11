package com.codefun.pixelart.utils

object DeepLink {
    const val SCHEME = "pixelart://"

    // Deeplink in app
    const val DEEPLINK_HOME = "${SCHEME}home"
    const val DEEPLINK_LIBRARY = "${SCHEME}library"
    const val DEEPLINK_CREATE = "${SCHEME}create"
    const val DEEPLINK_DAILY_PIC = "${SCHEME}daily"
    const val DEEPLINK_MY_WORK = "${SCHEME}work"
    const val DEEPLINK_ONBOARD = "${SCHEME}onboard"
    const val DEEPLINK_LANGUAGE = "${SCHEME}language"
    const val DEEPLINK_DETAIL_PACK = "${SCHEME}detailPack"
    const val DEEPLINK_COLORING = "${SCHEME}coloring"
    const val DEEPLINK_COLORING_COMPLETE = "${SCHEME}coloringComplete"
    const val DEEPLINK_PLAYER = "${SCHEME}player"
    const val DEEPLINK_LOGIN = "${SCHEME}login"
    const val DEEPLINK_RANK = "${SCHEME}rank"

    const val DEEPLINK_CONGRATULATION = "${SCHEME}congratulation"
}

object Query {
    const val PUZZLE_ID = "puzzleId"
    const val USER_PUZZLE_ID = "userPuzzleId"
    const val COIN_REWARD = "coinReward"
}