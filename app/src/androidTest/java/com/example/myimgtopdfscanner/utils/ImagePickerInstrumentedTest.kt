package com.example.myimgtopdfscanner.utils

import android.app.Activity
import android.content.ClipData
import android.content.Intent
import android.net.Uri
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import io.mockk.mockk
import io.mockk.verify
import org.junit.Test

class ImagePickerInstrumentedTest {

    @Test
    fun testImagePickerLaunchesIntent() {
        val mockedLauncher = mockk<ActivityResultLauncher<Intent>>(relaxed = true)
        ImagePicker.pickImages(mockedLauncher)
        verify { mockedLauncher.launch(any()) }
    }

    @Test
    fun testExtractUrisFromResult_ResultOkWithOneUri() {
        val mockUri1 = mockk<Uri>()
        val mockData = Intent().apply {data=mockUri1}
        val mockActivityResult = ActivityResult(Activity.RESULT_OK, mockData)
        val uris = ImagePicker.extractUrisFromResult(mockActivityResult)
        assert(uris != null)
    }

    @Test
    fun testExtractUrisFromResult_ResultOkWithSeveralUri() {
        val mockUri1 = mockk<Uri>()
        val mockData = Intent().apply {
            val clipDataItem = ClipData.Item(mockUri1)
            val clipData = ClipData("label", arrayOf("image/*"), clipDataItem)
            clipData.addItem(clipDataItem)
            this.clipData = clipData
        }
        val mockActivityResult = ActivityResult(Activity.RESULT_OK, mockData)
        val uris = ImagePicker.extractUrisFromResult(mockActivityResult)
        assert(uris != null)
    }
}
