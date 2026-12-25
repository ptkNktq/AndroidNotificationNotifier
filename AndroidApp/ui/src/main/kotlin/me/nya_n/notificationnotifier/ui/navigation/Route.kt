package me.nya_n.notificationnotifier.ui.navigation

import android.net.Uri
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import androidx.savedstate.SavedState
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import me.nya_n.notificationnotifier.model.InstalledApp
import me.nya_n.notificationnotifier.ui.screen.about.AboutScreen
import me.nya_n.notificationnotifier.ui.screen.detail.DetailScreen
import me.nya_n.notificationnotifier.ui.screen.license.LicenseScreen
import me.nya_n.notificationnotifier.ui.screen.main.MainScreen
import me.nya_n.notificationnotifier.ui.screen.target.TargetScreen
import me.nya_n.notificationnotifier.ui.util.LocalAnimatedVisibilityScope
import me.nya_n.notificationnotifier.ui.util.LocalSharedTransitionScope
import kotlin.reflect.typeOf

@Composable
fun AppNavHost(navController: NavHostController) {
    SharedTransitionLayout {
        NavHost(
            navController = navController,
            startDestination = Route.Main,
            enterTransition = {
                slideInHorizontally(initialOffsetX = { it })
            },
            exitTransition = {
                slideOutHorizontally(targetOffsetX = { -it })
            },
            popEnterTransition = {
                slideInHorizontally(initialOffsetX = { -it })
            },
            popExitTransition = {
                slideOutHorizontally(targetOffsetX = { it })
            },
        ) {
            composable<Route.Main> {
                CompositionLocalProvider(
                    LocalSharedTransitionScope provides this@SharedTransitionLayout
                ) {
                    MainScreen(
                        onNavigateToLicense = {
                            navController.navigate(Route.Settings.License)
                        },
                        onNavigateToAbout = {
                            navController.navigate(Route.Settings.About)
                        }
                    )
                }
            }
            composable<Route.Settings.License> {
                LicenseScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
            composable<Route.Settings.About> { AboutScreen() }
        }
    }
}

@Composable
fun MainNav1Host(navController: NavHostController, snackbarHostState: SnackbarHostState) {
    NavHost(
        navController = navController,
        startDestination = Route.Main.TargetList
    ) {
        composable<Route.Main.TargetList> {
            CompositionLocalProvider(
                LocalAnimatedVisibilityScope provides this@composable
            ) {
                TargetScreen(
                    snackbarHostState = snackbarHostState,
                    onNavigateToDetail = {
                        navController.navigate(Route.Main.TargetList.Detail(it))
                    },
                )
            }
        }
        composable<Route.Main.TargetList.Detail>(
            typeMap = mapOf(typeOf<InstalledApp>() to InstalledAppType)
        ) {
            CompositionLocalProvider(
                LocalAnimatedVisibilityScope provides this@composable
            ) {
                val detail: Route.Main.TargetList.Detail = it.toRoute()
                DetailScreen(
                    app = detail.app,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

object Route {
    @Serializable
    data object Main {
        @Serializable
        data object TargetList {
            @Serializable
            data class Detail(val app: InstalledApp)
        }
    }

    @Serializable
    data object Settings {
        @Serializable
        data object License

        @Serializable
        data object About
    }
}

val InstalledAppType = object : NavType<InstalledApp>(isNullableAllowed = false) {
    override fun put(bundle: SavedState, key: String, value: InstalledApp) {
        bundle.putString(key, Json.encodeToString(value))
    }

    override fun get(bundle: SavedState, key: String): InstalledApp? {
        return Json.decodeFromString(bundle.getString(key) ?: return null)
    }

    override fun parseValue(value: String): InstalledApp {
        return Json.decodeFromString(Uri.decode(value))
    }

    override fun serializeAsValue(value: InstalledApp): String {
        return Uri.encode(Json.encodeToString(value))
    }
}
