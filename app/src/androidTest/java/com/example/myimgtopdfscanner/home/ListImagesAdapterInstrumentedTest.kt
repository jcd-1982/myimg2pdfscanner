package com.example.myimgtopdfscanner.home

import android.net.Uri
import androidx.recyclerview.widget.RecyclerView
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.hasChildCount
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.rules.ActivityScenarioRule
import com.example.myimgtopdfscanner.R
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class ListImagesAdapterInstrumentedTest {
    private lateinit var adapter: ListImagesAdapter
    private lateinit var initialImages: MutableList<Uri>
    private lateinit var newImages: MutableList<Uri>

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Before
    fun setUp() {
        val mockUri1 = mockk<Uri>(relaxed = true)
        val mockUri2 = mockk<Uri>(relaxed = true)
        val mockUri3 = mockk<Uri>(relaxed = true)
        val mockUri4 = mockk<Uri>(relaxed = true)

        initialImages = mutableListOf(mockUri1, mockUri2)
        newImages = mutableListOf(mockUri3, mockUri4)
        adapter = ListImagesAdapter(initialImages, null)
    }

    @Test
    fun updateData_updatesImagesCorrectly() {
        adapter.updateData(newImages)
        assertEquals("Adapter should contain the new images count", 2, adapter.itemCount)
    }

    @Test
    fun recyclerView_ShowsCorrectItemCount() {
        activityRule.scenario.onActivity { activity ->
            val recyclerView: RecyclerView = activity.findViewById(R.id.listImages)
            recyclerView.adapter = ListImagesAdapter(initialImages, null)
        }
        onView(withId(R.id.listImages)).check(matches(hasChildCount(initialImages.size)))
    }
}