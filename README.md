# Satus Launcher

Android Kotlin launcher interface for Minecraft Java Edition.

## Implemented in alpha
- Official Mojang version manifest browser.
- Download official version JSON metadata.
- Modrinth search for mods, shaders, and resource packs.
- Download latest project files through Android Download Manager to Downloads/Satus.
- Import local .jar / .zip files into app-private mod, shaderpack, and resourcepack folders.
- Saved preference controls for memory, resolution, and renderer.

## Not implemented yet
- Full Minecraft version installation (client jar, libraries, assets, natives and checksums).
- PojavLauncher runtime embedding and actual Play/launch flow.
- Automatic copying/import of downloaded files into a selected game profile.
- Microsoft authentication and profile management.
- Applying RAM, resolution, and renderer preferences to the game process.

The PojavLauncher button only opens the separate PojavLauncher app if it is installed. It does not embed Pojav or start a game from Satus. The version screen currently downloads metadata only, not a playable installation.

## Build
GitHub Actions builds a debug APK with JDK 17 and Gradle 8.7.
