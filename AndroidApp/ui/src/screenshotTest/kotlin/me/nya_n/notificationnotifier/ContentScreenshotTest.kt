package me.nya_n.notificationnotifier

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.mikepenz.aboutlibraries.Libs
import com.mikepenz.aboutlibraries.entity.Developer
import com.mikepenz.aboutlibraries.entity.Library
import com.mikepenz.aboutlibraries.entity.License
import com.mikepenz.aboutlibraries.entity.Scm
import me.nya_n.notificationnotifier.model.InstalledApp
import me.nya_n.notificationnotifier.ui.screen.detail.DetailContent
import me.nya_n.notificationnotifier.ui.screen.license.LicenseContent
import me.nya_n.notificationnotifier.ui.screen.main.MainContent
import me.nya_n.notificationnotifier.ui.screen.main.TabItem
import me.nya_n.notificationnotifier.ui.screen.selection.SelectionContent
import me.nya_n.notificationnotifier.ui.screen.settings.SettingsContent
import me.nya_n.notificationnotifier.ui.screen.target.TargetContent
import me.nya_n.notificationnotifier.ui.theme.AppTheme
import me.nya_n.notificationnotifier.ui.util.Sample

class ContentScreenshotTest {

    @PreviewTest
    @Preview(backgroundColor = 0xFFC7B5A8, showBackground = true, locale = "ja")
    @Composable
    fun MainContentScreenshotTest() {
        val snackbarHostState = remember { SnackbarHostState() }
        val tabItems = listOf(
            TabItem("タブ1", Icons.Outlined.NotificationsActive),
            TabItem("タブ2", Icons.AutoMirrored.Rounded.List),
            TabItem("タブ3", Icons.Outlined.Settings),
        )
        val pagerState = rememberPagerState(pageCount = { tabItems.size })
        AppTheme {
            MainContent(
                snackbarHostState = snackbarHostState,
                tabItems = tabItems,
                pagerState = pagerState
            ) { }
        }
    }

    @PreviewTest
    @Preview(backgroundColor = 0xFFC7B5A8, showBackground = true, locale = "ja")
    @Composable
    fun TargetContentScreenshotTest() {
        val items = listOf(
            InstalledApp("Sample App", "me.nya_n.notificationnotifier"),
            InstalledApp("Sample App", "me.nya_n.notificationnotifier"),
            InstalledApp("Sample App", "me.nya_n.notificationnotifier"),
        )
        AppTheme {
            TargetContent(
                items = items,
                isLoading = false,
                onAppSelected = { }
            )
        }
    }

    @PreviewTest
    @Preview(backgroundColor = 0xFFC7B5A8, showBackground = true, locale = "ja")
    @Composable
    fun DetailContentScreenshotTest() {
        AppTheme {
            DetailContent(
                app = InstalledApp("Sample App Name", "example.sample.test"),
                onDeleteApp = { },
                isIgnoreSummary = false,
                onIgnoreSummaryChanged = { },
                condition = "^.*$",
                onConditionChanged = { }
            )
        }
    }

    @PreviewTest
    @Preview(backgroundColor = 0xFFC7B5A8, showBackground = true, locale = "ja")
    @Composable
    fun SelectionContentScreenshotTest() {
        AppTheme {
            SelectionContent(
                items = Sample.items,
                isLoading = false,
                onAppSelected = { },
                initQuery = "",
                onQueryInputted = { }
            )
        }
    }

    @PreviewTest
    @Preview(backgroundColor = 0xFFC7B5A8, showBackground = true, locale = "ja")
    @Composable
    fun SettingsContentScreenshotTest() {
        AppTheme {
            SettingsContent(
                address = "192.168.11.2:5555",
                versionCode = 1,
                versionName = "1.0",
                onValueChange = { },
                onNotifyTest = { },
                isWifiOnlyNotificationEnabled = false,
                onWifiOnlySettingChanged = { },
                onExportData = { },
                onImportData = { },
                onLicense = { },
                onAboutDeveloper = { }
            )
        }
    }

