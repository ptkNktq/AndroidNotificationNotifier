package me.nya_n.notificationnotifier.ui

data class UiState(
    val isShowRequirePackageVisibilityDialog: Boolean = false,
    val isShowRequireNotificationAccessPermissionDialog: Boolean = false,
    val isShowRequireLocalNetworkAccessPermissionDialog: Boolean = false,
)