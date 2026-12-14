# Jordy Client — Minecraft 26.3 Fabric

A client-side Fabric mod project using the package `com.jordynz.jordyclient` and mod ID `jordyclient`.

## Build with GitHub Actions

1. Create a new GitHub repository.
2. Extract this ZIP.
3. Upload **the contents** of the `Jordy-Client-26.3` folder to the repository root (do not upload an extra nested folder).
4. Open the repository's **Actions** tab.
5. The `Build Jordy Client` workflow runs on push.
6. Open the successful workflow run and download the `Jordy-Client-26.3` artifact. The mod JAR is inside it.

The workflow uses Java 25 and Gradle 9.8.0. Minecraft 26.3 is targeted explicitly.

## Default key

Press **J** to open Jordy Client. Change it under Options → Controls → Key Binds → Jordy Client.

## Current starter features

- Purple Jordy Client menu with six navigation pages.
- Messages page sends `/msg username message`.
- Balance page requests `/bal` and attempts to read a balance line from server chat.
- RTP page cycles through East, West, Oce, Eu central, Eu West and Asia, then sends `/rtp region`; RTPQ sends `/rtpq`.
- Text page adds up to eight simple HUD text lines and can clear them.
- Auctions page tracks payment chat messages matching `username paid you amount` while the tracker is running.
- Payment notifications appear briefly in the top-right corner.
- All player identity is read from the local Minecraft profile at runtime.

## Important limitations in this first build

This is a **starter implementation**, not a finished release. DonutSMP's exact scoreboard and `/bal` output formats can change, so balance parsing may need a small adjustment after testing on the server. The daily figure currently counts recognized incoming payments; outgoing spending and a midnight reset are not implemented yet.

The RTP region names are sent as lower-case command arguments with spaces removed. If DonutSMP expects different exact aliases (for example `eucentral` versus `eu-central`), update the mapping in `JordyScreen.java`.

The Texture Packs page is currently an informational placeholder; automatic pack listing and toggling are not implemented yet. The text overlay currently supports adding and clearing lines, but drag positioning, per-line sizing, and color controls are follow-up work. The player skin preview is also not yet rendered in the menu. Settings are currently runtime-only and are not yet saved separately for each profile.

## Technical notes

- Client-only: it does not require installation on the DonutSMP server.
- No server-side commands are registered by this mod.
- No player identity or settings are hardcoded; each installation uses its own Minecraft profile.
- The menu uses the current 26.3 GUI extraction API (`GuiGraphicsExtractor`).
