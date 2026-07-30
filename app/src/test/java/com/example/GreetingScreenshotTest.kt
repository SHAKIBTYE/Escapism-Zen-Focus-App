package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.EscapismTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = RobolectricDeviceQualifiers.Pixel7)
class GreetingScreenshotTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun splashScreen_rendersCorrectly() {
        composeTestRule.setContent {
            EscapismTheme {
                SplashScreen(
                    onboardingComplete = false,
                    onNavigateToHome = {},
                    onNavigateToOnboarding = {}
                )
            }
        }
    }
}
