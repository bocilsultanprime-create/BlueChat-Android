package com.bluechat

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.*

class ChatListActivity : Activity() {

    private val bgColor = Color.rgb(11, 16, 30)
    private val cardColor = Color.rgb(24, 33, 53)
    private val blue = Color.rgb(0, 170, 255)
    private val white = Color.WHITE
    private val muted = Color.rgb(155, 170, 190)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createInterface()
    }

    private fun createInterface() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 30, 22, 20)
            setBackgroundColor(bgColor)
        }

        // HEADER
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val title = TextView(this).apply {
            text = "Messages"
            textSize = 28f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
        }

        val logo = TextView(this).apply {
            text = "BLUECHAT"
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(blue)
            gravity = Gravity.CENTER
        }

        header.addView(
            title,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        header.addView(logo)

        root.addView(header)

        // SUBTITLE
        val subtitle = TextView(this).apply {
            text = "Percakapan pribadi kamu"
            textSize = 14f
            setTextColor(muted)
            setPadding(0, 6, 0, 20)
        }

        root.addView(subtitle)

        // SEARCH BAR
        val search = EditText(this).apply {
            hint = "Cari percakapan..."
            textSize = 14f
            setTextColor(white)
            setHintTextColor(muted)
            setSingleLine(true)
            setPadding(18, 14, 18, 14)
            setBackgroundColor(cardColor)
        }

        root.addView(
            search,
            LinearLayout.LayoutParams(-1, -2)
        )

        // EMPTY STATE
        val emptyContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(20, 50, 20, 50)
        }

        val icon = TextView(this).apply {
            text = "💬"
            textSize = 55f
            gravity = Gravity.CENTER
        }

        val emptyTitle = TextView(this).apply {
            text = "Belum ada percakapan"
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 10)
        }

        val emptyDescription = TextView(this).apply {
            text = "Hubungkan perangkat Bluetooth untuk mulai mengirim pesan."
            textSize = 14f
            setTextColor(muted)
            gravity = Gravity.CENTER
        }

        emptyContainer.addView(icon)
        emptyContainer.addView(emptyTitle)
        emptyContainer.addView(emptyDescription)

        root.addView(
            emptyContainer,
            LinearLayout.LayoutParams(
                -1,
                0,
                1f
            )
        )

        // BACK BUTTON
        val backButton = Button(this).apply {
            text = "KEMBALI KE BERANDA"
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            setBackgroundColor(blue)

            setOnClickListener {
                finish()
            }
        }

        root.addView(
            backButton,
            LinearLayout.LayoutParams(-1, -2)
        )

        setContentView(root)
    }
}
