package br.com.nubank.shorthener.presentation

object ShortenerTestTags {
    const val URL_INPUT = "shortener_url_input"
    const val SUBMIT_BUTTON = "shortener_submit_button"
    const val SUBMIT_BUTTON_LOADING = "shortener_submit_button_loading"
    const val HISTORY_LIST = "shortener_history_list"
    const val HISTORY_SKELETON_LIST = "shortener_history_skeleton_list"
    const val EMPTY_STATE = "shortener_empty_state"
    const val EMPTY_STATE_TITLE = "shortener_empty_state_title"
    const val EMPTY_STATE_SUBTITLE = "shortener_empty_state_subtitle"
    const val SNACKBAR = "shortener_snackbar"

    fun historyItem(id: String) = "shortener_history_item_$id"
    fun historySkeleton(index: Int) = "shortener_history_skeleton_$index"
}
