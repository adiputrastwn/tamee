package org.gilistudio.tamee

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

@Serializable
sealed interface AppRoute : NavKey {
    @Serializable
    data object Splash : AppRoute

    @Serializable
    data object Onboarding : AppRoute

    @Serializable
    data object Home : AppRoute
}

@Composable
fun App() {
    MaterialTheme {
        val config = remember<SavedStateConfiguration> {
            SavedStateConfiguration {
                serializersModule = SerializersModule {
                    polymorphic(NavKey::class) {
                        subclass(AppRoute.Splash::class, AppRoute.Splash.serializer())
                        subclass(AppRoute.Onboarding::class, AppRoute.Onboarding.serializer())
                        subclass(AppRoute.Home::class, AppRoute.Home.serializer())
                    }
                }
            }
        }

        // Initialize backstack with the multiplatform signature (configuration first, then keys)
        val backStack = rememberNavBackStack(config, AppRoute.Splash)

        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryProvider = entryProvider<NavKey> {
                entry<AppRoute.Splash> {
                    SplashScreen(onTimeout = {
                        backStack.clear()
                        backStack.add(AppRoute.Onboarding)
                    })
                }
                entry<AppRoute.Onboarding> {
                    OnboardingScreen(onFinished = {
                        backStack.clear()
                        backStack.add(AppRoute.Home)
                    })
                }
                entry<AppRoute.Home> {
                    HomeScreen(onResetOnboarding = {
                        backStack.clear()
                        backStack.add(AppRoute.Onboarding)
                    })
                }
            }
        )
    }
}