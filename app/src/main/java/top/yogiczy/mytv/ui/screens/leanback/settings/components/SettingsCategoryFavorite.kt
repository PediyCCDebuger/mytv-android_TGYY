package top.yogiczy.mytv.ui.screens.leanback.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.tv.foundation.lazy.list.TvLazyColumn
import top.yogiczy.mytv.ui.screens.leanback.settings.LeanbackSettingsViewModel
import top.yogiczy.mytv.ui.theme.LeanbackTheme

@Composable
fun LeanbackSettingsCategoryFavorite(
    modifier: Modifier = Modifier,
    containerFocusRequester: FocusRequester? = null,
    onExitContent: () -> Unit = {},
    settingsViewModel: LeanbackSettingsViewModel = viewModel(),
) {

    LeanbackSettingsPagedColumn(
        modifier = modifier,
        containerFocusRequester = containerFocusRequester,
        itemCount = { 3 },
        onLeft = { _ ->
            onExitContent()
            true
        },
    ) { index, isSelected ->
        when (index) {
            0 -> LeanbackSettingsCategoryListItem(
                pagedIndex = 0,
                selected = isSelected,
                headlineContent = "收藏启用",
                trailingContent = {
                    Switch(
                        checked = settingsViewModel.iptvChannelFavoriteEnable,
                        onCheckedChange = null
                    )
                },
                onSelected = {
                    settingsViewModel.iptvChannelFavoriteEnable =
                        !settingsViewModel.iptvChannelFavoriteEnable
                    if (!settingsViewModel.iptvChannelFavoriteEnable) {
                        settingsViewModel.iptvChannelFavoriteListVisible = false
                    }
                },
            )

            1 -> LeanbackSettingsCategoryListItem(
                pagedIndex = 1,
                selected = isSelected,
                headlineContent = "当前已收藏",
                supportingContent = "包括不存在直播源中的频道",
                trailingContent = "${settingsViewModel.iptvChannelFavoriteList.size}个频道",
            )

            else -> LeanbackSettingsCategoryListItem(
                pagedIndex = 2,
                selected = isSelected,
                headlineContent = "清空全部收藏",
                supportingContent = "短按立即清空全部收藏",
                onSelected = {
                    settingsViewModel.iptvChannelFavoriteList = emptySet()
                    settingsViewModel.iptvChannelFavoriteListVisible = false
                }
            )
        }
    }
}

@Preview
@Composable
private fun LeanbackSettingsCategoryFavoritePreview() {
    LeanbackTheme {
        LeanbackSettingsCategoryFavorite(
            modifier = Modifier.padding(20.dp),
            settingsViewModel = LeanbackSettingsViewModel().apply {
                iptvChannelFavoriteList = setOf("CCTV-1", "CCTV-2", "CCTV-3")
            }
        )
    }
}
