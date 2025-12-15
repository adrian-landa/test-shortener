package br.com.nubank.shorthener.presentation

import android.Manifest
import android.os.Build
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.rule.GrantPermissionRule
import org.junit.Rule
import org.junit.Test

/**
 * UI Tests for ShortenerScreenContent using the Robot Pattern.
 *
 * Test coverage includes:
 * - Initial/Idle state
 * - Loading states (history loading, submitting)
 * - Empty state
 * - History list with items
 * - User interactions (typing, clicking)
 * - Validation error display
 */
class ShortenerScreenTest {

    @get:Rule
    val permissionRule: GrantPermissionRule = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        GrantPermissionRule.grant(Manifest.permission.POST_NOTIFICATIONS)
    } else {
        GrantPermissionRule.grant()
    }

    @get:Rule
    val composeRule = createComposeRule()

    private val robot by lazy { ShortenerScreenRobot(composeRule) }

    @Test
    fun givenIdleState_thenUrlInputAndSubmitButtonAreDisplayed() {
        robot
            .givenIdleState()
            .thenUrlInputIsDisplayed()
            .thenSubmitButtonIsDisplayed()
    }

    @Test
    fun givenIdleStateWithEmptyHistory_thenEmptyStateIsDisplayed() {
        robot
            .givenIdleState()
            .thenEmptyStateIsDisplayed()
    }

    @Test
    fun givenLoadingHistoryState_thenSkeletonsAreDisplayed() {
        robot
            .givenLoadingHistoryState()
            .thenHistorySkeletonsAreDisplayed()
    }

    @Test
    fun givenLoadingHistoryState_thenEmptyStateIsNotDisplayed() {
        robot
            .givenLoadingHistoryState()
            .thenEmptyStateIsNotDisplayed()
    }

    @Test
    fun givenSubmittingState_thenSubmitButtonShowsLoading() {
        robot
            .givenSubmittingState()
            .thenSubmitButtonShowsLoading()
    }


    @Test
    fun givenHistoryWithItems_thenHistoryListIsDisplayed() {
        val items = ShortenerScreenRobot.createTestHistoryItems(3)

        robot
            .givenHistoryWithItems(items)
            .thenHistoryListIsDisplayed()
    }

    @Test
    fun givenHistoryWithItems_thenAllItemsAreDisplayed() {
        val items = ShortenerScreenRobot.createTestHistoryItems(3)

        robot
            .givenHistoryWithItems(items)
            .thenHistoryItemIsDisplayed("item_1")
            .thenHistoryItemIsDisplayed("item_2")
            .thenHistoryItemIsDisplayed("item_3")
    }

    @Test
    fun givenHistoryWithItems_thenEmptyStateIsNotDisplayed() {
        val items = ShortenerScreenRobot.createTestHistoryItems(2)

        robot
            .givenHistoryWithItems(items)
            .thenEmptyStateIsNotDisplayed()
    }


    @Test
    fun givenIdleState_whenUserTypesUrl_thenOnLinkInputChangeIsCaptured() {
        robot
            .givenIdleState()
            .whenUserTypesUrl("https://example.com")
            .thenOnLinkInputChangeWasCaptured()
    }

    @Test
    fun givenValidInputState_whenUserClicksSubmit_thenOnShortenLinkClickIsCaptured() {
        robot
            .givenValidInputState("https://example.com")
            .whenUserClicksSubmitButton()
            .thenOnShortenLinkClickWasCaptured()
    }


    @Test
    fun givenSubmittingState_thenInputAndButtonAreStillDisplayed() {
        robot
            .givenSubmittingState()
            .thenUrlInputIsDisplayed()
            .thenSubmitButtonIsDisplayed()
    }

}