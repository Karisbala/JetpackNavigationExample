package com.example.jetpacknavigationexample.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.jetpacknavigationexample.ui.details.ProductDetailsRoute
import com.example.jetpacknavigationexample.ui.onboarding.ProductOnboardingRoute
import com.example.jetpacknavigationexample.ui.product.ProductRoute
import com.example.jetpacknavigationexample.ui.product.ProductViewModel

@Composable
fun ProductNavHost(
    openProductByAppLinkInitially: Boolean,
    onExitRequested: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backStack = rememberNavBackStack(ProductDetailsNavKey)

    LaunchedEffect(openProductByAppLinkInitially) {
        if (openProductByAppLinkInitially && backStack.lastOrNull() == ProductDetailsNavKey) {
            backStack.add(ProductNavKey(shouldMarkProductVisit = false))
        }
    }

    NavDisplay(
        backStack = backStack,
        onBack = {
            backStack.popOrExit(onExitRequested)
        },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<ProductDetailsNavKey> {
                ProductDetailsRoute(
                    onNavigateBack = {
                        backStack.popOrExit(onExitRequested)
                    },
                    onNavigateToOnboarding = {
                        backStack.add(ProductOnboardingNavKey)
                    },
                    onNavigateToProduct = {
                        backStack.add(ProductNavKey())
                    }
                )
            }

            entry<ProductOnboardingNavKey> {
                ProductOnboardingRoute(
                    onNavigateBack = {
                        backStack.popOrExit(onExitRequested)
                    },
                    onNavigateToProduct = {
                        backStack.replaceTop(ProductNavKey())
                    }
                )
            }

            entry<ProductNavKey> { key ->
                ProductRoute(
                    onNavigateBack = {
                        backStack.popOrExit(onExitRequested)
                    },
                    viewModel = hiltViewModel<ProductViewModel, ProductViewModel.Factory>(
                        creationCallback = { factory ->
                            factory.create(key)
                        }
                    )
                )
            }
        },
        modifier = modifier
    )
}

private fun MutableList<NavKey>.popOrExit(onExitRequested: () -> Unit) {
    if (size > 1) {
        removeAt(lastIndex)
    } else {
        onExitRequested()
    }
}

private fun MutableList<NavKey>.replaceTop(key: NavKey) {
    if (isNotEmpty()) {
        removeAt(lastIndex)
    }
    add(key)
}
