package com.example.myimgtopdfscanner

import android.view.View
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.matcher.ViewMatchers.withId
import org.hamcrest.Matcher

fun clickChildViewWithId(childId: Int): ViewAction {
        return object : ViewAction {
            override fun getConstraints(): Matcher<View>? {
                return withId(childId)
            }

            override fun getDescription(): String {
                return "Click on a child view with specified ID."
            }

            override fun perform(uiController: UiController, view: View) {
                val childView: View = view.findViewById(childId)
                childView.performClick()
            }
        }
    }
