package com.example

import org.junit.Test
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.Robolectric
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [32])
class DashboardCrashTest {
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Test
    fun testDashboard() {
        try {
            composeTestRule.setContent {
                val context = androidx.compose.ui.platform.LocalContext.current
                val sosState = androidx.compose.runtime.remember { SosState() }
                androidx.compose.runtime.CompositionLocalProvider(LocalSosState provides sosState) {
                    NalcoMainScreen()
                }
            }
            // Trigger login
            composeTestRule.onNodeWithTag("submit_button").performClick()
        } catch (e: Throwable) {
            e.printStackTrace()
            throw e
        }
    }
}
