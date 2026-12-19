# Satus Launcher

An Android launcher UI starter for Minecraft Java Edition, with a liquid-glass visual style.

## Current build
- Android/Kotlin project skeleton
- Liquid-glass-inspired translucent cards and gradient background
- Home, Versions, Mods, Shaders, Resource Packs, and Settings screens
- GitHub Actions workflow to build a debug APK

## Important status
This first alpha is a UI starter, not yet a functional Minecraft launcher. Minecraft runtime integration, Microsoft sign-in, game version/library/asset downloads, Java runtime management, renderer support, mod/shader/resource-pack installation and actual game launching are not implemented yet.

Never enter account credentials into this prototype.

## Build
The GitHub Actions workflow runs on pushes to main and can also be started manually from Actions. It builds a debug APK and uploads it as an artifact.

Target development device: Realme Note 50 (RMX3834), Android 15, 4 GB RAM.
