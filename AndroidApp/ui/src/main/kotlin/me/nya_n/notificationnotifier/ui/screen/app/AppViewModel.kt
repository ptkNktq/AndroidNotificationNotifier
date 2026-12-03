package me.nya_n.notificationnotifier.ui.screen.app

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import me.nya_n.notificationnotifier.domain.usecase.CheckPackageVisibilityUseCase
import me.nya_n.notificationnotifier.domain.usecase.PackageVisibilityGrantedUseCase

class AppViewModel(
    private val context: Application,
    private val packageName: String,
    private val isPackageVisibilityGranted: CheckPackageVisibilityUseCase,
    private val packageVisibilityGrantedUseCase: PackageVisibilityGrantedUseCase
) : ViewModel() {

    /** UIの状態 */
    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun checkPermissions() {
        val isNotificationAccessGranted = NotificationManagerCompat
            .getEnabledListenerPackages(context)
            .contains(packageName)
        val isLocalNetworkAccessGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.CINNAMON_BUN
                || ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_LOCAL_NETWORK) == PackageManager.PERMISSION_GRANTED
        _uiState.update {
            it.copy(
                isShowRequirePackageVisibilityDialog = !isPackageVisibilityGranted(),
                isShowRequireNotificationAccessPermissionDialog = !isNotificationAccessGranted,
                isShowRequireLocalNetworkAccessPermissionDialog = !isLocalNetworkAccessGranted,
            )
        }
    }

    fun onPackageVisibilityGranted() {
        packageVisibilityGrantedUseCase()
        checkPermissions()
    }
}