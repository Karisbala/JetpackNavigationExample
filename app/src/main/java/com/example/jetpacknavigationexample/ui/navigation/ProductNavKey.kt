package com.example.jetpacknavigationexample.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object ProductDetailsNavKey : NavKey

@Serializable
data object ProductOnboardingNavKey : NavKey

@Serializable
data class ProductNavKey(
    val shouldMarkProductVisit: Boolean = true
) : NavKey
