package com.bluechat

import android.content.Context
import android.net.Uri
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.ByteArrayOutputStream

object ProfileManager {

    private const val PREF_NAME = "bluechat_profile"
    private const val KEY_USERNAME = "username"
    private const val KEY_PHOTO = "profile_photo"

    private const val MAX_PHOTO_SIZE = 512
    private const val PHOTO_QUALITY = 75

    private fun preferences(context: Context) =
        context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

    // GET USERNAME
    fun getUsername(context: Context): String {
        return preferences(context).getString(
            KEY_USERNAME,
            "BlueChat User"
        ) ?: "BlueChat User"
    }

    // SAVE USERNAME
    fun saveUsername(
        context: Context,
        username: String
    ) {
        preferences(context).edit()
            .putString(KEY_USERNAME, username.trim())
            .apply()
    }

    // GET PHOTO URI
    fun getPhoto(context: Context): Uri? {
        val photo = preferences(context).getString(
            KEY_PHOTO,
            null
        )

        return photo?.let { Uri.parse(it) }
    }

    // SAVE PHOTO URI
    fun savePhoto(
        context: Context,
        uri: Uri
    ) {
        preferences(context).edit()
            .putString(KEY_PHOTO, uri.toString())
            .apply()
    }

    // SAVE COMPLETE PROFILE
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

    // GET PHOTO AS BYTE ARRAY FOR BLUETOOTH
    fun getPhotoBytes(context: Context): ByteArray? {

        val uri = getPhoto(context) ?: return null

        return try {

            val resolver = context.contentResolver

            // Read image dimensions first
            val boundsOptions = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }

            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(
                    stream,
                    null,
                    boundsOptions
                )
            }

            if (boundsOptions.outWidth <= 0 ||
                boundsOptions.outHeight <= 0
            ) {
                return null
            }

            // Calculate sample size
            var sampleSize = 1

            while (
                boundsOptions.outWidth / sampleSize > MAX_PHOTO_SIZE * 2 ||
                boundsOptions.outHeight / sampleSize > MAX_PHOTO_SIZE * 2
            ) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.RGB_565
            }

            // Decode image
            val bitmap = resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(
                    stream,
                    null,
                    decodeOptions
                )
            } ?: return null

            try {

                // Resize image
                val ratio = minOf(
                    MAX_PHOTO_SIZE.toFloat() / bitmap.width,
                    MAX_PHOTO_SIZE.toFloat() / bitmap.height,
                    1f
                )

                val width = (bitmap.width * ratio).toInt()
                    .coerceAtLeast(1)

                val height = (bitmap.height * ratio).toInt()
                    .coerceAtLeast(1)

                val resized = if (
                    width != bitmap.width ||
                    height != bitmap.height
                ) {
                    Bitmap.createScaledBitmap(
                        bitmap,
                        width,
                        height,
                        true
                    )
                } else {
                    bitmap
                }

                try {

                    val output = ByteArrayOutputStream()

                    resized.compress(
                        Bitmap.CompressFormat.JPEG,
                        PHOTO_QUALITY,
                        output
                    )

                    output.toByteArray()

                } finally {
                    if (resized !== bitmap) {
                        resized.recycle()
                    }
                }

            } finally {
                bitmap.recycle()
            }

        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // CHECK PROFILE PHOTO
    fun hasPhoto(context: Context): Boolean {
        return getPhoto(context) != null
    }
}
