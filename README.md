# Satus Launcher

An independent Android launcher project for Minecraft: Java Edition. The project owns its launcher UI, version catalog, installation pipeline and game bootstrap architecture. It does not require opening the PojavLauncher app as its user interface.

## Current alpha features
- Android Kotlin application with a dark glass-inspired interface.
- Live official Mojang version manifest browser.
- Modrinth catalog search and release downloads for mods, shaders and resource packs.
- Import local mod, shader-pack and resource-pack files into app-private storage.
- Saved launcher preferences for memory, resolution and renderer.
- Satus Engine source foundation:
  - Reads Mojang's official version manifest and per-version metadata.
  - Resolves the client jar, Maven library artifacts and asset-index metadata.
  - Downloads core artifacts over HTTPS and verifies SHA-1 when Mojang provides a checksum.
  - Rejects unsafe artifact paths and uses temporary files before finalizing downloads.

## Important implementation status
The Satus Engine core installer is an early installation stage, not yet a complete playable Minecraft installation. It does not yet download all asset objects, apply version-specific library rules, extract Android-compatible native libraries, provide a Java runtime, authenticate Microsoft accounts, or bootstrap the game process. The current Home button that detects PojavLauncher is a temporary diagnostic shortcut; it is not the Satus game engine and will be removed when the internal runtime path is ready.

## Roadmap
1. Complete Mojang asset-object installation and library rule resolution.
2. Add Android-compatible Java runtime and native-library preparation.
3. Implement game bootstrap and in-app game surface/session lifecycle.
4. Add Microsoft authentication and per-version profiles.
5. Connect Fabric/Forge, mods, shaders and resource packs to installed profiles.
6. Apply memory, resolution and renderer settings to the runtime.

## Build
GitHub Actions builds a debug APK with JDK 17 and Gradle 8.7.
