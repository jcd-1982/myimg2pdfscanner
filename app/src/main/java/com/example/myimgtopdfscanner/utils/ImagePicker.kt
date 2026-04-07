package com.example.myimgtopdfscanner.utils

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher

class ImagePicker () {

    companion object {
        fun pickImages(getMultipleContents: ActivityResultLauncher<Intent>) {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
                putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            }
            getMultipleContents.launch(intent)
        }

        fun extractUrisFromResult (result:ActivityResult?) : List<Uri>? {
            var uris: List<Uri>? = null
            result?.let { itResult ->
                if (itResult.resultCode == Activity.RESULT_OK && itResult.data != null) {
                    uris = extractUris(result)
                }
                else {
                    Log.i("ImagePicker", "No result from image picker")
                    Log.i("ImagePicker", "result.resultCode = ${itResult.resultCode}")
                    Log.i("ImagePicker", "result.data = ${itResult.data}")
                }
            } ?: run {
                Log.i("ImagePicker", "No result from image picker")
            }
            return uris
        }

        private fun extractUris(result: ActivityResult): MutableList<Uri> {
            val uris = mutableListOf<Uri>()
            result.data?.let { data ->
                extractUrisFromClipData(data, uris)
                extractSingleUri(data, uris)
            }
            return uris
        }
        private fun extractSingleUri(data: Intent, uris: MutableList<Uri>) {
            if (data.clipData == null) {
                data.data?.let { uri ->
                    uris.add(uri)
                }
            }
        }

        private fun extractUrisFromClipData(data: Intent, uris: MutableList<Uri>) {
            data.clipData?.let { clipData ->
                for (i in 0 until clipData.itemCount) {
                    clipData.getItemAt(i)?.uri?.let { uri ->
                        uris.add(uri)
                    }
                }
            }
        }
    }


}