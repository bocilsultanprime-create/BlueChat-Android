package com.bluechat

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*

class ProfileActivity : Activity() {

    private lateinit var profileImage: ImageView
    private lateinit var usernameInput: EditText

    private var selectedPhoto: Uri? = null

    companion object {
        private const val REQUEST_PHOTO = 200
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createInterface()
        loadProfile()
    }

    private fun createInterface() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(25, 35, 25, 25)
            setBackgroundColor(Color.rgb(12, 16, 29))
        }

        val title = TextView(this).apply {
            text = "My Profile"
            textSize = 30f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "Customize your BlueChat identity"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        profileImage = ImageView(this).apply {
            setBackgroundColor(Color.rgb(35, 50, 75))
            scaleType = ImageView.ScaleType.CENTER_CROP
            clipToOutline = true
        }

        val imageParams = LinearLayout.LayoutParams(
            150,
            150
        ).apply {
            gravity = Gravity.CENTER
            topMargin = 40
            bottomMargin = 15
        }

        val photoButton = Button(this).apply {
            text = "CHANGE PHOTO"

            setOnClickListener {
                openGallery()
            }
        }

        val usernameTitle = TextView(this).apply {
            text = "Username"
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(0, 35, 0, 10)
        }

        usernameInput = EditText(this).apply {
            hint = "Enter your username"
            textSize = 16f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            setSingleLine(true)
            setPadding(18, 12, 18, 12)
            setBackgroundColor(Color.rgb(35, 42, 60))
        }

        val saveButton = Button(this).apply {
            text = "SAVE PROFILE"

            setOnClickListener {
                saveProfile()
            }
        }

        val backButton = Button(this).apply {
            text = "BACK"

            setOnClickListener {
                finish()
            }
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(profileImage, imageParams)
        root.addView(photoButton)
        root.addView(usernameTitle)
        root.addView(usernameInput)

        root.addView(
            saveButton,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 25
            }
        )

        root.addView(backButton)

        setContentView(root)
    }

    private fun loadProfile() {

        usernameInput.setText(
            ProfileManager.getUsername(this)
        )

        val photo = ProfileManager.getPhoto(this)

        if (photo != null) {
            try {
                profileImage.setImageURI(photo)
            } catch (_: Exception) {
                profileImage.setImageDrawable(null)
            }
        }
    }

    private fun openGallery() {

        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            type = "image/*"
            addCategory(Intent.CATEGORY_OPENABLE)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }

        startActivityForResult(intent, REQUEST_PHOTO)
    }

    @Deprecated("Using activity result callback")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (
            requestCode == REQUEST_PHOTO &&
            resultCode == RESULT_OK
        ) {
            val uri = data?.data ?: return

            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )

                selectedPhoto = uri
                profileImage.setImageURI(uri)

            } catch (e: Exception) {
                Toast.makeText(
                    this,
                    "Gagal membuka foto",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun saveProfile() {

        val username = usernameInput.text.toString().trim()

        if (username.isEmpty()) {
            usernameInput.error = "Username tidak boleh kosong"
            return
        }

        if (username.length > 24) {
            usernameInput.error = "Maksimal 24 karakter"
            return
        }

        ProfileManager.saveProfile(
            this,
            username,
            selectedPhoto
        )

        Toast.makeText(
            this,
            "Profil berhasil disimpan!",
            Toast.LENGTH_SHORT
        ).show()

        finish()
    }
}
