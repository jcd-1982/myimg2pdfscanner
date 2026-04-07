package com.example.myimgtopdfscanner.imageedit

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import com.yalantis.ucrop.UCrop


class UCropManager() {

    companion object {

        fun startUCrop(
            uCropLauncher: ActivityResultLauncher<Intent>,
            sourceUri: Uri,
            destinationUri: Uri,
            context: Context
        ) {
            val options = UCrop.Options().apply {
                setFreeStyleCropEnabled(true)
                setCompressionFormat(android.graphics.Bitmap.CompressFormat.JPEG)
                setCompressionQuality(100)
            }
            val intent = UCrop.of(sourceUri, destinationUri).withOptions(options).getIntent(context)
            uCropLauncher.launch(intent)
        }

        fun handleUCropResult(resultCode: Int, data: Intent?): Uri? {
            if (resultCode == Activity.RESULT_OK && data != null) {
                val resultUri = UCrop.getOutput(data)
                if (resultUri != null) {
                    return resultUri
                } else {
                    Log.e("ImageEditActivity", "UCrop resultUri is null")
                }
            }
            else if (resultCode == UCrop.RESULT_ERROR) {
                val cropError = UCrop.getError(data!!)
                Log.e("ImageEditActivity", "UCrop error: $cropError")
            }
            return null
        }
    }
}