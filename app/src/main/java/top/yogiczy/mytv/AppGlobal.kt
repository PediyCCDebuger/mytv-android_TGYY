package top.yogiczy.mytv

import android.content.Context
import java.io.File

/**
 * 应用全局变量
 */
object AppGlobal {
    /**
     * 缓存目录
     */
    lateinit var cacheDir: File

    /** 应用上下文：用于读取 assets 内置的默认源/备用源/初始配置 */
    lateinit var appContext: Context
}