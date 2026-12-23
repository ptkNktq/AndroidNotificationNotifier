package me.nya_n.notificationnotifier.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.savedstate.SavedState
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import me.nya_n.notificationnotifier.model.InstalledApp
import me.nya_n.notificationnotifier.ui.common.RequireNotificationPermissionDialog
import me.nya_n.notificationnotifier.ui.common.RequirePackageVisibilityDialog
import me.nya_n.notificationnotifier.ui.screen.about.AboutScreen
import me.nya_n.notificationnotifier.ui.screen.license.LicenseScreen
import me.nya_n.notificationnotifier.ui.screen.main.MainScreen
import me.nya_n.notificationnotifier.ui.theme.AppTheme
import me.nya_n.notificationnotifier.ui.util.LocalSharedTransitionScope
import org.koin.androidx.compose.koinViewModel

@Composable
fun AppScreen(
    viewModel: AppViewModel = koinViewModel()
) {
    val navController = rememberNavController()
    val activity = LocalActivity.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsState()
    val localNetworkAccessPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) activity?.finish()
    }

    AppTheme {
        if (uiState.isShowRequirePackageVisibilityDialog) {
            RequirePackageVisibilityDialog(
                onDismissRequest = { isGranted ->
                    if (isGranted) {
                        viewModel.onPackageVisibilityGranted()
                    } else {
                        activity?.finish()
                    }
                }
            )
        }
        if (uiState.isShowRequireNotificationAccessPermissionDialog) {
            RequireNotificationPermissionDialog(
                onDismissRequest = { isGranted ->
                    activity ?: return@RequireNotificationPermissionDialog
                    if (isGranted) {
                        activity.startActivity(
                            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                        )
                    } else {
                        activity.finish()
                    }
                }
            )
        }
        if (uiState.isShowRequireLocalNetworkAccessPermissionDialog && Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN) {
            LaunchedEffect(Unit) {
                localNetworkAccessPermissionLauncher.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
            }
        }

        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    viewModel.checkPermissions()
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
            }
        }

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
                        MainScreen(navController = navController)
                    }
                }
                composable<Route.Settings.License> { LicenseScreen(navController) }
                composable<Route.Settings.About> { AboutScreen() }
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