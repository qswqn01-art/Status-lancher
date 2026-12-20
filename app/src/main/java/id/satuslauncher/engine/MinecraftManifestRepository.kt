package id.satuslauncher.engine

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class MinecraftVersion(
    val id: String,
    val type: String,
    val url: String,
    val releaseTime: String
)

data class DownloadArtifact(
    val path: String,
    val url: String,
    val sha1: String?,
    val size: Long
)

data class VersionInstallPlan(
    val version: MinecraftVersion,
    val client: DownloadArtifact?,
    val libraries: List<DownloadArtifact>,
    val assetIndex: DownloadArtifact?
)

/** Reads Mojang's public version manifest and resolves the core files for a version. */
class MinecraftManifestRepository {
    companion object {
        const val MANIFEST_URL =
            "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"
    }

    fun fetchVersions(): List<MinecraftVersion> {
        val root = JSONObject(readText(MANIFEST_URL))
        val versions = root.getJSONArray("versions")
        return buildList {
            for (index in 0 until versions.length()) {
                val item = versions.getJSONObject(index)
                add(
                    MinecraftVersion(
                        id = item.getString("id"),
                        type = item.optString("type", "unknown"),
                        url = item.getString("url"),
                        releaseTime = item.optString("releaseTime")
                    )
                )
            }
        }
    }

    fun resolveInstallPlan(version: MinecraftVersion): VersionInstallPlan {
        val metadata = JSONObject(readText(version.url))
        val downloads = metadata.optJSONObject("downloads")
        val client = downloads?.optJSONObject("client")?.toArtifact(
            "versions/${version.id}/${version.id}.jar"
        )

        val libraries = mutableListOf<DownloadArtifact>()
        val libraryArray = metadata.optJSONArray("libraries")
        if (libraryArray != null) {
            for (index in 0 until libraryArray.length()) {
                val library = libraryArray.getJSONObject(index)
                val artifact = library.optJSONObject("downloads")
                    ?.optJSONObject("artifact") ?: continue
                val path = artifact.optString("path")
                val url = artifact.optString("url")
                if (path.isNotBlank() && url.startsWith("https://")) {
                    libraries += artifact.toArtifact(path)
                }
            }
        }

        val assetObject = metadata.optJSONObject("assetIndex")
        val assetIndex = assetObject?.let {
            DownloadArtifact(
                path = "assets/indexes/${it.optString("id")}.json",
                url = it.optString("url"),
                sha1 = it.optString("sha1").ifBlank { null },
                size = it.optLong("size")
            )
        }

        return VersionInstallPlan(version, client, libraries, assetIndex)
    }

    private fun JSONObject.toArtifact(path: String) = DownloadArtifact(
        path = path,
        url = optString("url"),
        sha1 = optString("sha1").ifBlank { null },
        size = optLong("size")
    )

    private fun readText(address: String): String {
        val connection = URL(address).openConnection() as HttpURLConnection
        connection.connectTimeout = 15_000
        connection.readTimeout = 30_000
        connection.setRequestProperty("User-Agent", "SatusLauncher/0.2")
        return try {
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }
}
