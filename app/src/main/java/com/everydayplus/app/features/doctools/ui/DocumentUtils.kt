package com.everydayplus.app.features.doctools.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream

object DocumentUtils {

    fun createPdfFromImages(context: Context, bitmaps: List<Bitmap>, fileName: String): File? {
        if (bitmaps.isEmpty()) return null
        return try {
            val document = PdfDocument()
            bitmaps.forEachIndexed { index, bitmap ->
                val pageInfo = PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height, index + 1).create()
                val page = document.startPage(pageInfo)
                page.canvas.drawBitmap(bitmap, 0f, 0f, null)
                document.finishPage(page)
            }
            val dir = File(context.filesDir, "documents").apply { mkdirs() }
            val file = File(dir, "$fileName.pdf")
            FileOutputStream(file).use { out -> document.writeTo(out) }
            document.close()
            file
        } catch (e: Exception) {
            null
        }
    }

    fun uriToBitmap(context: Context, uri: Uri): Bitmap? {
        return try {
            if (android.os.Build.VERSION.SDK_INT >= 28) {
                val source = android.graphics.ImageDecoder.createSource(context.contentResolver, uri)
                android.graphics.ImageDecoder.decodeBitmap(source)
            } else {
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
            }
        } catch (e: Exception) {
            null
        }
    }
}
