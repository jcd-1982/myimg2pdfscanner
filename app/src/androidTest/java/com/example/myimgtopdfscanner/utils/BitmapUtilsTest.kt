package com.example.myimgtopdfscanner.utils

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import io.mockk.every
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.InputStream

class BitmapUtilsTest {

    @Test
    fun testScaleBitmapToPageSize() {
        val originalBitmap = Bitmap.createBitmap(100, 200, Bitmap.Config.ARGB_8888)
        val scaledBitmap = BitmapUtils.scaleBitmapToPageSize(originalBitmap, 50, 100)

        assertEquals(50, scaledBitmap.width)
        assertEquals(100, scaledBitmap.height)
    }

    @Test
    fun testLoadBitmapFromUri() {
        val mockContext = mockk<Context>()
        val mockUri = mockk<Uri>(relaxed = true)

        val mockContentResolver = mockk<ContentResolver>()
        every { mockContext.contentResolver } returns mockContentResolver
        val fakeInputStream = createFakeInputStreamOfBitmap()
        every {mockContentResolver.openInputStream(mockUri)} returns fakeInputStream

        val loadedBitmap = BitmapUtils.loadBitmapFromUri(mockContext, mockUri)
        assertNotNull(loadedBitmap)
    }

    private fun createFakeInputStreamOfBitmap(): InputStream {
        val bitmap = Bitmap.createBitmap(10, 10, Bitmap.Config.ARGB_8888)
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
        val byteArray = outputStream.toByteArray()
        return ByteArrayInputStream(byteArray)
    }
}