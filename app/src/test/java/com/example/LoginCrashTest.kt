package com.example

import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.Robolectric
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.onNodeWithText
import org.robolectric.shadows.ShadowLog

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [32])
class LoginCrashTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @org.junit.Before
    fun setup() {
        try {
            com.google.firebase.FirebaseApp.initializeApp(androidx.test.core.app.ApplicationProvider.getApplicationContext())
        } catch (e: Exception) {
        }
        ShadowLog.stream = System.out
    }

    @Test
    fun testLoginClick() {
        composeTestRule.setContent {
            val sosState = androidx.compose.runtime.remember { com.example.SosState() }
            androidx.compose.runtime.CompositionLocalProvider(com.example.LocalSosState provides sosState) {
                NalcoMainScreen()
            }
        }
        
        composeTestRule.onNodeWithTag("username_input").performTextInput("M001")
        
        composeTestRule.onNodeWithTag("password_input").performTextInput("manager@123")
        
        
        composeTestRule.onNodeWithTag("recaptcha_checkbox").performScrollTo().performClick()
        
        composeTestRule.mainClock.advanceTimeBy(2000L)
        
        composeTestRule.onNodeWithTag("submit_button").performScrollTo().performClick()
        
        composeTestRule.waitForIdle()
    }
}
