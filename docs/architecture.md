# Architecture and implementation plan

## Upstream SmartNpc integration

The upstream SmartNpc 1.20.1 source already has a rich server-side player-NPC implementation. Its common module includes AI chat/runtime providers, persistent NPC memory, NpcGoalBridge, resource gathering, GatherMissingBuildMaterialGoal, BuildHouseGoal, and TerraformBuildSiteGoal.

Glowing Lamp should extend those systems rather than create a second fake-player entity or duplicate the NPC's survival logic. The current repository is a standalone Forge integration shell; it does not yet import or patch upstream SmartNpc source.

## Planned pipeline

1. **Intent** — NPC receives a construction goal through its existing AI/task system.
2. **Discovery** — query Schematicraft's in-game API for a schematic. API request/response DTOs must match the live OpenAPI schema.
3. **Decode** — validate the downloaded format and decode block states, dimensions, palette and block entities. Reject unsupported or oversized data.
4. **Material plan** — aggregate required item counts; compare with the NPC inventory and available crafting/gathering options.
5. **Site plan** — choose a safe placement origin; check world border, build radius, claims/protection hooks, replaceability and hazards.
6. **Execution** — enqueue one or a few placements per tick on the logical server thread. Survival mode consumes matching items. Re-check each target immediately before placement.
7. **Verification** — wait for neighbor updates and redstone ticks, then test the mechanism's expected behavior where possible.
8. **Memory** — store the result, missing resources, failure reason and resumable queue state.

## Redstone handling

Redstone is not just a set of blocks. Directional states, repeater delay, comparator mode, powered state, observer pulses, block entities and neighbor updates matter. The builder must preserve supported states, place support blocks first, then directional components, and allow the world to tick between dependent steps. Unsupported block entities should be reported rather than silently discarded.

## Threading and safety

- HTTP work runs asynchronously and never accesses Minecraft world objects.
- All inventory reads, pathfinding, block checks and placements run on the logical server thread.
- API output and AI output are untrusted input.
- API keys remain in local server configuration and are never included in chat, logs or AI prompts.
- Only the fixed HTTPS Schematicraft API origin is trusted. Do not follow arbitrary URLs returned in API payloads.
- Every build has limits for volume, height, radius, request count and per-tick placement rate.
- No world mutation occurs until a player/server owner approves the plan.

## Current implementation

- Forge 1.20.1 project skeleton and metadata.
- Local Forge config for the Schematicraft key and build safety limits.
- Bounded asynchronous HTTP transport for the Schematicraft in-game API.
- GitHub Actions build workflow.

Not implemented yet: API DTO binding, schematic decoding, material accounting, NPC task bridge, construction queue, GUI/commands, redstone verification and a tested release jar.
