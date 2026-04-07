package com.example.myimgtopdfscanner

import android.net.Uri
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.contrib.RecyclerViewActions
import androidx.test.espresso.matcher.ViewMatchers.withId
import com.example.myimgtopdfscanner.home.ListImagesAdapter
import com.example.myimgtopdfscanner.home.ListImagesViewModel
import com.example.myimgtopdfscanner.home.MainActivity
import com.example.myimgtopdfscanner.home.OnImageClickListener
import io.mockk.junit5.MockKExtension
import io.mockk.mockk
import io.mockk.verify
import org.junit.Before
import org.junit.Test
import org.junit.jupiter.api.extension.ExtendWith


@ExtendWith(MockKExtension::class)
class ImageViewHolderInstrumentedTest {
    private val mockUri1 = mockk<Uri>(relaxed = true)
    private val mockOnImageClickListener = mockk<OnImageClickListener>(relaxed = true)
    private val listImagesAdapter = ListImagesAdapter(mutableListOf(),mockOnImageClickListener)
    private val listImagesViewModel = ListImagesViewModel()
    private lateinit var scenarioForTestViewHolder: ActivityScenario<MainActivity>

    @Before
    fun setup() {
        scenarioForTestViewHolder = ActivityScenario.launch(MainActivity::class.java)
        scenarioForTestViewHolder.onActivity { activity ->
            activity.setListImagesAdapter(listImagesAdapter)
            activity.setListImagesViewModel(listImagesViewModel, listImagesAdapter)
            activity.setupButtonAddImages()
            activity.setupRecyclerViewListImages()
            listImagesViewModel.addImagesUris(listOf(mockUri1))
        }
    }

    @Test
    fun buttonImageRemove_removeImageCorrectlyInListener() {
        onView(withId(R.id.listImages))
            .perform(RecyclerViewActions
                .actionOnItemAtPosition<RecyclerView.ViewHolder>(0, clickChildViewWithId(R.id.buttonRemoveImage)))
        verify {mockOnImageClickListener.onImageRemove(any())}
    }


    @Test
    fun clickOnImageView_launchOnImageClickCorrectlyInListener() {
        onView(withId(R.id.listImages))
            .perform(RecyclerViewActions
                .actionOnItemAtPosition<RecyclerView.ViewHolder>(0, clickChildViewWithId(R.id.imageView)))
        verify {mockOnImageClickListener.onImageClick(any())}
    }


}
