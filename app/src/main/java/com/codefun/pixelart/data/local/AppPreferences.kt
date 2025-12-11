package com.codefun.pixelart.data.local

import android.content.Context
import android.content.SharedPreferences
import com.codefun.pixelart.App
import com.codefun.pixelart.model.Language
import com.codefun.pixelart.utils.LogUtils
import com.google.gson.GsonBuilder
import androidx.core.content.edit
import com.codefun.pixelart.model.User
import com.codefun.pixelart.model.Wallet

object AppPreferences {
    var preferences: SharedPreferences
    private var editor: SharedPreferences.Editor


    private const val REFERENCES_NAME = "AppPreferences"
    private const val KEY_SHOWN_ON_BOARD = "key_shown_on_board"
    private const val KEY_IS_SPIN = "key_is_spin"
    private const val KEY_IS_ENABLE_VIBRATE = "key_is_enable_vibrate"
    private const val KEY_IS_ENABLE_SOUND = "key_is_enable_sound"
    private const val KEY_IS_ENABLE_MUSIC = "key_is_enable_music"
    private const val KEY_IS_SOUND_POOL_READY = "key_is_sound_pool_ready"
    private const val KEY_IS_BACK = "key_is_back"
    private const val KEY_IS_LOADING = "key_is_loading"
    private const val KEY_CURRENT_LANGUAGE = "key_current_language"
    private const val KEY_ACCESS_TOKEN = "key_access_token"
    private const val KEY_USER_ID = "key_user_id"
    private const val KEY_START_FRAGMENT = "key_start_fragment"
    private const val KEY_LOGIN_IN = "key_get_started"
    private const val KEY_PACK_ID = "key_pack_id"
    private const val KEY_PUZZLE_ID = "key_puzzle_id"
    private const val KEY_SOUND_ID_ROLL = "key_sound_id_roll"
    private const val KEY_FREE_LEFT_SPIN = "key_free_left_spin"
    private const val KEY_SOUND_ID_CLICK = "key_sound_id_click"
    private const val KEY_SOUND_ID_SWITCH = "key_sound_id_switch"
    private const val KEY_PACK_NAME = "key_pack_name"
    private const val KEY_REFRESH_TOKEN = "key_refresh_token"
    private const val KEY_DEVICE_UUID = "key_device_uuid"
    private const val KEY_LAST_SPIN_TIME = "key_last_spin_time"
    private const val KEY_COIN = "key_coin"



    init {
        preferences = App.getInstance().getSharedPreferences(REFERENCES_NAME, Context.MODE_PRIVATE)
        editor = preferences.edit()
    }

    /**
     * Access token
     */
    var accessToken: String?
        get() {
            return preferences.getString(KEY_ACCESS_TOKEN, "")
        }
        set(value) {
            editor.also {
                it.putString(KEY_ACCESS_TOKEN, value)
                it.commit()
            }
        }

    var refreshToken: String?
        get() {
            return preferences.getString(KEY_REFRESH_TOKEN, "")
        }
        set(value) {
           editor.also {
                it.putString(KEY_REFRESH_TOKEN, value)
                it.commit()
            }
        }

    var deviceUUID: String?
        get() {
            return preferences.getString(KEY_DEVICE_UUID, null)
        }
        set(value) {
            AppPreferences.editor.also {
                it.putString(KEY_DEVICE_UUID, value)
                it.commit()
            }
        }

    var userId: String?
        get() {
            return preferences.getString(KEY_USER_ID, "")
        }
        set(value) {
            editor.also {
                it.putString(KEY_USER_ID, value)
                it.commit()
            }
        }

    var user
        get() = getObject<User>(
            KEY_LOGIN_IN
        )
        set(value) {
            putObject(value, KEY_LOGIN_IN)
        }

    var wallet
        get() = getObject<Wallet>(
            KEY_COIN
        )
        set(value) {
            putObject(value, KEY_COIN)
        }

    var startFragment: String?
        get() {
            return preferences.getString(KEY_START_FRAGMENT, "")
        }
        set(value) {
            editor.also {
                it.putString(KEY_START_FRAGMENT, value)
                it.commit()
            }
        }

    var namePack: String?
        get() {
            return preferences.getString(KEY_PACK_NAME, "")
        }
        set(value) {
            editor.also {
                it.putString(KEY_PACK_NAME, value)
                it.commit()
            }
        }

    var packId: Int
        get() {
            return preferences.getInt(KEY_PACK_ID, 0)
        }
        set(value) {
            editor.also {
                it.putInt(KEY_PACK_ID, value)
                it.commit()
            }
        }

    var puzzleId: Int
        get() {
            return preferences.getInt(KEY_PUZZLE_ID, 0)
        }
        set(value) {
            editor.also {
                it.putInt(KEY_PUZZLE_ID, value)
                it.commit()
            }
        }
    /**
     * Check is show onboard flow
     */
    var isShowOnboard : Boolean
        get() {
            return preferences.getBoolean(KEY_SHOWN_ON_BOARD, true)
        }
        set(value) {
            editor.also {
                it.putBoolean(KEY_SHOWN_ON_BOARD, value)
                it.commit()
            }
        }

