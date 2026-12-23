package com.bluechat

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class ChatListActivity : Activity() {

private val backgroundColor = Color.rgb(10, 16, 29)
private val cardColor = Color.rgb(20, 30, 48)
private val blueColor = Color.rgb(40, 130, 255)
private val textColor = Color.WHITE
private val mutedColor = Color.rgb(155, 170, 190)

override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    val root = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(24, 28, 24, 24)
        setBackgroundColor(backgroundColor)
    }

    val header = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    val title = TextView(this).apply {
        text = "Chats"
        textSize = 28f
        setTextColor(textColor)
        typeface = Typeface.DEFAULT_BOLD
    }

    val subtitle = TextView(this).apply {
        text = "Percakapan BlueChat"
        textSize = 14f
        setTextColor(mutedColor)
        setPadding(0, 6, 0, 0)
    }

    val titleContainer = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        addView(title)
        addView(subtitle)
    }

    header.addView(
        titleContainer,
        LinearLayout.LayoutParams(0, -2, 1f)
    )

    root.addView(header)

    val emptyCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        setPadding(24, 40, 24, 40)
        setBackgroundColor(cardColor)
    }

    val icon = TextView(this).apply {
        text = "💬"
        textSize = 48f
        gravity = Gravity.CENTER
    }

    val emptyTitle = TextView(this).apply {
        text = "Belum ada percakapan"
        textSize = 19f
        setTextColor(textColor)
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        setPadding(0, 18, 0, 8)
    }

    val emptyDescription = TextView(this).apply {
        text = "Hubungkan perangkat Bluetooth untuk mulai mengobrol."
        textSize = 14f
        setTextColor(mutedColor)
        gravity = Gravity.CENTER
    }

    emptyCard.addView(icon)
    emptyCard.addView(emptyTitle)
    emptyCard.addView(emptyDescription)

    val cardParams = LinearLayout.LayoutParams(
        -1,
        -2
    ).apply {
        topMargin = 32
    }

    root.addView(emptyCard, cardParams)

    val backButton = TextView(this).apply {
        text = "KEMBALI"
        textSize = 14f
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        setTextColor(Color.WHITE)
        setBackgroundColor(blueColor)
        setPadding(20, 16, 20, 16)
        setOnClickListener {
            finish()
        }
    }

    val buttonParams = LinearLayout.LayoutParams(
        -1,
        -2
    ).apply {
        topMargin = 24
    }

    root.addView(backButton, buttonParams)

    setContentView(root)
}

}
