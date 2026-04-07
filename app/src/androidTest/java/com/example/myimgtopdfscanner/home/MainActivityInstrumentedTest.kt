package com.example.myimgtopdfscanner

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.widget.Button
import androidx.activity.result.ActivityResult
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.matcher.IntentMatchers
import com.example.myimgtopdfscanner.home.ListImagesAdapter
import com.example.myimgtopdfscanner.home.ListImagesViewModel
import com.example.myimgtopdfscanner.home.MainActivity
import com.example.myimgtopdfscanner.imageedit.ImageEditActivity
import com.example.myimgtopdfscanner.pdfcreation.Image2PdfConverter
import com.example.myimgtopdfscanner.utils.ImagePicker
import io.mockk.every
import io.mockk.junit5.MockKExtension
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.verify
import junit.framework.TestCase
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.jupiter.api.extension.ExtendWith


@ExtendWith(MockKExtension::class)
class MainActivityInstrumentedTest {
    private val mockListImagesAdapter = mockk<ListImagesAdapter>(relaxed = true)
    private val mockListImagesViewModel = mockk<ListImagesViewModel>(relaxed = true)
    private val mockUri1 = mockk<Uri>(relaxed = true)
    private lateinit var scenarioWithMock: ActivityScenario<MainActivity>

    @Before
    fun setup() {
        Intents.init()
        mockkObject(ImagePicker.Companion)
        mockkObject(Image2PdfConverter.Companion)
        scenarioWithMock = ActivityScenario.launch(MainActivity::class.java)
        scenarioWithMock.onActivity { activity ->
            activity.setListImagesAdapter(mockListImagesAdapter)
            activity.setListImagesViewModel(mockListImagesViewModel, mockListImagesAdapter)
            mockListImagesViewModel.addImagesUris(listOf(mockUri1))
        }
    }

    @After
    fun tearDown() {
        Intents.release()
    }

    @Test
    fun testComponentsInitialization_initializeCorrectly() {
        scenarioWithMock.onActivity { activity ->
            TestCase.assertNotNull(activity.findViewById<RecyclerView>(R.id.listImages))
            TestCase.assertNotNull(activity.findViewById<Button>(R.id.buttonAddImages))
            TestCase.assertNotNull(activity.findViewById<Button>(R.id.buttonGeneratePdf))
        }
    }

    @Test
    fun testOnImagesPicked_addImagesCorrectly() {
        val mockActivityResult = mockk<ActivityResult>()
        val uris = mockk<List<Uri>>()
        scenarioWithMock.onActivity { activity ->
            every {ImagePicker.extractUrisFromResult(mockActivityResult)} returns uris
            activity.onImagesPicked(mockActivityResult)
            verify { mockListImagesViewModel.addImagesUris(any()) }
        }
    }

    @Test
    fun testButtonAddImagesClick_pickImagesCorrectly() {
        scenarioWithMock.onActivity { activity ->
            val buttonAddImages = activity.findViewById<Button>(R.id.buttonAddImages)
            buttonAddImages.performClick()
            verify (exactly = 1) { ImagePicker.pickImages(any()) }
        }
    }

    @Test
    fun testOnImageClick_launchImageEditActivityCorrectly() {
        every { mockListImagesViewModel.imagesUris.value } returns listOf(mockUri1)
        scenarioWithMock.onActivity { activity ->
            val position = 0
            activity.onImageClick(position)
        }
        Intents.intended(IntentMatchers.hasComponent(ImageEditActivity::class.java.name))
    }

    @Test
    fun testOnImageRemove_removeImageCorrectlyFromViewModel() {
        scenarioWithMock.onActivity { activity ->
            val position = 0
            activity.onImageRemove(position)
            verify { mockListImagesViewModel.removeImage(0) }
        }
    }

    @Test
    fun testOnImageEdited_updateImageCorrectlyInViewModel() {
        val result = mockk<ActivityResult>(relaxed = true)
        val data = mockk<Intent>(relaxed = true)

        every { result.resultCode } returns Activity.RESULT_OK
        every { result.data } returns data
        every { data.getStringExtra("uri") } returns mockUri1.toString()
        every { data.getStringExtra("position") } returns "0"


        scenarioWithMock.onActivity { activity ->
            activity.onImageEdited(result)
            verify {mockListImagesViewModel.updateImage(any(), any())}
        }
    }

    @Test
    fun testButtonGeneratePdf_launch() {
        scenarioWithMock.onActivity { activity ->
            val buttonGeneratePdf = activity.findViewById<Button>(R.id.buttonGeneratePdf)
            buttonGeneratePdf.performClick()
            verify (exactly = 1) { Image2PdfConverter.convertImagesToPdf(any(),any(),any()) }
        }
    }

}