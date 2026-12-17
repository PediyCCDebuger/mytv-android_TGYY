package top.yogiczy.mytv.data.repositories

import top.yogiczy.mytv.AppGlobal
import java.io.File
import java.security.MessageDigest

/**
 * 源缓存文件工具：统一缓存目录路径、SHA-256 计算与按前缀清理。
 */
internal object CacheStorage {
    fun file(name: String): File = File(AppGlobal.cacheDir, name)

    fun readTextOrNull(file: File): String? =
        if (file.exists()) runCatching { file.readText() }.getOrNull() else null

    fun writeText(file: File, text: String) {
        file.parentFile?.mkdirs()
        file.writeText(text)
    }

    fun sha256Hex(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).toHex()

    fun sha256Hex(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                digest.update(buffer, 0, n)
            }
        }
        return digest.digest().toHex()
    }

    fun deleteByPrefix(prefix: String) {
        AppGlobal.cacheDir.listFiles()?.forEach { file ->
            if (file.name.startsWith(prefix)) runCatching { file.delete() }
        }
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
}
