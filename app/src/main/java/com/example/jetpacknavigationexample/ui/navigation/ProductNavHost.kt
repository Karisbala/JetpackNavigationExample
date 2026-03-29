package com.example.jetpacknavigationexample.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.savedstate.compose.LocalSavedStateRegistryOwner
import com.arkivanov.decompose.ExperimentalDecomposeApi
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.example.jetpacknavigationexample.ui.details.ProductDetailsRoute
import com.example.jetpacknavigationexample.ui.onboarding.ProductOnboardingRoute
import com.example.jetpacknavigationexample.ui.product.ProductRoute

@OptIn(ExperimentalDecomposeApi::class)
@Composable
fun ProductNavHost(
    component: ProductRootComponent,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Children(
            stack = component.childStack
        ) { child ->
            when (val instance = child.instance) {
                is ProductRootComponent.Child.ProductDetails ->
                    ProvideChildOwners(instance.componentContext) {
                        ProductDetailsRoute(
                            onNavigateBack = instance.onNavigateBack,
                            onNavigateToOnboarding = instance.onNavigateToOnboarding,
                            onNavigateToProduct = instance.onNavigateToProduct
                        )
                    }

                is ProductRootComponent.Child.ProductOnboarding ->
                    ProvideChildOwners(instance.componentContext) {
                        ProductOnboardingRoute(
                            onNavigateBack = instance.onNavigateBack,
                            onNavigateToProduct = instance.onNavigateToProduct
                        )
                    }

                is ProductRootComponent.Child.Product ->
                    ProvideChildOwners(instance.componentContext) {
                        ProductRoute(
                            onNavigateBack = instance.onNavigateBack
                        )
                    }
            }
        }
    }
}

@OptIn(ExperimentalDecomposeApi::class)
@Composable
private fun ProvideChildOwners(
    componentContext: com.arkivanov.decompose.jetpackcomponentcontext.JetpackComponentContext,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalLifecycleOwner provides componentContext,
        LocalViewModelStoreOwner provides componentContext,
        LocalSavedStateRegistryOwner provides componentContext,
        content = content
    )
}