    var isRotate : Boolean
        get() {
            return preferences.getBoolean(KEY_IS_SPIN, false)
        }
        set(value) {
            editor.also {
                it.putBoolean(KEY_IS_SPIN, value)
                it.commit()
            }
        }

    var soundIdClick: Int
        get() {
            return preferences.getInt(KEY_SOUND_ID_CLICK, 0)
        }
        set(value) {
            editor.also {
                it.putInt(KEY_SOUND_ID_CLICK, value)
                it.commit()
            }
        }

    var soundIdSwitch: Int
        get() {
            return preferences.getInt(KEY_SOUND_ID_SWITCH, 0)
        }
        set(value) {
            editor.also {
                it.putInt(KEY_SOUND_ID_SWITCH, value)
                it.commit()
            }
        }

    var soundIdRoll: Int
        get() {
            return preferences.getInt(KEY_SOUND_ID_ROLL, 0)
        }
        set(value) {
            editor.also {
                it.putInt(KEY_SOUND_ID_ROLL, value)
                it.commit()
            }
        }

    var freeSpinsLeft: Int
        get() {
            return preferences.getInt(KEY_FREE_LEFT_SPIN, 0)
        }
        set(value) {
            editor.also {
                it.putInt(KEY_FREE_LEFT_SPIN, value)
                it.commit()
            }
        }
    var isEnableVibrate : Boolean
        get() {
            return preferences.getBoolean(KEY_IS_ENABLE_VIBRATE, true)
        }
        set(value) {
            editor.also {
                it.putBoolean(KEY_IS_ENABLE_VIBRATE, value)
                it.commit()
            }
        }

    var isEnableSound : Boolean
        get() {
            return preferences.getBoolean(KEY_IS_ENABLE_SOUND, true)
        }
        set(value) {
            editor.also {
                it.putBoolean(KEY_IS_ENABLE_SOUND, value)
                it.commit()
            }
        }

    var isEnableMusic : Boolean
        get() {
            return preferences.getBoolean(KEY_IS_ENABLE_MUSIC, true)
        }
        set(value) {
            editor.also {
                it.putBoolean(KEY_IS_ENABLE_MUSIC, value)
                it.commit()
            }
        }

    var isSoundPoolReady : Boolean
        get() {
            return preferences.getBoolean(KEY_IS_SOUND_POOL_READY, false)
        }
        set(value) {
            editor.also {
                it.putBoolean(KEY_IS_SOUND_POOL_READY, value)
                it.commit()
            }
        }

    var isBack : Boolean
        get() {
            return preferences.getBoolean(KEY_IS_BACK, false)
        }
        set(value) {
            editor.also {
                it.putBoolean(KEY_IS_BACK, value)
                it.commit()
            }
        }

    var isLoading : Boolean
        get() {
            return preferences.getBoolean(KEY_IS_LOADING, false)
        }
        set(value) {
            editor.also {
                it.putBoolean(KEY_IS_LOADING, value)
                it.commit()
            }
        }

    var lastSpinTime : Long
        get() {
            return preferences.getLong(KEY_LAST_SPIN_TIME, 0)
        }
        set(value) {
            editor.also {
                it.putLong(KEY_LAST_SPIN_TIME, value)
                it.commit()
            }
        }


    /**
     * Current language selected
     */
    var currentLanguage : Language?
        get() {
            return getObject<Language>(KEY_CURRENT_LANGUAGE)
        }
        set(value) {
            putObject(value, KEY_CURRENT_LANGUAGE)
        }
    /**
     * Saves object into the Preferences.
     *
     * @param `object` Object of model class (of type [T]) to save
     * @param key Key with which Shared preferences to
     **/
    private fun putObject(`object`: Any?, key: String) {
        //Convert object to JSON String.
        try {
            val jsonString = GsonBuilder().create().toJson(`object`)
            //Save that String in SharedPreferences
            preferences.edit { putString(key, jsonString) }
        } catch (e: Throwable) {
            LogUtils.e(e.message)
        }
    }

    fun clearPreference(key: String) {
        preferences.edit { remove(key) }
    }

    /**
     * Used to retrieve object from the Preferences.
     *
     * @param key Shared Preference key with which object was saved.
     **/
    private inline fun <reified T> getObject(key: String): T? {
        //We read JSON String which was saved.
        val value = preferences.getString(key, null)
        //JSON String was found which means object can be read.
        //We convert this JSON String to model object. Parameter "c" (of
        //type Class < T >" is used to cast.
        return try {
            GsonBuilder().create().fromJson(value, T::class.java)
        } catch (e: Throwable) {
            LogUtils.e(e.message)
            null
        }
    }

}