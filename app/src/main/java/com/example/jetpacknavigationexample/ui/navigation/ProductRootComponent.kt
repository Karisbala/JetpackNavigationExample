package com.example.jetpacknavigationexample.ui.navigation

import androidx.lifecycle.DEFAULT_ARGS_KEY
import androidx.savedstate.savedState
import com.arkivanov.decompose.DelicateDecomposeApi
import com.arkivanov.decompose.ExperimentalDecomposeApi
import com.arkivanov.decompose.jetpackcomponentcontext.JetpackComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.push
import com.arkivanov.decompose.router.stack.replaceCurrent
import com.arkivanov.decompose.value.Value
import com.example.jetpacknavigationexample.ui.product.PRODUCT_ARG_SHOULD_MARK_VISIT
import kotlinx.serialization.Serializable

@OptIn(ExperimentalDecomposeApi::class)
interface ProductRootComponent {
    val childStack: Value<ChildStack<*, Child>>

    sealed interface Child {
        data class ProductDetails(
            val componentContext: JetpackComponentContext,
            val onNavigateBack: () -> Unit,
            val onNavigateToOnboarding: () -> Unit,
            val onNavigateToProduct: () -> Unit
        ) : Child

        data class ProductOnboarding(
            val componentContext: JetpackComponentContext,
            val onNavigateBack: () -> Unit,
            val onNavigateToProduct: () -> Unit
        ) : Child

        data class Product(
            val componentContext: JetpackComponentContext,
            val onNavigateBack: () -> Unit
        ) : Child
    }
}

@OptIn(ExperimentalDecomposeApi::class, DelicateDecomposeApi::class)
class DefaultProductRootComponent(
    componentContext: JetpackComponentContext,
    private val openProductByAppLinkInitially: Boolean,
    private val onExitRequested: () -> Unit
) : ProductRootComponent, JetpackComponentContext by componentContext {

    private val navigation = StackNavigation<Config>()

    override val childStack: Value<ChildStack<*, ProductRootComponent.Child>> =
        childStack(
            source = navigation,
            serializer = Config.serializer(),
            initialConfiguration = initialConfiguration(),
            handleBackButton = true,
            childFactory = ::createChild
        )

    private fun initialConfiguration(): Config {
        return if (openProductByAppLinkInitially) {
            Config.Product(shouldMarkProductVisit = false)
        } else {
            Config.ProductDetails
        }
    }

    private fun createChild(
        config: Config,
        componentContext: JetpackComponentContext
    ): ProductRootComponent.Child {
        return when (config) {
            Config.ProductDetails ->
                ProductRootComponent.Child.ProductDetails(
                    componentContext = componentContext,
                    onNavigateBack = ::navigateBack,
                    onNavigateToOnboarding = {
                        navigation.push(Config.ProductOnboarding)
                    },
                    onNavigateToProduct = {
                        navigation.push(Config.Product())
                    }
                )

            Config.ProductOnboarding ->
                ProductRootComponent.Child.ProductOnboarding(
                    componentContext = componentContext,
                    onNavigateBack = ::navigateBack,
                    onNavigateToProduct = {
                        navigation.replaceCurrent(Config.Product())
                    }
                )

            is Config.Product ->
                ProductRootComponent.Child.Product(
                    componentContext = componentContext.withProductArgs(
                        shouldMarkProductVisit = config.shouldMarkProductVisit
                    ),
                    onNavigateBack = ::navigateBack
                )
        }
    }

    private fun navigateBack() {
        if (childStack.value.backStack.isEmpty()) {
            onExitRequested()
        } else {
            navigation.pop()
        }
    }

    private fun JetpackComponentContext.withProductArgs(
        shouldMarkProductVisit: Boolean
    ): JetpackComponentContext {
        defaultViewModelCreationExtras[DEFAULT_ARGS_KEY] = savedState {
            putBoolean(PRODUCT_ARG_SHOULD_MARK_VISIT, shouldMarkProductVisit)
        }
        return this
    }

    @Serializable
    private sealed interface Config {
        @Serializable
        data object ProductDetails : Config

        @Serializable
        data object ProductOnboarding : Config

        @Serializable
        data class Product(
            val shouldMarkProductVisit: Boolean = true
        ) : Config
    }
}
