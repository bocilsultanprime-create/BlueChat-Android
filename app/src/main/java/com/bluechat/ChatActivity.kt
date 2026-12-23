package com.bluechat

import android.app.Activity
import android.os.Bundle
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import java.io.ByteArrayOutputStream

class ChatActivity : Activity() {

private lateinit var chatLayout: LinearLayout
private lateinit var messageInput: EditText
private lateinit var scrollView: ScrollView
private lateinit var statusText: TextView
private lateinit var sendButton: Button
private lateinit var imageButton: Button

private val imagePickerCode = 200

private val maxImageSize = 5 * 1024 * 1024

override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    createChatInterface()

    ChatSession.onIncomingMessage = { message ->
        runOnUiThread {
            addMessage(message, false)
        }
    }

    ChatSession.onIncomingImage = { imageBytes ->
        runOnUiThread {
            addImage(imageBytes, false)
        }
    }

    ChatSession.onConnectionChanged = { connected ->
        runOnUiThread {
            updateConnectionStatus(connected)
        }
    }

    updateConnectionStatus(ChatSession.isConnected)
    ChatSession.startListening()
}

private fun createChatInterface() {

    val root = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(Color.rgb(11, 16, 30))
    }

    val header = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(20, 15, 20, 15)
        setBackgroundColor(Color.rgb(24, 33, 53))
    }

    val title = TextView(this).apply {
        text = "BLUECHAT"
        textSize = 23f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(Color.CYAN)
    }

    statusText = TextView(this).apply {
        textSize = 13f
        setTextColor(Color.WHITE)
    }

    val disconnectButton = Button(this).apply {
        text = "PUTUSKAN KONEKSI"

        setOnClickListener {
            ChatSession.disconnect()
            finish()
        }
    }

    header.addView(title)
    header.addView(statusText)
    header.addView(disconnectButton)

    scrollView = ScrollView(this)

    chatLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(15, 15, 15, 15)
    }

    scrollView.addView(chatLayout)

    val bottom = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(8, 8, 8, 8)
        setBackgroundColor(Color.rgb(24, 33, 53))
    }

    imageButton = Button(this).apply {
        text = "＋"
        textSize = 20f

        setOnClickListener {
            openGallery()
        }
    }

    messageInput = EditText(this).apply {
        hint = "Ketik pesan..."
        textSize = 15f
        setTextColor(Color.WHITE)
        setHintTextColor(Color.GRAY)
        setSingleLine(true)
    }

    sendButton = Button(this).apply {
        text = "Kirim"

        setOnClickListener {
            sendMessage()
        }
    }

    bottom.addView(imageButton)

    bottom.addView(
        messageInput,
        LinearLayout.LayoutParams(
            0,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            1f
        )
    )

    bottom.addView(sendButton)

    root.addView(header)

    root.addView(
        scrollView,
        LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0,
            1f
        )
    )

    root.addView(bottom)

    setContentView(root)
}

private fun updateConnectionStatus(connected: Boolean) {

    if (connected) {
        statusText.text = "● Bluetooth Connected"
        statusText.setTextColor(Color.GREEN)
    } else {
        statusText.text = "● Disconnected"
        statusText.setTextColor(Color.RED)
    }

    sendButton.isEnabled = connected
    imageButton.isEnabled = connected
}

private fun sendMessage() {

    val message = messageInput.text.toString().trim()

    if (message.isEmpty()) return

    if (!ChatSession.isConnected) {
        Toast.makeText(
            this,
            "Bluetooth belum terhubung!",
            Toast.LENGTH_SHORT
        ).show()
        return
    }

    ChatSession.sendMessage(message)

    addMessage(message, true)

    messageInput.text.clear()
}

private fun openGallery() {

    if (!ChatSession.isConnected) {
        Toast.makeText(
            this,
            "Hubungkan Bluetooth dahulu",
            Toast.LENGTH_SHORT
        ).show()
        return
    }

    val intent = android.content.Intent(
        android.content.Intent.ACTION_OPEN_DOCUMENT
    ).apply {
        type = "image/*"
        addCategory(android.content.Intent.CATEGORY_OPENABLE)
    }

    startActivityForResult(intent, imagePickerCode)
}

@Deprecated("Deprecated in Android API")
override fun onActivityResult(
    requestCode: Int,
    resultCode: Int,
    data: android.content.Intent?
) {
    super.onActivityResult(requestCode, resultCode, data)

    if (requestCode == imagePickerCode &&
        resultCode == RESULT_OK
    ) {

        val uri: Uri = data?.data ?: return

        sendImage(uri)
    }
}

private fun sendImage(uri: Uri) {

    try {

        val bitmap = contentResolver
            .openInputStream(uri)
            ?.use {
                BitmapFactory.decodeStream(it)
            } ?: throw Exception("Foto tidak bisa dibuka")

        val output = ByteArrayOutputStream()

        bitmap.compress(
            android.graphics.Bitmap.CompressFormat.JPEG,
            75,
            output
        )

        val imageBytes = output.toByteArray()

        bitmap.recycle()

        if (imageBytes.size > maxImageSize) {
            Toast.makeText(
                this,
                "Foto terlalu besar",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        ChatSession.sendImage(imageBytes)

        addImage(imageBytes, true)

    } catch (e: Exception) {

        Toast.makeText(
            this,
            "Gagal mengirim foto: ${e.message}",
            Toast.LENGTH_LONG
        ).show()
    }
}

private fun addMessage(
    message: String,
    isMine: Boolean
) {

    val text = TextView(this).apply {
        this.text = message
        textSize = 16f
        setTextColor(Color.WHITE)
        setPadding(18, 12, 18, 12)

        setBackgroundColor(
            if (isMine) {
                Color.rgb(0, 110, 180)
            } else {
                Color.rgb(55, 65, 85)
            }
        )
    }

    val params = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.WRAP_CONTENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    params.gravity =
        if (isMine) Gravity.END else Gravity.START

    params.setMargins(5, 5, 5, 10)

    chatLayout.addView(text, params)

    scrollToBottom()
}

private fun addImage(
    imageBytes: ByteArray,
    isMine: Boolean
) {

    val bitmap = BitmapFactory.decodeByteArray(
        imageBytes,
        0,
        imageBytes.size
    ) ?: return

    val image = ImageView(this).apply {
        setImageBitmap(bitmap)
        adjustViewBounds = true
        scaleType = ImageView.ScaleType.FIT_CENTER
        setBackgroundColor(Color.rgb(35, 45, 65))
    }

    val params = LinearLayout.LayoutParams(
        240,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    params.gravity =
        if (isMine) Gravity.END else Gravity.START

    params.setMargins(5, 8, 5, 12)

    chatLayout.addView(image, params)

    scrollToBottom()
}

private fun scrollToBottom() {
    scrollView.post {
        scrollView.fullScroll(ScrollView.FOCUS_DOWN)
    }
}

override fun onDestroy() {

    ChatSession.onIncomingMessage = null
    ChatSession.onIncomingImage = null
    ChatSession.onConnectionChanged = null

    super.onDestroy()
}

}
