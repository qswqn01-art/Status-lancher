package id.satuslauncher.engine

import java.io.File
import java.io.FileInputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

data class InstallProgress(
    val completed: Int,
    val total: Int,
    val currentFile: String
)

/**
 * Installs the client jar, Maven library artifacts and asset-index metadata.
 * This is the core-file stage only; asset objects, native extraction and runtime
 * bootstrapping are separate stages and are deliberately not reported as complete.
 */
class SatusInstaller(
    private val gameDirectory: File,
    private val onProgress: (InstallProgress) -> Unit = {}
) {
    fun installCore(plan: VersionInstallPlan): File {
        val versionDirectory = File(gameDirectory, "versions/${plan.version.id}")
        versionDirectory.mkdirs()

        val tasks = buildList {
            plan.client?.let { add(it) }
            addAll(plan.libraries)
            plan.assetIndex?.let { add(it) }
        }
        require(tasks.isNotEmpty()) { "Mojang did not provide downloadable core artifacts." }

        tasks.forEachIndexed { index, artifact ->
            val destination = safeFile(artifact.path)
            if (!destination.isFile || !matchesSha1(destination, artifact.sha1)) {
                download(artifact, destination)
            }
            onProgress(InstallProgress(index + 1, tasks.size, artifact.path))
        }

        return versionDirectory
    }

    private fun safeFile(relativePath: String): File {
        require(!relativePath.startsWith("/") && !relativePath.contains("\\"))
        val root = gameDirectory.canonicalFile
        val target = File(root, relativePath).canonicalFile
        require(target.path.startsWith(root.path + File.separator)) {
            "Invalid artifact path from version metadata."
        }
        target.parentFile?.mkdirs()
        return target
    }

    private fun download(artifact: DownloadArtifact, destination: File) {
        require(artifact.url.startsWith("https://")) { "Only HTTPS downloads are allowed." }
        val connection = URL(artifact.url).openConnection() as HttpURLConnection
        connection.connectTimeout = 20_000
        connection.readTimeout = 60_000
        connection.setRequestProperty("User-Agent", "SatusLauncher/0.2")
        val temporary = File(destination.parentFile, destination.name + ".part")
        try {
            connection.inputStream.use { input ->
                temporary.outputStream().use { output -> input.copyTo(output) }
            }
            require(temporary.isFile && temporary.length() > 0L) {
                "Downloaded file is empty: ${artifact.path}"
            }
            require(matchesSha1(temporary, artifact.sha1)) {
                "SHA-1 verification failed: ${artifact.path}"
            }
            if (destination.exists()) destination.delete()
            check(temporary.renameTo(destination)) { "Could not finalize ${artifact.path}" }
        } finally {
            connection.disconnect()
            if (temporary.exists()) temporary.delete()
        }
    }

    private fun matchesSha1(file: File, expected: String?): Boolean {
        if (expected.isNullOrBlank()) return true
        val digest = MessageDigest.getInstance("SHA-1")
        FileInputStream(file).use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        val actual = digest.digest().joinToString("") { "%02x".format(it) }
        return actual.equals(expected, ignoreCase = true)
    }
}
