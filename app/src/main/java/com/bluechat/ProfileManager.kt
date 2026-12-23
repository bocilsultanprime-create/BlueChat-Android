package com.bluechat

import android.content.Context
import android.net.Uri

object ProfileManager {

    private const val PREF_NAME = "bluechat_profile"
    private const val KEY_USERNAME = "username"
    private const val KEY_PHOTO = "profile_photo"

    private fun preferences(context: Context) =
        context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

    fun getUsername(context: Context): String {
        return preferences(context).getString(
            KEY_USERNAME,
            "BlueChat User"
        ) ?: "BlueChat User"
    }

    fun saveUsername(
        context: Context,
        username: String
    ) {
        preferences(context).edit()
            .putString(KEY_USERNAME, username)
            .apply()
    }

    fun getPhoto(context: Context): Uri? {
        val photo = preferences(context).getString(
            KEY_PHOTO,
            null
        )

        return photo?.let { Uri.parse(it) }
    }

    fun savePhoto(
        context: Context,
        uri: Uri
    ) {
        preferences(context).edit()
            .putString(KEY_PHOTO, uri.toString())
            .apply()
    }

    fun saveProfile(
        context: Context,
        username: String,
        uri: Uri?
    ) {
        saveUsername(context, username)

        if (uri != null) {
            savePhoto(context, uri)
        }
    }
}
