package com.example.myimgtopdfscanner.pdfcreation

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import com.example.myimgtopdfscanner.utils.BitmapUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class Image2PdfConverter {
    companion object {
        fun convertImagesToPdf(context: Context, uris: List<Uri>, callback: PdfCreationCallback) {
            val pdfDocument = PdfDocument()

            try {
                uris.forEachIndexed { index, imageUri ->

                    // Load the image using ContentResolver
                    val bitmap = BitmapUtils.loadBitmapFromUri(context, imageUri)

                    // Create a PDF page matching the actual image dimensions to preserve quality
                    val pageInfo = PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height, index + 1).create()
                    val page = pdfDocument.startPage(pageInfo)
                    
                    // Draw the bitmap at full resolution on the page canvas
                    page.canvas.drawBitmap(bitmap, 0f, 0f, null)
                    pdfDocument.finishPage(page)
                    
                    // Recycle bitmap if it's large to save memory
                    if (!bitmap.isRecycled) {
                        bitmap.recycle() // Optional: be careful if bitmap is used elsewhere
                    }
                }
                savePdfDocument(context, pdfDocument, callback)


            } catch (e: Exception) {
                e.printStackTrace()
                callback.onPdfCreated(false, "Error creating PDF: ${e.message}")
            } finally {
                pdfDocument.close()
            }
        }

        private fun generatePdfFileName(): String {
            val dateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
            val date = Date()
            return "image2pdf_${dateFormat.format(date)}.pdf"
        }

        fun interface PdfCreationCallback {
            fun onPdfCreated(success: Boolean, message: String)
        }

        private fun savePdfDocument(context: Context, pdfDocument: PdfDocument, callback: PdfCreationCallback) {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, generatePdfFileName())
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val resolver = context.contentResolver
            val pdfUri = resolver.insert(MediaStore.Files.getContentUri("external"), contentValues)
            pdfUri?.let { uri ->
                resolver.openOutputStream(uri)?.use { outputStream ->
                    pdfDocument.writeTo(outputStream)
                    callback.onPdfCreated(true, "PDF saved in Download folder.")
                    openPdfDocument(context, uri)
                }
            } ?: callback.onPdfCreated(false, "Error saving PDF")
        }

        private fun openPdfDocument(context: Context, uri: Uri) {
            try {
                val openPdfIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/pdf")
                    flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                }
                context.startActivity(openPdfIntent)
            }
            catch (e: Exception) {
                Log.e("Image2PdfConverter", "Error opening PDF: ${e.message}")
                Toast.makeText(context, "Error opening PDF", Toast.LENGTH_SHORT).show()
            }

        }
    }


}