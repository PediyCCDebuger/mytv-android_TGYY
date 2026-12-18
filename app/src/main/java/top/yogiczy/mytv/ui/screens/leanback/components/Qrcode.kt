package top.yogiczy.mytv.ui.screens.leanback.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import io.github.alexzhirkevich.qrose.options.QrBallShape
import io.github.alexzhirkevich.qrose.options.QrFrameShape
import io.github.alexzhirkevich.qrose.options.QrPixelShape
import io.github.alexzhirkevich.qrose.options.QrShapes
import io.github.alexzhirkevich.qrose.options.circle
import io.github.alexzhirkevich.qrose.options.roundCorners
import io.github.alexzhirkevich.qrose.rememberQrCodePainter

@Composable
fun LeanbackQrcode(
    modifier: Modifier = Modifier,
    text: String,
) {
    Box(
        modifier = modifier
            .background(
                color = MaterialTheme.colorScheme.onBackground,
                shape = MaterialTheme.shapes.medium,
            )
    ) {
        Image(
            modifier = Modifier
                .fillMaxSize()
                .align(Alignment.Center)
                .padding(10.dp),
            painter = rememberQrCodePainter(
                data = text,
                shapes = QrShapes(
                    ball = QrBallShape.circle(),
                    darkPixel = QrPixelShape.roundCorners(),
                    frame = QrFrameShape.roundCorners(.25f),
                ),
            ),
            contentDescription = text,
        )
    }
}

/**
 * 扫码弹窗。openInBrowser=true 时额外提供“本机打开设置网页”按钮：
 * 应用装在手机上时无法给自己扫码，但设置服务就跑在本机 127.0.0.1:10481，
 * 用系统浏览器直接打开即可进入同一配置页（含备份/恢复）。
 */
@Composable
fun LeanbackQrcodeDialog(
    modifier: Modifier = Modifier,
    text: String,
    description: String? = null,
    showDialogProvider: () -> Boolean = { false },
    onDismissRequest: () -> Unit = {},
    openInBrowser: Boolean = false,
) {
    val context = LocalContext.current
    if (showDialogProvider()) {
        AlertDialog(
            modifier = modifier,
            properties = DialogProperties(usePlatformDefaultWidth = false),
            onDismissRequest = onDismissRequest,
            confirmButton = {
                if (openInBrowser) {
                    TextButton(onClick = { openLocalSettingsInBrowser(context) }) {
                        Text(text = "本机打开设置网页")
                    }
                } else {
                    description?.let { Text(text = it) }
                }
            },
            text = {
                LeanbackQrcode(
                    text = text,
                    modifier = Modifier
                        .width(240.dp)
                        .height(240.dp),
                )
            },
        )
    }
}

private fun openLocalSettingsInBrowser(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("http://127.0.0.1:10481"))
    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "未找到可用浏览器", Toast.LENGTH_SHORT).show()
    }
}