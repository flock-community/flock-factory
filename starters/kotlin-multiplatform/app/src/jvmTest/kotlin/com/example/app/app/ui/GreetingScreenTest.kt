package com.example.app.app.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class GreetingScreenTest {
    @Test
    fun `shows the greeting it is given`() =
        runComposeUiTest {
            setContent { GreetingScreen("Hello, Grace!") }

            onNodeWithText("Hello, Grace!").assertIsDisplayed()
        }
}
