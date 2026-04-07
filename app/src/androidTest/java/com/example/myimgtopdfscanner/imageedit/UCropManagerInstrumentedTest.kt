package com.example.myimgtopdfscanner.imageedit

import android.app.Activity
import android.content.Intent
import android.net.Uri
import com.yalantis.ucrop.UCrop
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import org.junit.After
import org.junit.Before
import org.junit.Test

class UCropManagerInstrumentedTest {
    private val mockUri = mockk<Uri>(relaxed = true)

    @Before
    fun setup() {
        mockkStatic(UCrop::class)
    }

    @After
    fun tearDown() {
        unmockkStatic(UCrop::class)
    }

    @Test
    fun testHandleUCropResult_Success() {
        every { UCrop.getOutput(any()) } returns mockUri
        val mockData = mockk<Intent>(relaxed = true)
        val resultUri = UCropManager.handleUCropResult(Activity.RESULT_OK, mockData)
        assert(resultUri == mockUri)
    }

    @Test
    fun testHandleUCropResult_EmptyData() {
        val resultUri = UCropManager.handleUCropResult(Activity.RESULT_OK, null)
        assert(resultUri == null)
    }
    @Test
    fun testHandleUCropResult_DataNotUri() {
        every { UCrop.getOutput(any()) } returns null
        val mockData = mockk<Intent>(relaxed = true)
        val resultUri = UCropManager.handleUCropResult(Activity.RESULT_OK, mockData)
        assert(resultUri == null)
    }

    @Test
    fun testHandleUCropResult_ResultError() {
        val mockData = mockk<Intent>(relaxed = true)
        every { UCrop.getError(any()) } returns Exception("Mock error")
        val resultUri = UCropManager.handleUCropResult(UCrop.RESULT_ERROR, mockData)
        assert(resultUri == null)
    }

}