package id.satuslauncher.engine

import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * Downloads every object referenced by Mojang's asset index.
 * This completes the asset stage, but does not prepare natives or launch Java.
 */
class SatusAssetInstaller(
    private val gameDirectory: File,
    private val onProgress: (InstallProgress) -> Unit = {}
) {
    fun install(assetIndexFile: File): Int {
        require(assetIndexFile.isFile) { "Asset index is missing." }
        val root = JSONObject(assetIndexFile.readText())
        val objects = root.getJSONObject("objects")
        val assetsDirectory = File(gameDirectory, "assets")
        val virtual = root.optBoolean("virtual", false)
        val mapToResources = root.optBoolean("map_to_resources", false)
        var completed = 0
        val total = objects.length()

        val keys = objects.keys()
        while (keys.hasNext()) {
            val name = keys.next()
            val item = objects.getJSONObject(name)
            val hash = item.getString("hash")
            require(hash.matches(Regex("[0-9a-fA-F]{40}"))) { "Invalid asset hash." }
            val relative = "objects/${hash.substring(0, 2)}/$hash"
            val destination = safeFile(assetsDirectory, relative)
            if (!destination.isFile || !matchesSha1(destination, hash)) {
                download("https://resources.download.minecraft.net/${hash.substring(0, 2)}/$hash", destination, hash)
            }
            if (virtual || mapToResources) {
                val virtualPath = if (virtual) "virtual/legacy/$name" else "resources/$name"
                val mapped = safeFile(assetsDirectory, virtualPath)
                mapped.parentFile?.mkdirs()
                if (!mapped.exists()) {
                    mapped.parentFile?.mkdirs()
                    try { java.nio.file.Files.copy(destination.toPath(), mapped.toPath()) } catch (_: Exception) {}
                }
            }
            completed++
            onProgress(InstallProgress(completed, total, name))
        }
        return completed
    }

    private fun safeFile(root: File, relative: String): File {
        require(!relative.startsWith("/") && !relative.contains("\\"))
        val base = root.canonicalFile
        val target = File(base, relative).canonicalFile
        require(target.path.startsWith(base.path + File.separator)) { "Unsafe asset path." }
        target.parentFile?.mkdirs()
        return target
    }

    private fun download(address: String, destination: File, sha1: String) {
        val connection = URL(address).openConnection() as HttpURLConnection
        connection.connectTimeout = 20000
        connection.readTimeout = 60000
        val part = File(destination.parentFile, destination.name + ".part")
        try {
            connection.inputStream.use { input -> part.outputStream().use { output -> input.copyTo(output) } }
            require(matchesSha1(part, sha1)) { "Asset verification failed: ${destination.name}" }
            if (destination.exists()) destination.delete()
            check(part.renameTo(destination)) { "Could not save asset." }
        } finally {
            connection.disconnect()
            if (part.exists()) part.delete()
        }
    }

    private fun matchesSha1(file: File, expected: String): Boolean {
        val digest = MessageDigest.getInstance("SHA-1")
        FileInputStream(file).use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                digest.update(buffer, 0, n)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }.equals(expected, true)
    }
}
