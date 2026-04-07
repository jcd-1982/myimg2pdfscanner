package com.example.myimgtopdfscanner.imageedit

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.widget.Button
import android.widget.ImageButton
import android.widget.SeekBar
import android.widget.TextView
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myimgtopdfscanner.R
import io.mockk.every
import io.mockk.junit5.MockKExtension
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.verify
import junit.framework.TestCase
import junit.framework.TestCase.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.runner.RunWith


@RunWith(AndroidJUnit4::class)
@ExtendWith(MockKExtension::class)
class ImageEditActivityInstrumentedTest {

    private var mockImageViewWrapper = mockk<ImageViewWrapper>(relaxed = true)
    private var mockUCropLauncher = mockk<ActivityResultLauncher<Intent>>(relaxed = true)

    private val intent =
        Intent(ApplicationProvider.getApplicationContext(), ImageEditActivity::class.java).apply {
            putExtra("uri", "file://path/to/image.jpg")
        }
    private val activityScenario = ActivityScenario.launch<ImageEditActivity>(intent)

    @Before
    fun setup() {
        activityScenario.onActivity { activity ->
            activity.setImageWrapper(mockImageViewWrapper)
            activity.setUCropLauncher(mockUCropLauncher)
            mockkObject(UCropManager.Companion)
        }
    }

    @Test
    fun testImageEditActivity() {
        val activityScenario = ActivityScenario.launch<ImageEditActivity>(intent)
        activityScenario.onActivity { activity ->
            TestCase.assertNotNull(activity.findViewById(R.id.buttonCancel))
            TestCase.assertNotNull(activity.findViewById(R.id.buttonValidate))
            TestCase.assertNotNull(activity.findViewById(R.id.sliderBrightness))
            TestCase.assertNotNull(activity.findViewById(R.id.sliderContrast))
            TestCase.assertNotNull(activity.findViewById(R.id.buttonCrop))
        }
        activityScenario.close()
    }

    @Test
    fun testButtonCancel() {
        val activityScenario = ActivityScenario.launch<ImageEditActivity>(intent)
        activityScenario.onActivity { activity ->
            val buttonCancel = activity.findViewById<ImageButton>(R.id.buttonCancel)
            buttonCancel.performClick()
            TestCase.assertTrue(activity.isFinishing)
        }
        activityScenario.close()
    }

    @Test
    fun testButtonValidate() {
        val activityScenario = ActivityScenario.launch<ImageEditActivity>(intent)
        activityScenario.onActivity { activity ->
            val buttonValidate = activity.findViewById<ImageButton>(R.id.buttonValidate)
            buttonValidate.performClick()
            TestCase.assertTrue(activity.isFinishing)
        }
        activityScenario.close()

    }

    @Test
    fun testButtonCrop() {
        val activityScenario = ActivityScenario.launch<ImageEditActivity>(intent)
        activityScenario.onActivity { activity ->
            mockkObject(UCropManager.Companion)
            val buttonCrop = activity.findViewById<Button>(R.id.buttonCrop)
            buttonCrop.performClick()
        }
        verify { UCropManager.startUCrop(any(), any(), any(),any()) }
        activityScenario.close()
    }

    @Test
    fun handleUCropActivityResult_Success() {
        val result = mockk<ActivityResult>(relaxed = true)
        val data = mockk<Intent>(relaxed = true)

        every { result.resultCode } returns Activity.RESULT_OK
        every { result.data } returns data
        val mockUri = mockk<Uri>(relaxed = true)
        every {UCropManager.handleUCropResult(Activity.RESULT_OK ,any())} returns mockUri

        val activityScenario = ActivityScenario.launch<ImageEditActivity>(intent)
        activityScenario.onActivity { activity ->
            activity.setImageWrapper(mockImageViewWrapper)
            activity.handleUCropLauncherResult(result)
            verify { mockImageViewWrapper.updateImage(mockUri) }
        }
        activityScenario.close()
    }


    @Test
    fun testSliderContrast_updateTextViewCorrectly() {
        val activityScenario = ActivityScenario.launch<ImageEditActivity>(intent)
        activityScenario.onActivity { activity ->
            val sliderContrast = activity.findViewById<SeekBar>(R.id.sliderContrast)
            sliderContrast.progress = 101
            val textViewContrast = activity.findViewById<TextView>(R.id.textViewContrast)
            assertEquals("Contrast: 101", textViewContrast.text)
        }
        activityScenario.close()
    }

    @Test
    fun testSliderBrightness_updateTextViewCorrectly() {
        val activityScenario = ActivityScenario.launch<ImageEditActivity>(intent)
        activityScenario.onActivity { activity ->
            val sliderBrightness = activity.findViewById<SeekBar>(R.id.sliderBrightness)
            sliderBrightness.progress = 99
            val textViewBrightness = activity.findViewById<TextView>(R.id.textViewBrightness)
            assertEquals("Brightness: 99", textViewBrightness.text)
        }
        activityScenario.close()
    }

}




