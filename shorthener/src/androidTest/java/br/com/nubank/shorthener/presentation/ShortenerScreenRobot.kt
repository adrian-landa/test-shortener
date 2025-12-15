package br.com.nubank.shorthener.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.input.TextFieldValue
import br.com.nubank.designsystem.theme.AppTheme
import br.com.nubank.shorthener.domain.LinkHistoryData
import br.com.nubank.shorthener.domain.model.ValidationState
import br.com.nubank.shorthener.presentation.screens.ShortenerScreenContent

/**
 * Robot class for testing ShortenerScreenContent using the Robot Pattern.
 *
 * Provides a DSL for writing readable UI tests with Given/When/Then structure:
 * - Given: Setup methods to configure screen state
 * - When: Action methods to simulate user interactions
 * - Then: Assertion methods to verify expected outcomes
 */
class ShortenerScreenRobot(
    private val composeRule: ComposeContentTestRule
) {
    private var currentAttributes = ShortenerScreenAttributes()
    private var capturedActions = mutableListOf<ShortenerScreenActions>()
    

    fun givenIdleState() = apply {
        currentAttributes = ShortenerScreenAttributes(
            isHistoryLoading = false,
            historyList = emptyList()
        )
        renderScreen()
    }

    fun givenLoadingHistoryState() = apply {
        currentAttributes = ShortenerScreenAttributes(
            isHistoryLoading = true
        )
        renderScreen()
    }

    fun givenHistoryWithItems(items: List<LinkHistoryData>) = apply {
        currentAttributes = ShortenerScreenAttributes(
            isHistoryLoading = false,
            historyList = items
        )
        renderScreen()
    }

    fun givenSubmittingState() = apply {
        currentAttributes = ShortenerScreenAttributes(
            isHistoryLoading = false,
            isSubmitting = true,
            linkInput = TextFieldValue("https://example.com")
        )
        renderScreen()
    }

    fun givenValidationErrorState(errorMessage: String) = apply {
        currentAttributes = ShortenerScreenAttributes(
            isHistoryLoading = false,
            validationState = ValidationState.Error(errorMessage),
            linkInput = TextFieldValue("invalid-url")
        )
        renderScreen()
    }

    fun givenValidInputState(url: String) = apply {
        currentAttributes = ShortenerScreenAttributes(
            isHistoryLoading = false,
            validationState = ValidationState.Success,
            linkInput = TextFieldValue(url)
        )
        renderScreen()
    }

    fun whenUserTypesUrl(url: String) = apply {
        composeRule.onNodeWithTag(ShortenerTestTags.URL_INPUT)
            .performTextInput(url)
    }

    fun whenUserClicksSubmitButton() = apply {
        composeRule.onNodeWithTag(ShortenerTestTags.SUBMIT_BUTTON)
            .performClick()
    }

    fun whenUserClicksHistoryItem(itemId: String) = apply {
        composeRule.onNodeWithTag(ShortenerTestTags.historyItem(itemId))
            .performClick()
    }

    fun thenUrlInputIsDisplayed() = apply {
        composeRule.onNodeWithTag(ShortenerTestTags.URL_INPUT)
            .assertIsDisplayed()
    }

    fun thenSubmitButtonIsDisplayed() = apply {
        composeRule.onNodeWithTag(ShortenerTestTags.SUBMIT_BUTTON)
            .assertIsDisplayed()
    }

    fun thenSubmitButtonShowsLoading() = apply {
        composeRule.onNodeWithTag(ShortenerTestTags.SUBMIT_BUTTON_LOADING)
            .assertIsDisplayed()
    }

    fun thenSubmitButtonDoesNotShowLoading() = apply {
        composeRule.onNodeWithTag(ShortenerTestTags.SUBMIT_BUTTON_LOADING)
            .assertDoesNotExist()
    }

    fun thenEmptyStateIsDisplayed() = apply {
        composeRule.onNodeWithTag(ShortenerTestTags.EMPTY_STATE)
            .assertIsDisplayed()
    }

    fun thenEmptyStateIsNotDisplayed() = apply {
        composeRule.onNodeWithTag(ShortenerTestTags.EMPTY_STATE)
            .assertDoesNotExist()
    }

    fun thenHistoryListIsDisplayed() = apply {
        composeRule.onNodeWithTag(ShortenerTestTags.HISTORY_LIST)
            .assertIsDisplayed()
    }

    fun thenHistorySkeletonsAreDisplayed() = apply {
        composeRule.onNodeWithTag(ShortenerTestTags.HISTORY_SKELETON_LIST)
            .assertIsDisplayed()
    }

    fun thenHistoryItemIsDisplayed(itemId: String) = apply {
        composeRule.onNodeWithTag(ShortenerTestTags.historyItem(itemId))
            .assertIsDisplayed()
    }


    fun thenActionWasCaptured(action: ShortenerScreenActions) = apply {
        assert(capturedActions.contains(action)) {
            "Expected action $action was not captured. Captured actions: $capturedActions"
        }
    }

    fun thenOnLinkInputChangeWasCaptured() = apply {
        assert(capturedActions.any { it is ShortenerScreenActions.OnLinkInputChange }) {
            "Expected OnLinkInputChange action was not captured. Captured: $capturedActions"
        }
    }

    fun thenOnShortenLinkClickWasCaptured() = apply {
        assert(capturedActions.contains(ShortenerScreenActions.OnShortenLinkClick)) {
            "Expected OnShortenLinkClick action was not captured. Captured: $capturedActions"
        }
    }

    fun thenOnItemClickWasCaptured(itemId: String) = apply {
        assert(capturedActions.contains(ShortenerScreenActions.OnItemClick(itemId))) {
            "Expected OnItemClick($itemId) was not captured. Captured: $capturedActions"
        }
    }


    private fun renderScreen() {
        capturedActions.clear()
        composeRule.setContent {
            AppTheme {
                ShortenerScreenContent(
                    attributes = currentAttributes,
                    onAction = { action ->
                        capturedActions.add(action)
                    }
                )
            }
        }
    }


    companion object {
        fun createTestHistoryItems(count: Int): List<LinkHistoryData> {
            return (1..count).map { index ->
                LinkHistoryData(
                    id = "item_$index",
                    originalUrl = "https://example$index.com/very-long-url-path",
                    shortUrl = "https://short.ly/$index",
                    creationTimestamp = System.currentTimeMillis() - (index * 1000L)
                )
            }
        }
    }
}