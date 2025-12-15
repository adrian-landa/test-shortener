package br.com.nubank.shorthener.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
data object ShortenerHomeRoute

@Serializable
data class ShortenerDetailRoute(val aliasId: String)
