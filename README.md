# Glowing Lamp — Smart NPC Builder (Forge 1.20.1)

Glowing Lamp is an experimental Forge 1.20.1 companion/integration project for [SmartNpc](https://github.com/PlaIsMe/SmartNpc). The goal is to give player-like NPCs practical construction skills, with optional online AI and Schematicraft as a schematic catalogue/download provider.

## Target features

- Optional online AI provider (API key configured locally; no model download required).
- Schematicraft search and schematic download integration.
- Survival-aware construction: inspect NPC inventory, calculate missing materials, gather/craft where possible, then place blocks one at a time.
- Redstone-aware builds: preserve block states/orientation and validate mechanisms.
- Build preview, material checklist, pause/resume/cancel, progress reporting and protection checks.
- Server-authoritative block placement; AI/API responses are untrusted plans, never executable game code.

## Current status

**Foundation / API integration stage.** This repository is not yet a finished playable mod. Schematicraft requires a user-created bearer key. Search/download DTOs and schematic decoding must be verified against the current OpenAPI schema before wiring them into the in-game build queue. Survival mode must use an inventory-backed placement queue, not direct schematic pasting.

## Compatibility

- Minecraft 1.20.1
- Forge 47.x
- Java 17
- SmartNpc 1.20.1 (intended integration dependency)

## Schematicraft

API reference: https://schematicraft.com/api/v1/docs  
In-game API overview: https://schematicraft.com/api/ingame/v1/docs

Create an API key in your Schematicraft account settings. Store it in the local Forge config; never commit it, paste it into issues, or send it to an AI provider. The in-game API uses `Authorization: Bearer <key>`.

## Build

Install JDK 17 and Gradle, then run `gradle build`. The resulting jar is under `build/libs/`.

## Design rules

1. AI may propose goals and block layouts; only validated server code can mutate the world.
2. Survival builds consume real inventory items. Creative/permission bypasses must be explicit.
3. Enforce configurable maximum dimensions, block counts, distance, and request rate.
4. Never load arbitrary URLs returned by an API; use the fixed Schematicraft HTTPS origin.
5. Keep API credentials out of logs, chat, crash reports, and synced client config.
6. Treat redstone as block-state + neighbor-update behavior, not as a decorative schematic.

## Upstream

SmartNpc is GPL-3.0. This repository is an independent integration project; preserve required upstream notices if SmartNpc code is copied or modified. See the [upstream license](https://github.com/PlaIsMe/SmartNpc/blob/1.20.1/LICENSE.md).
