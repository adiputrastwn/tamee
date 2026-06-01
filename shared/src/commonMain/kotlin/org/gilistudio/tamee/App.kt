package org.gilistudio.tamee

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import app.cash.sqldelight.db.SqlDriver
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import org.gilistudio.tamee.repository.ProjectRepository
import org.gilistudio.tamee.screens.CreateProjectScreen
import org.gilistudio.tamee.screens.HomeScreen
import org.gilistudio.tamee.screens.OnboardingScreen
import org.gilistudio.tamee.screens.ProjectDetailScreen
import org.gilistudio.tamee.screens.SplashScreen


@Serializable
sealed interface AppRoute : NavKey {
    @Serializable
    data object Splash : AppRoute

    @Serializable
    data object Onboarding : AppRoute

    @Serializable
    data object Home : AppRoute

    @Serializable
    data object CreateProject : AppRoute

    @Serializable
    data class ProjectDetail(val projectId: String) : AppRoute
}

private val ONBOARDING_COMPLETED_KEY = booleanPreferencesKey("onboarding_completed")

@Composable
fun App(dataStore: DataStore<Preferences>, databaseDriver: SqlDriver) {
    val coroutineScope = rememberCoroutineScope()
    val onboardingCompleted by remember(dataStore) {
        dataStore.data.map { preferences ->
            preferences[ONBOARDING_COMPLETED_KEY] ?: false
        }
    }.collectAsState(initial = null)

    val projectRepository = remember(databaseDriver) {
        ProjectRepository(databaseDriver)
    }

    MaterialTheme {
        val config = remember<SavedStateConfiguration> {
            SavedStateConfiguration {
                serializersModule = SerializersModule {
                    polymorphic(NavKey::class) {
                        subclass(AppRoute.Splash::class, AppRoute.Splash.serializer())
                        subclass(AppRoute.Onboarding::class, AppRoute.Onboarding.serializer())
                        subclass(AppRoute.Home::class, AppRoute.Home.serializer())
                        subclass(AppRoute.CreateProject::class, AppRoute.CreateProject.serializer())
                        subclass(AppRoute.ProjectDetail::class, AppRoute.ProjectDetail.serializer())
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
                        if (onboardingCompleted == true) {
                            backStack.add(AppRoute.Home)
                        } else {
                            backStack.add(AppRoute.Onboarding)
                        }
                    })
                }
                entry<AppRoute.Onboarding> {
                    OnboardingScreen(onFinished = {
                        coroutineScope.launch {
                            dataStore.edit { preferences ->
                                preferences[ONBOARDING_COMPLETED_KEY] = true
                            }
                        }
                        backStack.clear()
                        backStack.add(AppRoute.Home)
                    })
                }
                entry<AppRoute.Home> {
                    HomeScreen(
                        projectRepository = projectRepository,
                        onResetOnboarding = {
                            coroutineScope.launch {
                                dataStore.edit { preferences ->
                                    preferences[ONBOARDING_COMPLETED_KEY] = false
                                }
                            }
                            backStack.clear()
                            backStack.add(AppRoute.Onboarding)
                        },
                        onCreateProject = {
                            backStack.add(AppRoute.CreateProject)
                        },
                        onProjectClick = { projectId ->
                            backStack.add(AppRoute.ProjectDetail(projectId))
                        }
                    )
                }
                entry<AppRoute.CreateProject> {
                    CreateProjectScreen(
                        projectRepository = projectRepository,
                        onBack = { backStack.removeLastOrNull() },
                        onProjectCreated = {
                            backStack.removeLastOrNull()
                        }
                    )
                }
                entry<AppRoute.ProjectDetail> { route ->
                    ProjectDetailScreen(
                        projectId = route.projectId,
                        projectRepository = projectRepository,
                        onBack = { backStack.removeLastOrNull() }
                    )
                }
            }
        )
    }
}