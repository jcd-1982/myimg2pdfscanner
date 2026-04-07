package com.example.myimgtopdfscanner.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.net.Uri
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BitmapUtils {

    companion object {
        fun scaleBitmapToPageSize(bitmap: Bitmap, pageWidth: Int, pageHeight: Int): Bitmap {
            val scaleFactor = Math.min(pageWidth.toFloat() / bitmap.width, pageHeight.toFloat() / bitmap.height)
            val scaledWidth = (bitmap.width * scaleFactor).toInt()
            val scaledHeight = (bitmap.height * scaleFactor).toInt()
            return Bitmap.createScaledBitmap(bitmap, scaledWidth, scaledHeight, true)
        }

        fun loadBitmapFromUri(context: Context, imageUri: Uri): Bitmap {
            val inputStream = context.contentResolver.openInputStream(imageUri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            Log.d("BitmapUtils", "Loaded bitmap from URI: $bitmap")
            inputStream?.close()
            return bitmap
        }

        /**
         * Generates a ColorMatrix for brightness adjustment.
         * @param progress value between 0 and 200 (100 is neutral)
         */
        fun getBrightnessMatrix(progress: Int): ColorMatrix {
            val scale = progress / 100.0f
            return ColorMatrix().apply {
                setScale(scale, scale, scale, 1.0f)
            }
        }

        /**
         * Generates a ColorMatrix for contrast adjustment.
         * @param progress value between 0 and 200 (100 is neutral)
         */
        fun getContrastMatrix(progress: Int): ColorMatrix {
            val scale = (progress / 100.0f) + 1f
            val translate = (-.5f * scale + .5f) * 255f
            return ColorMatrix(floatArrayOf(
                scale, 0f, 0f, 0f, translate,
                0f, scale, 0f, 0f, translate,
                0f, 0f, scale, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            ))
        }

        fun applyColorMatrix(bitmap: Bitmap, colorMatrix: ColorMatrix): Bitmap {
            val config = bitmap.config ?: Bitmap.Config.ARGB_8888
            val result = Bitmap.createBitmap(bitmap.width, bitmap.height, config)
            val canvas = Canvas(result)
            val paint = Paint().apply {
                colorFilter = ColorMatrixColorFilter(colorMatrix)
            }
            canvas.drawBitmap(bitmap, 0f, 0f, paint)
            return result
        }

        fun applyFilters(bitmap: Bitmap, brightness: Int, contrast: Int): Bitmap {
            val colorMatrix = ColorMatrix()
            colorMatrix.postConcat(getContrastMatrix(contrast))
            colorMatrix.postConcat(getBrightnessMatrix(brightness))
            return applyColorMatrix(bitmap, colorMatrix)
        }

        fun saveBitmapToPath(bitmap: Bitmap, path: String): Uri? {
            val fileName = SimpleDateFormat(
                "yyyyMMddHHmmss",
                Locale.getDefault()
            ).format(Date()) + "-enhancedImage.jpg"
            val cacheFile = File(path, fileName)

            var fileOutputStream: FileOutputStream? = null
            try {
                fileOutputStream = FileOutputStream(cacheFile)
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fileOutputStream)
            } catch (e: Exception) {
                e.printStackTrace()
                return null
            } finally {
                try {
                    fileOutputStream?.flush()
                    fileOutputStream?.close()
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
            return Uri.fromFile(cacheFile)
        }
    }

}