package me.nya_n.notificationnotifier.ui.screen.app

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.gson.Gson
import me.nya_n.notificationnotifier.ui.common.RequireNotificationPermissionDialog
import me.nya_n.notificationnotifier.ui.common.RequirePackageVisibilityDialog
import me.nya_n.notificationnotifier.ui.screen.about.AboutScreen
import me.nya_n.notificationnotifier.ui.screen.license.LicenseScreen
import me.nya_n.notificationnotifier.ui.screen.main.MainScreen
import me.nya_n.notificationnotifier.ui.theme.AppTheme
import me.nya_n.notificationnotifier.ui.util.LocalSharedTransitionScope
import org.koin.androidx.compose.koinViewModel
import java.net.URLEncoder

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
                startDestination = Screen.Main.name,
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
                composable(Screen.Main.route) {
                    CompositionLocalProvider(
                        LocalSharedTransitionScope provides this@SharedTransitionLayout
                    ) {
                        MainScreen(navController = navController)
                    }
                }
                composable(Screen.License.route) { LicenseScreen(navController) }
                composable(Screen.About.route) { AboutScreen() }
            }
        }
    }
}

/** 画面遷移情報 */
sealed class Screen(
    val name: String,
    private val args: List<String> = emptyList()
) {
    data object Main : Screen("main") {
        data object Targets : Screen("targets")
        data object Detail : Screen("detail", listOf("app"))
    }
    data object License : Screen("license")
    data object Detail : Screen("detail", listOf("app"))
    data object About : Screen("about")

    val route: String
        get() {
            return if (args.isEmpty()) {
                name
            } else {
                "$name/${args.joinToString(separator = "/") { "{$it}" }}"
            }
        }

    fun createRouteWithParams(
        params: List<Any>
    ): String {
        return "$name/" + params.joinToString(separator = "/") {
            URLEncoder.encode(Gson().toJson(it), "UTF-8")
        }
    }
}
