package com.example.jetpacknavigationexample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.Modifier
import com.arkivanov.decompose.ExperimentalDecomposeApi
import com.arkivanov.decompose.defaultComponentContext
import com.arkivanov.decompose.jetpackcomponentcontext.asJetpackComponentContext
import com.example.jetpacknavigationexample.navigation.ProductAppLink
import com.example.jetpacknavigationexample.ui.navigation.DefaultProductRootComponent
import com.example.jetpacknavigationexample.ui.navigation.ProductNavHost
import com.example.jetpacknavigationexample.ui.theme.JetpackNavigationExampleTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ProductActivity : ComponentActivity() {

    @OptIn(ExperimentalDecomposeApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val openProductByAppLinkInitially = savedInstanceState == null && ProductAppLink.matches(intent)
        val component =
            DefaultProductRootComponent(
                componentContext = defaultComponentContext().asJetpackComponentContext(),
                openProductByAppLinkInitially = openProductByAppLinkInitially,
                onExitRequested = ::finish
            )

        setContent {
            JetpackNavigationExampleTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    ProductNavHost(
                        component = component,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}
