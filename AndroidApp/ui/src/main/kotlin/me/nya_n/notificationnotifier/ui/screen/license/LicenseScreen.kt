package me.nya_n.notificationnotifier.ui.screen.license

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mikepenz.aboutlibraries.Libs
import com.mikepenz.aboutlibraries.entity.Developer
import com.mikepenz.aboutlibraries.entity.Library
import com.mikepenz.aboutlibraries.entity.License
import com.mikepenz.aboutlibraries.entity.Scm
import com.mikepenz.aboutlibraries.ui.compose.LibraryDefaults
import com.mikepenz.aboutlibraries.ui.compose.android.produceLibraries
import com.mikepenz.aboutlibraries.ui.compose.m3.LibrariesContainer
import com.mikepenz.aboutlibraries.ui.compose.m3.libraryColors
import com.mikepenz.aboutlibraries.ui.compose.m3.style.LightM3LicensePalette
import com.mikepenz.aboutlibraries.ui.compose.m3.style.m3VariantColors
import com.mikepenz.aboutlibraries.ui.compose.style.LicenseHueResolver
import com.mikepenz.aboutlibraries.ui.compose.style.defaultLicensePalette
import com.mikepenz.aboutlibraries.ui.compose.style.withPaletteFallback
import com.mikepenz.aboutlibraries.ui.compose.variant.LibraryActionMode
import com.mikepenz.aboutlibraries.ui.compose.variant.LibraryDetailMode
import me.nya_n.notificationnotifier.ui.common.AppScaffold
import me.nya_n.notificationnotifier.ui.theme.AppColors
import me.nya_n.notificationnotifier.ui.theme.AppTheme

@Composable
fun LicenseScreen(
    onNavigateBack: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val libraries by produceLibraries()
    var openDialog by remember { mutableStateOf<Library?>(null) }
    LicenseContent(
        snackbarHostState = snackbarHostState,
        libraries = libraries,
        dialogLibrary = openDialog,
        onDialogLibraryChange = { openDialog = it },
        onBack = onNavigateBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LicenseContent(
    snackbarHostState: SnackbarHostState,
    libraries: Libs?,
    dialogLibrary: Library?,
    onDialogLibraryChange: (Library?) -> Unit,
    onBack: () -> Unit,
) {
    AppScaffold(
        snackbarHostState = snackbarHostState,
        onBack = onBack
    ) {
        LibrariesContainer(
            libraries,

            // previewでDialog表示の確認をするために、下記4引数を必要とする方の LibrariesContainer を使っている
            // シートで開く経路はないので null
            dialogLibrary = dialogLibrary,
            sheetLibrary = null,
            onDialogLibraryChange = onDialogLibraryChange,
            onSheetLibraryChange = { },

            Modifier
                .padding(it)
                .fillMaxSize(),
            colors = LibraryDefaults.libraryColors(
                libraryBackgroundColor = Color.Transparent,
                dialogBackgroundColor = AppColors.BasicBlack,
                dialogContentColor = Color.White,
                dialogConfirmButtonColor = Color.White,
            ),
            variantColors = LibraryDefaults.m3VariantColors(
                rowBackground = Color.Transparent,
                rowExpandedBackground = Color.Transparent,
                rowOnBackground = AppColors.Brown,
                rowSubtleContent = AppColors.Brown,
                actionOutlineContent = AppColors.Brown,
                actionOutlineBorder = AppColors.Brown,
                licenseHueResolver = LicenseHueResolver(LightM3LicensePalette)
                    .withPaletteFallback(defaultLicensePalette(isDark = false)),
            ),
            divider = {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .padding(horizontal = 16.dp)
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                )
            },
            actionMode = LibraryActionMode.Chips,
            detailMode = LibraryDetailMode.Inline,
        )
    }
}

@Preview
@Composable
private fun LicensePreview() {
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
            onBack = { },
        )
    }
}

@Preview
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
