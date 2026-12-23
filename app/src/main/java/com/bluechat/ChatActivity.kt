package com.bluechat

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*

class ChatActivity : Activity() {

    private lateinit var chatLayout: LinearLayout
    private lateinit var messageInput: EditText
    private lateinit var scrollView: ScrollView
    private lateinit var statusText: TextView
    private lateinit var sendButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createChatInterface()

        ChatSession.onIncomingMessage = { message ->
            runOnUiThread {
                addMessage(message, false)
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
            setBackgroundColor(Color.rgb(15, 20, 35))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 15, 20, 15)
            setBackgroundColor(Color.rgb(20, 35, 60))
        }

        val title = TextView(this).apply {
            text = "BlueChat"
            textSize = 23f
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
            setPadding(10, 10, 10, 10)
        }

        messageInput = EditText(this).apply {
            hint = "Ketik pesan..."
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
            sendButton.isEnabled = true
        } else {
            statusText.text = "● Disconnected"
            statusText.setTextColor(Color.RED)
            sendButton.isEnabled = false
        }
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

    private fun addMessage(message: String, isMine: Boolean) {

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

        scrollView.post {
            scrollView.fullScroll(ScrollView.FOCUS_DOWN)
        }
    }

    override fun onDestroy() {

        ChatSession.onIncomingMessage = null
        ChatSession.onConnectionChanged = null

        super.onDestroy()
    }
}
