package me.nya_n.notificationnotifier.ui

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.compose.rememberNavController
import me.nya_n.notificationnotifier.ui.common.RequireNotificationPermissionDialog
import me.nya_n.notificationnotifier.ui.common.RequirePackageVisibilityDialog
import me.nya_n.notificationnotifier.ui.navigation.AppNavHost
import me.nya_n.notificationnotifier.ui.theme.AppTheme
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

        AppNavHost(navController = navController)
    }
}
