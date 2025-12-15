package br.com.nubank.shorthener.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import br.com.nubank.shorthener.presentation.ShortenerScreen
import br.com.nubank.shorthener.presentation.screens.ShortenerDetailScreen

@Composable
fun ShortenerNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = ShortenerHomeRoute,
        modifier = modifier
    ) {
        composable<ShortenerHomeRoute> {
            ShortenerScreen(
                onNavigateToDetail = { aliasId ->
                    navController.navigate(ShortenerDetailRoute(aliasId))
                }
            )
        }

        composable<ShortenerDetailRoute> { backStackEntry ->
            val route: ShortenerDetailRoute = backStackEntry.toRoute()
            ShortenerDetailScreen(
                aliasId = route.aliasId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
