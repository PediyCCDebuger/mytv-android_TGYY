package top.yogiczy.mytv.ui.screens.leanback.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.unit.dp
import top.yogiczy.mytv.ui.screens.leanback.settings.LeanbackSettingsCategories
import top.yogiczy.mytv.utils.Logger

@Composable
fun LeanbackSettingsCategoryContent(
    modifier: Modifier = Modifier,
    focusedCategoryProvider: () -> LeanbackSettingsCategories = { LeanbackSettingsCategories.entries.first() },
    containerFocusRequester: FocusRequester? = null,
    onExitContent: () -> Unit = {},
) {
    val focusedCategory = focusedCategoryProvider()

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(text = focusedCategory.title, style = MaterialTheme.typography.headlineSmall)

        when (focusedCategory) {
            LeanbackSettingsCategories.ABOUT -> LeanbackSettingsCategoryAbout(
                containerFocusRequester = containerFocusRequester,
                onExitContent = onExitContent,
            )
            LeanbackSettingsCategories.APP -> LeanbackSettingsCategoryApp(
                containerFocusRequester = containerFocusRequester,
                onExitContent = onExitContent,
            )
            LeanbackSettingsCategories.IPTV -> LeanbackSettingsCategoryIptv(
                containerFocusRequester = containerFocusRequester,
                onExitContent = onExitContent,
            )
            LeanbackSettingsCategories.EPG -> LeanbackSettingsCategoryEpg(
                containerFocusRequester = containerFocusRequester,
                onExitContent = onExitContent,
            )
            LeanbackSettingsCategories.UI -> LeanbackSettingsCategoryUI(
                containerFocusRequester = containerFocusRequester,
                onExitContent = onExitContent,
            )
            LeanbackSettingsCategories.FAVORITE -> LeanbackSettingsCategoryFavorite(
                containerFocusRequester = containerFocusRequester,
                onExitContent = onExitContent,
            )
            LeanbackSettingsCategories.UPDATE -> LeanbackSettingsCategoryUpdate(
                containerFocusRequester = containerFocusRequester,
                onExitContent = onExitContent,
            )
            LeanbackSettingsCategories.VIDEO_PLAYER -> LeanbackSettingsCategoryVideoPlayer(
                containerFocusRequester = containerFocusRequester,
                onExitContent = onExitContent,
            )
            LeanbackSettingsCategories.HTTP -> LeanbackSettingsCategoryHttp(
                containerFocusRequester = containerFocusRequester,
                onExitContent = onExitContent,
            )
            LeanbackSettingsCategories.DEBUG -> LeanbackSettingsCategoryDebug(
                containerFocusRequester = containerFocusRequester,
                onExitContent = onExitContent,
            )
            LeanbackSettingsCategories.LOG -> LeanbackSettingsCategoryLog(
                containerFocusRequester = containerFocusRequester,
                onExitContent = onExitContent,
                history = Logger.history,
            )
            LeanbackSettingsCategories.YSP_LOG -> LeanbackSettingsCategoryYspLog(
                containerFocusRequester = containerFocusRequester,
                onExitContent = onExitContent,
            )
            LeanbackSettingsCategories.MORE -> LeanbackSettingsCategoryMore(
                containerFocusRequester = containerFocusRequester,
                onExitContent = onExitContent,
            )
        }
    }
}