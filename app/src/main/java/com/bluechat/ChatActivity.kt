package com.bluechat

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.graphics.Color
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class ChatActivity : Activity() {

    private lateinit var chatLayout: LinearLayout
    private lateinit var messageInput: EditText
    private lateinit var scrollView: ScrollView
    private lateinit var statusText: TextView
    private lateinit var typingText: TextView

    private lateinit var sendButton: Button
    private lateinit var photoButton: Button
    private lateinit var voiceButton: Button

    private val messageStatusViews = mutableMapOf<String, TextView>()

    private var recorder: MediaRecorder? = null
    private var recordingFile: File? = null
    private var isRecording = false

    private var mediaPlayer: MediaPlayer? = null

    private val handler = Handler(Looper.getMainLooper())

    private var localTyping = false
    private var typingAnimationRunning = false
    private var typingDots = 0

    companion object {
        private const val REQUEST_PHOTO = 201
        private const val REQUEST_MICROPHONE = 301

        private const val MAX_AUDIO_SIZE = 3 * 1024 * 1024
        private const val MAX_RECORDING_TIME = 60_000L
    }

    private val recordingTimeout = Runnable {
        if (isRecording) {
            Toast.makeText(
                this,
                "Batas rekaman 60 detik tercapai",
                Toast.LENGTH_SHORT
            ).show()

            stopRecordingAndSend()
        }
    }

    private val stopTypingRunnable = Runnable {
        if (localTyping) {
            localTyping = false
            ChatSession.sendTyping(false)
        }
    }

    private val typingAnimationRunnable = object : Runnable {
        override fun run() {

            if (!typingAnimationRunning) return

            typingDots = (typingDots % 3) + 1

            typingText.text = "Sedang mengetik" + ".".repeat(typingDots)

            handler.postDelayed(this, 400)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createChatInterface()

        ChatSession.onIncomingMessage = { message ->
            runOnUiThread {
                addMessage(message, false)
            }
        }

        ChatSession.onIncomingChatMessage = { messageId, message ->
            runOnUiThread {

                addMessage(message, false)

                // Pesan sudah ditampilkan, kirim status dibaca.
                ChatSession.sendReadReceipt(messageId)
            }
        }

        ChatSession.onMessageSent = { messageId ->
            runOnUiThread {
                updateMessageStatus(messageId, "✓")
            }
        }

        ChatSession.onMessageDelivered = { messageId ->
            runOnUiThread {
                updateMessageStatus(messageId, "✓✓")
            }
        }

        ChatSession.onMessageRead = { messageId ->
            runOnUiThread {
                updateMessageStatus(messageId, "✓✓", true)
            }
        }

        ChatSession.onTypingChanged = { isTyping ->
            runOnUiThread {
                showRemoteTyping(isTyping)
            }
        }

        ChatSession.onIncomingImage = { bytes ->
            runOnUiThread {
                addImageMessage(bytes, false)
            }
        }

        ChatSession.onIncomingAudio = { bytes ->
            runOnUiThread {
                addAudioMessage(bytes, false)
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

        typingText = TextView(this).apply {
            text = ""
            textSize = 13f
            setTextColor(Color.CYAN)
            visibility = android.view.View.GONE
        }

        val disconnectButton = Button(this).apply {
            text = "PUTUSKAN KONEKSI"

            setOnClickListener {
                if (isRecording) {
                    cancelRecording()
                }

                ChatSession.disconnect()
                finish()
            }
        }

        header.addView(title)
        header.addView(statusText)
        header.addView(typingText)
        header.addView(disconnectButton)

        scrollView = ScrollView(this)

        chatLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(15, 15, 15, 15)
        }

        scrollView.addView(chatLayout)

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(5, 8, 5, 8)
            gravity = Gravity.CENTER_VERTICAL
        }

        photoButton = Button(this).apply {
            text = "📷"

            setOnClickListener {
                openPhotoPicker()
            }
        }

        messageInput = EditText(this).apply {
            hint = "Ketik pesan..."
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            setSingleLine(true)

            addTextChangedListener(object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {

                    if (!ChatSession.isConnected) return

                    if (!s.isNullOrEmpty()) {

                        if (!localTyping) {
                            localTyping = true
                            ChatSession.sendTyping(true)
                        }

                        handler.removeCallbacks(stopTypingRunnable)

                        handler.postDelayed(
                            stopTypingRunnable,
                            1200
                        )

                    } else {

                        handler.removeCallbacks(stopTypingRunnable)

                        if (localTyping) {
                            localTyping = false
                            ChatSession.sendTyping(false)
                        }
                    }
                }

                override fun afterTextChanged(s: Editable?) {
                }
            })
        }

        sendButton = Button(this).apply {
            text = "Kirim"

            setOnClickListener {
                sendMessage()
            }
        }

        voiceButton = Button(this).apply {
            text = "🎙️"

            setOnClickListener {
                toggleRecording()
            }
        }

        bottom.addView(photoButton)

        bottom.addView(
            messageInput,
            LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
            )
        )

        bottom.addView(sendButton)
        bottom.addView(voiceButton)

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

            showRemoteTyping(false)

            if (localTyping) {
                localTyping = false
                handler.removeCallbacks(stopTypingRunnable)
            }
        }

        sendButton.isEnabled = connected
        photoButton.isEnabled = connected
        voiceButton.isEnabled = connected && !isRecording
    }

    private fun sendMessage() {

        val message = messageInput.text.toString().trim()

        if (message.isEmpty()) return

        if (!ChatSession.isConnected) {
            showToast("Bluetooth belum terhubung!")
            return
        }

        val messageId = UUID.randomUUID().toString()

        ChatSession.sendChatMessage(messageId, message)

        addMessage(message, true, messageId)

        messageInput.text.clear()

        handler.removeCallbacks(stopTypingRunnable)

        if (localTyping) {
            localTyping = false
            ChatSession.sendTyping(false)
        }
    }

    private fun addMessage(
        message: String,
        isMine: Boolean,
        messageId: String? = null
    ) {

        val bubble = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 12, 18, 8)

            setBackgroundColor(
                if (isMine) {
                    Color.rgb(0, 110, 180)
                } else {
                    Color.rgb(55, 65, 85)
                }
            )
        }

        val text = TextView(this).apply {
            this.text = message
            textSize = 16f
            setTextColor(Color.WHITE)
        }

        bubble.addView(text)

        if (isMine && messageId != null) {

            val receipt = TextView(this).apply {
                this.text = "✓"
                textSize = 12f
                gravity = Gravity.END
                setTextColor(Color.LTGRAY)
            }

            bubble.addView(receipt)

            messageStatusViews[messageId] = receipt
        }

        addBubble(bubble, isMine)
    }

    private fun updateMessageStatus(
        messageId: String,
        status: String,
        isRead: Boolean = false
    ) {

        val statusView = messageStatusViews[messageId] ?: return

        statusView.text = status

        statusView.setTextColor(
            if (isRead) {
                Color.CYAN
            } else {
                Color.LTGRAY
            }
        )
    }

    private fun showRemoteTyping(isTyping: Boolean) {

        if (isTyping) {

            typingText.visibility = android.view.View.VISIBLE

            if (!typingAnimationRunning) {

                typingAnimationRunning = true
                typingDots = 0

                handler.removeCallbacks(typingAnimationRunnable)
                handler.post(typingAnimationRunnable)
            }

        } else {

            typingAnimationRunning = false

            handler.removeCallbacks(typingAnimationRunnable)

            typingText.text = ""
            typingText.visibility = android.view.View.GONE
        }
    }

    private fun openPhotoPicker() {

        if (!ChatSession.isConnected) {
            showToast("Bluetooth belum terhubung")
            return
        }

        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            type = "image/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }

        startActivityForResult(intent, REQUEST_PHOTO)
    }

    @Deprecated("Deprecated in Android API")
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

            sendImage(uri)
        }
    }

    private fun sendImage(uri: Uri) {

        try {
            val bitmap = contentResolver
                .openInputStream(uri)
                ?.use {
                    BitmapFactory.decodeStream(it)
                }

            if (bitmap == null) {
                showToast("Foto tidak bisa dibaca")
                return
            }

            val output = java.io.ByteArrayOutputStream()

            bitmap.compress(
                android.graphics.Bitmap.CompressFormat.JPEG,
                75,
                output
            )

            val bytes = output.toByteArray()

            if (bytes.size > 5 * 1024 * 1024) {
                showToast("Foto maksimal 5 MB")
                return
            }

            ChatSession.sendImage(bytes)

            addImageMessage(bytes, true)

        } catch (e: Exception) {
            showToast("Gagal mengirim foto: ${e.message}")
        }
    }

    private fun addImageMessage(
        bytes: ByteArray,
        isMine: Boolean
    ) {

        val bitmap = BitmapFactory.decodeByteArray(
            bytes,
            0,
            bytes.size
        ) ?: return

        val image = ImageView(this).apply {
            setImageBitmap(bitmap)
            adjustViewBounds = true
            maxWidth = 550
            maxHeight = 550
            setPadding(8, 8, 8, 8)
        }

        addBubble(image, isMine)
    }

    private fun toggleRecording() {

        if (!ChatSession.isConnected) {
            showToast("Bluetooth belum terhubung")
            return
        }

        if (isRecording) {
            stopRecordingAndSend()
            return
        }

        if (
            checkSelfPermission(Manifest.permission.RECORD_AUDIO) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO),
                REQUEST_MICROPHONE
            )
            return
        }

        startRecording()
    }

    private fun startRecording() {

        try {

            val file = File(
                cacheDir,
                "voice_${System.currentTimeMillis()}.m4a"
            )

            val newRecorder = MediaRecorder()

            newRecorder.setAudioSource(
                MediaRecorder.AudioSource.MIC
            )

            newRecorder.setOutputFormat(
                MediaRecorder.OutputFormat.MPEG_4
            )

            newRecorder.setAudioEncoder(
                MediaRecorder.AudioEncoder.AAC
            )

            newRecorder.setAudioEncodingBitRate(64000)
            newRecorder.setAudioSamplingRate(44100)

            newRecorder.setOutputFile(file.absolutePath)

            newRecorder.prepare()
            newRecorder.start()

            recorder = newRecorder
            recordingFile = file
            isRecording = true

            voiceButton.text = "⏹ Stop"
            voiceButton.isEnabled = true

            sendButton.isEnabled = false
            photoButton.isEnabled = false

            showToast("Merekam suara...")

            handler.postDelayed(
                recordingTimeout,
                MAX_RECORDING_TIME
            )

        } catch (e: Exception) {

            recorder?.release()
            recorder = null
            isRecording = false

            showToast("Gagal memulai rekaman")
        }
    }

    private fun stopRecordingAndSend() {

        if (!isRecording) return

        handler.removeCallbacks(recordingTimeout)

        val file = recordingFile

        try {

            recorder?.stop()

        } catch (e: RuntimeException) {

            showToast("Rekaman terlalu singkat atau gagal")

            file?.delete()

            releaseRecorder()
            updateConnectionStatus(ChatSession.isConnected)

            return
        }

        releaseRecorder()

        if (file == null || !file.exists()) {
            showToast("File rekaman tidak ditemukan")
            updateConnectionStatus(ChatSession.isConnected)
            return
        }

        try {

            val bytes = file.readBytes()

            if (bytes.isEmpty() || bytes.size > MAX_AUDIO_SIZE) {
                showToast("Ukuran voice note tidak valid")
                file.delete()
                updateConnectionStatus(ChatSession.isConnected)
                return
            }

            if (!ChatSession.isConnected) {
                showToast("Koneksi Bluetooth terputus")
                file.delete()
                updateConnectionStatus(false)
                return
            }

            ChatSession.sendAudio(bytes)

            addAudioMessage(bytes, true)

            showToast("Voice note dikirim")

        } catch (e: Exception) {

            showToast("Gagal mengirim voice note")

        } finally {

            file.delete()

            updateConnectionStatus(ChatSession.isConnected)
        }
    }

    private fun releaseRecorder() {

        try {
            recorder?.release()
        } catch (_: Exception) {
        }

        recorder = null
        recordingFile = null
        isRecording = false
    }

    private fun cancelRecording() {

        handler.removeCallbacks(recordingTimeout)

        try {
            recorder?.stop()
        } catch (_: Exception) {
        }

        releaseRecorder()

        updateConnectionStatus(ChatSession.isConnected)
    }

    private fun addAudioMessage(
        bytes: ByteArray,
        isMine: Boolean
    ) {

        val audioFile = File(
            cacheDir,
            "received_voice_${System.currentTimeMillis()}.m4a"
        )

        try {
            FileOutputStream(audioFile).use {
                it.write(bytes)
            }
        } catch (e: Exception) {
            showToast("Voice note gagal disimpan")
            return
        }

        val button = Button(this).apply {

            text = if (isMine) {
                "▶ Voice Note Terkirim"
            } else {
                "▶ Voice Note Diterima"
            }

            setOnClickListener {
                playAudio(audioFile)
            }
        }

        addBubble(button, isMine)
    }

    private fun playAudio(file: File) {

        try {

            mediaPlayer?.release()
            mediaPlayer = null

            val player = MediaPlayer()

            mediaPlayer = player

            player.setDataSource(file.absolutePath)

            player.setOnPreparedListener {
                it.start()
                showToast("Memutar voice note")
            }

            player.setOnCompletionListener {
                it.release()
                if (mediaPlayer === it) {
                    mediaPlayer = null
                }
            }

            player.setOnErrorListener { mp, _, _ ->
                mp.release()
                if (mediaPlayer === mp) {
                    mediaPlayer = null
                }
                showToast("Gagal memutar audio")
                true
            }

            player.prepareAsync()

        } catch (e: Exception) {

            mediaPlayer?.release()
            mediaPlayer = null

            showToast("Audio tidak bisa diputar")
        }
    }

    private fun addBubble(
        view: android.view.View,
        isMine: Boolean
    ) {

        val params = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        params.gravity =
            if (isMine) Gravity.END else Gravity.START

        params.setMargins(5, 5, 5, 10)

        chatLayout.addView(view, params)

        scrollView.post {
            scrollView.fullScroll(ScrollView.FOCUS_DOWN)
        }
    }

    private fun showToast(message: String) {

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (requestCode == REQUEST_MICROPHONE) {

            if (
                grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            ) {
                startRecording()
            } else {
                showToast("Izin mikrofon diperlukan untuk voice note")
            }
        }
    }

    override fun onDestroy() {

        handler.removeCallbacks(recordingTimeout)
        handler.removeCallbacks(stopTypingRunnable)
        handler.removeCallbacks(typingAnimationRunnable)

        if (localTyping && ChatSession.isConnected) {
            ChatSession.sendTyping(false)
        }

        if (isRecording) {
            cancelRecording()
        }

        mediaPlayer?.release()
        mediaPlayer = null

        ChatSession.onIncomingMessage = null
        ChatSession.onIncomingChatMessage = null
        ChatSession.onIncomingImage = null
        ChatSession.onIncomingAudio = null
        ChatSession.onConnectionChanged = null

        ChatSession.onMessageSent = null
        ChatSession.onMessageDelivered = null
        ChatSession.onMessageRead = null
        ChatSession.onTypingChanged = null

        super.onDestroy()
    }
}
