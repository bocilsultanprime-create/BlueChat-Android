package com.bluechat

import android.content.Context
import android.net.Uri
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

object ChatMediaManager {

private const val MAX_IMAGE_SIZE = 5 * 1024 * 1024
private const val IMAGE_TYPE = 2

fun sendImage(
    context: Context,
    uri: Uri,
    output: DataOutputStream
) {

    val imageBytes = context.contentResolver
        .openInputStream(uri)
        ?.use { it.readBytes() }
        ?: throw IOException("Foto tidak bisa dibaca")

    if (imageBytes.size > MAX_IMAGE_SIZE) {
        throw IOException("Ukuran foto maksimal 5 MB")
    }

    synchronized(output) {
        output.writeInt(IMAGE_TYPE)
        output.writeInt(imageBytes.size)
        output.write(imageBytes)
        output.flush()
    }
}

fun receiveImage(
    input: DataInputStream,
    context: Context
): File {

    val size = input.readInt()

    if (size <= 0 || size > MAX_IMAGE_SIZE) {
        throw IOException("Ukuran foto tidak valid")
    }

    val imageBytes = ByteArray(size)
    input.readFully(imageBytes)

    val directory = File(
        context.filesDir,
        "chat_images"
    )

    if (!directory.exists()) {
        directory.mkdirs()
    }

    val imageFile = File(
        directory,
        "image_${System.currentTimeMillis()}.jpg"
    )

    FileOutputStream(imageFile).use {
        it.write(imageBytes)
    }

    return imageFile
}

}
