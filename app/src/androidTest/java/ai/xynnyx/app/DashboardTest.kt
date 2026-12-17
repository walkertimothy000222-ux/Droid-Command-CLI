package ai.xynnyx.app

import android.app.Activity
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DashboardTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun overviewShowsSafeStarterState() {
        composeRule.onNodeWithText("Your overview").assertIsDisplayed()
        composeRule.onNodeWithText("No workspace selected. Project access will be granted by you.")
            .assertIsDisplayed()
    }

    @Test
    fun newTaskExplainsThatPlanningIsNotConnected() {
        composeRule.onNodeWithText("New task").performClick()
        composeRule.onNodeWithText("Planning is not connected yet").assertIsDisplayed()
        composeRule.onNodeWithText(
            "This starter screen does not read project files, contact a model, or run commands.",
        ).assertIsDisplayed()
    }

    @Test
    fun toolsTabKeepsTerminalOptional() {
        composeRule.onNodeWithTag("tab-tools").performClick()
        composeRule.onNodeWithText(
            "Terminal and other tools will be optional. This starter does not run commands.",
        ).assertIsDisplayed()
    }

    @Test
    fun projectsTabOffersReadOnlyWorkspaceSelection() {
        composeRule.onNodeWithTag("tab-projects").performClick()
        composeRule.onNodeWithText("Choose workspace folder").assertIsDisplayed()
        composeRule.onNodeWithText(
            "Choose one folder using Android's system picker. Access is read-only and can be removed here.",
        ).assertIsDisplayed()
    }

    @Test
    fun workspacePickerRequestsOnlyReadAccessAndHandlesCancellation() {
        val contract = ReadOnlyTreePickerContract()
        val intent = contract.createIntent(composeRule.activity, null)

        assertEquals(Intent.ACTION_OPEN_DOCUMENT_TREE, intent.action)
        assertTrue(intent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        assertTrue(intent.flags and Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION != 0)
        assertTrue(intent.flags and Intent.FLAG_GRANT_PREFIX_URI_PERMISSION != 0)
        assertEquals(0, intent.flags and Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        assertNull(contract.parseResult(Activity.RESULT_CANCELED, null))
    }
}
