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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(15, 20, 35))
        }

        // Header
        val header = TextView(this).apply {
            text = "  BlueChat  •  Chat Room"
            textSize = 20f
            setTextColor(Color.WHITE)
            setPadding(20, 25, 20, 25)
            setBackgroundColor(Color.rgb(20, 35, 60))
        }

        // Area percakapan
        scrollView = ScrollView(this)

        chatLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(15, 15, 15, 15)
        }

        scrollView.addView(chatLayout)

        // Area input
        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(10, 10, 10, 10)
        }

        messageInput = EditText(this).apply {
            hint = "Ketik pesan..."
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            textSize = 15f
            setSingleLine(true)
            setBackgroundColor(Color.rgb(35, 45, 65))
        }

        val sendButton = Button(this).apply {
            text = "Kirim"
            setOnClickListener {
                val message = messageInput.text.toString().trim()

                if (message.isNotEmpty()) {
                    addMessage(message)
                    messageInput.text.clear()
                }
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

    private fun addMessage(message: String) {
        val text = TextView(this).apply {
            this.text = message
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(15, 12, 15, 12)
            setBackgroundColor(Color.rgb(0, 110, 180))
        }

        val params = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        params.gravity = Gravity.END
        params.setMargins(5, 5, 5, 10)

        chatLayout.addView(text, params)

        scrollView.post {
            scrollView.fullScroll(ScrollView.FOCUS_DOWN)
        }
    }
}
