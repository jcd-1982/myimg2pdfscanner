package com.example.myimgtopdfscanner.home

import android.net.Uri
import androidx.lifecycle.Observer
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import junit.framework.TestCase.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ListImagesViewModelInstrumentedTest {

    private var observer: Observer<List<Uri>> = mockk(relaxed = true)
    private lateinit var viewModel: ListImagesViewModel
    private val mockUri1 = mockk<Uri>(relaxed = true)
    private val mockUri2 = mockk<Uri>(relaxed = true)

    @Before
    fun setup() {
        viewModel = ListImagesViewModel()
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            viewModel.imagesUris.observeForever(observer)
        }
        every { observer.onChanged(any()) } returns Unit
        //viewModel.imagesUris.observeForever(observer)
    }

    @Test
    fun addImagesUris_addsUrisCorrectly() {
        val initialUris = listOf(mockUri1)
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            viewModel.addImagesUris(initialUris)
        }
        verify {observer.onChanged(initialUris)}
        assertEquals(1, viewModel.getUris().size)
    }

    @Test
    fun removeImage_removesUriCorrectly() {
        val uris = listOf(mockUri1,mockUri2)
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            viewModel.addImagesUris(uris)
            viewModel.removeImage(0) // Remove first URI
        }
        verify {observer.onChanged(any())}
        assertEquals(1, viewModel.getUris().size)
    }

    @Test
    fun updateImage_updatesUriCorrectly() {
        val uris = listOf(mockUri1)
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            viewModel.addImagesUris(uris)
            viewModel.updateImage(0, mockUri2) // Update first URI
        }
        verify {observer.onChanged(any())}
        assertEquals(mockUri2, viewModel.getUris()[0])
    }
}