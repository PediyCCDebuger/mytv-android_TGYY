package top.yogiczy.mytv.ui.screens.leanback.classicpanel.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * 单行文字：放得下就正常显示，放不下且 [enabled] 时从右往左循环滚动。
 *
 * 与 Compose 内置的 basicMarquee 相比，这里自己算滚动距离，保证「滚到末尾时
 * 文字右缘正好贴容器右缘」——停顿的那几秒最后几个字是完整可读的，
 * 不会出现末尾字被切掉一半的情况。
 *
 * @param speed 滚动速度（dp/秒）
 * @param startHoldMillis 滚动前的起始停留
 * @param endHoldMillis 滚到末尾后的停留（此时全文末尾完整可见）
 * @param loopRestMillis 回到开头后的短暂停留
 */
@Composable
fun LeanbackMarqueeText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    enabled: Boolean = true,
    speed: Dp = 30.dp,
    startHoldMillis: Long = 900L,
    endHoldMillis: Long = 1800L,
    loopRestMillis: Long = 700L,
) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    var containerWidth by remember { mutableIntStateOf(0) }

    // 文本在单行、不限宽约束下的自然宽度，用来判断是否真的放不下
    val naturalWidth = remember(text, style, density) {
        measurer.measure(
            text = AnnotatedString(text),
            style = style,
            maxLines = 1,
            softWrap = false,
            constraints = Constraints(),
        ).size.width
    }

    val shouldScroll = enabled && containerWidth > 0 && naturalWidth > containerWidth
    val offsetX = remember { Animatable(0f) }

    LaunchedEffect(shouldScroll, text, naturalWidth, containerWidth) {
        offsetX.snapTo(0f)
        if (!shouldScroll) return@LaunchedEffect
        val distance = (naturalWidth - containerWidth).toFloat()
        val pxPerSecond = with(density) { speed.toPx() }
        val durationMs = (distance / pxPerSecond * 1000f).toInt().coerceAtLeast(600)
        delay(startHoldMillis)
        while (true) {
            // 滚到 -distance 时文字右缘正好与容器右缘对齐，末尾完整可见
            offsetX.animateTo(-distance, tween(durationMs, easing = LinearEasing))
            delay(endHoldMillis)
            offsetX.snapTo(0f)
            delay(loopRestMillis)
        }
    }

    Box(
        // 滚动时文字会超出容器宽度，须在容器上裁剪，否则会盖到列表右侧
        modifier = modifier
            .clipToBounds()
            .onSizeChanged { containerWidth = it.width },
        contentAlignment = Alignment.CenterStart,
    ) {
        if (!shouldScroll) {
            Text(
                text = text,
                modifier = Modifier.fillMaxWidth(),
                style = style,
                color = color,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        } else {
            Text(
                text = text,
                modifier = Modifier
                    .wrapContentWidth(Alignment.Start, unbounded = true)
                    .offset { IntOffset(offsetX.value.roundToInt(), 0) },
                style = style,
                color = color,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Visible,
            )
        }
    }
}
