package top.yogiczy.mytv.ui.screens.leanback.settings.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ListItemDefaults
import top.yogiczy.mytv.ui.screens.leanback.settings.LeanbackSettingsCategories
import top.yogiczy.mytv.ui.theme.LeanbackTheme

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun LeanbackSettingsCategoryList(
    modifier: Modifier = Modifier,
    focusedCategoryProvider: () -> LeanbackSettingsCategories = { LeanbackSettingsCategories.entries.first() },
    onFocused: (LeanbackSettingsCategories) -> Unit = {},
    // OK/右键进入右侧内容列表（页面提供，请求右侧内容容器焦点）
    onEnterContent: () -> Unit = {},
    // 页面创建的左侧容器 FocusRequester（右侧内容列表按左时回这里）
    leftFocusRequester: FocusRequester? = null,
) {
    val containerFocusRequester = leftFocusRequester ?: remember { FocusRequester() }

    LeanbackSettingsPagedColumn(
        modifier = modifier,
        itemCount = { LeanbackSettingsCategories.entries.size },
        contentPadding = PaddingValues(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        containerFocusRequester = containerFocusRequester,
        autoFocus = true,
        // 鼠标点击分类项只切分类（落光标），不触发「进入右侧内容」
        itemClickSelects = false,
        onCursorChange = { index -> onFocused(LeanbackSettingsCategories.entries[index]) },
        onSelectItem = { _ -> onEnterContent() },
        onRight = { _ ->
            onEnterContent()
            true
        },
    ) { index, isSelected ->
        val category = LeanbackSettingsCategories.entries[index]
        val pagedActions = LocalSettingsPagedActions.current
        LeanbackSettingsCategoryItem(
            icon = category.icon,
            title = category.title,
            isSelected = isSelected,
            // 点击 = 落光标 + 切换分类（onItemClicked 内含 onCursorChange→onFocused）
            onFocused = { pagedActions?.onItemClicked(index) ?: onFocused(category) },
        )
    }
}

@Composable
private fun LeanbackSettingsCategoryItem(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    isSelected: Boolean = false,
    onFocused: () -> Unit = {},
) {
    // 分类项动作由容器分发（OK/右键 → 焦点移到右侧内容列表）；
    // 鼠标点击分类项 → 更新右侧显示的分类
    androidx.tv.material3.ListItem(
        selected = isSelected,
        onClick = onFocused,
        leadingContent = { androidx.tv.material3.Icon(icon, title) },
        headlineContent = { androidx.tv.material3.Text(text = title) },
        colors = ListItemDefaults.colors(
            // 翻页模式光标高亮（白底黑字，与右侧内容列表一致）
            selectedContainerColor = MaterialTheme.colorScheme.onBackground,
            selectedContentColor = MaterialTheme.colorScheme.background,
        ),
        modifier = modifier
            // 鼠标/触摸点击分类项（tv-material 的 onClick 只响应按键）
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFocused,
            )
            .focusProperties { canFocus = false },
    )
}

@Preview
@Composable
private fun LeanbackSettingsCategoryItemPreview() {
    LeanbackTheme {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            LeanbackSettingsCategoryItem(
                icon = LeanbackSettingsCategories.ABOUT.icon,
                title = LeanbackSettingsCategories.ABOUT.title,
            )

            LeanbackSettingsCategoryItem(
                icon = LeanbackSettingsCategories.ABOUT.icon,
                title = LeanbackSettingsCategories.ABOUT.title,
                isSelected = true,
            )
        }
    }
}

@Preview
@Composable
private fun LeanbackSettingsCategoryListPreview() {
    LeanbackTheme {
        LeanbackSettingsCategoryList()
    }
}
