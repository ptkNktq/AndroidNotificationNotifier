package me.nya_n.notificationnotifier.ui.screen.app

data class UiState(
    val isShowRequirePackageVisibilityDialog: Boolean = false,
    val isShowRequireNotificationAccessPermissionDialog: Boolean = false,
    val isShowRequireLocalNetworkAccessPermissionDialog: Boolean = false,
)