    @PreviewTest
    @Preview(backgroundColor = 0xFFC7B5A8, showBackground = true, locale = "ja")
    @Composable
    fun LicenseContentScreenshotTest() {
        val snackbarHostState = remember { SnackbarHostState() }
        val libs = Libs(
            libraries = listOf(
                Library(
                    uniqueId = "sample1",
                    artifactVersion = "1.2.3",
                    name = "sample1",
                    description = "test description",
                    website = "https://nya-n.me",
                    developers = listOf(Developer("kani", null)),
                    organization = null,
                    scm = Scm(null, null, null),
                    licenses = setOf(
                        License(
                            name = "Apache-2.0",
                            url = "https://www.apache.org/licenses/LICENSE-2.0",
                            hash = "abc123hash"
                        )
                    )
                ),
                Library(
                    uniqueId = "sample2",
                    artifactVersion = null,
                    name = "sample2",
                    description = null,
                    website = null,
                    developers = listOf(),
                    organization = null,
                    scm = Scm(null, null, null),
                    licenses = setOf(
                        License(
                            name = "MIT",
                            url = "https://opensource.org/licenses/MIT",
                            hash = "def456hash"
                        )
                    ),
                ),
                Library(
                    uniqueId = "sample3",
                    artifactVersion = null,
                    name = "sample3",
                    description = null,
                    website = null,
                    developers = listOf(),
                    organization = null,
                    scm = null,
                    licenses = setOf()
                ),
                Library(
                    uniqueId = "sample4",
                    artifactVersion = null,
                    name = "sample4",
                    description = null,
                    website = null,
                    developers = listOf(Developer("withPaletteFallback 時の色確認用", null)),
                    organization = null,
                    scm = null,
                    licenses = setOf(
                        License(
                            name = "Unknown",
                            url = null,
                            hash = "ghi789hash",
                        )
                    )
                )
            ),
            licenses = setOf(),
        )
        AppTheme {
            LicenseContent(
                snackbarHostState = snackbarHostState,
                libraries = libs,
                dialogLibrary = null,
                onDialogLibraryChange = { },
                onBack = { }
            )
        }
    }

    @PreviewTest
    @Preview(backgroundColor = 0xFFC7B5A8, showBackground = true, locale = "ja")
    @Composable
    private fun DialogLicensePreview() {
        val snackbarHostState = remember { SnackbarHostState() }
        // previewで表示する際に、おそらくDialog内のBoxにフォーカスが当たることが原因で、ライセンス本文の背景の色が変わってしまう。
        // 実機では発生せず、実機とpreviewで見た目が変わってしまうので、このpreviewのみCompositionLocalProviderでIndicationを無効にする。
        val noIndication = object : IndicationNodeFactory {
            override fun create(interactionSource: InteractionSource): DelegatableNode =
                object : Modifier.Node() {}

            override fun equals(other: Any?): Boolean = other === this
            override fun hashCode(): Int = System.identityHashCode(this)
        }
        AppTheme {
            CompositionLocalProvider(LocalIndication provides noIndication) {
                LicenseContent(
                    snackbarHostState = snackbarHostState,
                    libraries = Libs(
                        libraries = listOf(),
                        licenses = setOf()
                    ),
                    dialogLibrary = Library(
                        uniqueId = "sample1",
                        artifactVersion = "1.2.3",
                        name = "sample1",
                        description = "test description",
                        website = "https://nya-n.me",
                        developers = listOf(Developer("kani", null)),
                        organization = null,
                        scm = Scm(null, null, null),
                        licenses = setOf(
                            License(
                                name = "Apache-2.0",
                                url = "https://www.apache.org/licenses/LICENSE-2.0",
                                licenseContent = "Sample license message...",
                                hash = "abc123hash"
                            )
                        )
                    ),
                    onDialogLibraryChange = { },
                    onBack = { },
                )
            }
        }
    }
}