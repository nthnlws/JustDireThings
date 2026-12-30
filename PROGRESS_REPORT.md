# JustDireThings Fabric Port — Progress Report

**Date:** 2026-12-29  
**Upstream:** `https://github.com/Direwolf20-MC/JustDireThings` (MIT License, `Copyright (c) 2023 Direwolf20-MC`)  
**GitHub Fork:** `https://github.com/nthnlws/JustDireThings` *(`fabric-26.4.1` is pushed there)*  
**Environment:** Windows, Java `25.0.1` (Temurin), Gradle `9.9.0`, Fabric Loom `1.20.2`, Fabric Loader `0.20.1`

---

## 1. Upstream Fork & License Check

- Checked all 48 publicly accessible forks of `Direwolf20-MC/JustDireThings` (repo reports `forkCount: 50`; 2 are private/deleted/inaccessible). **No Fabric, Quilt, Architectury, or multiloader port exists** in forks, PRs, issues, Modrinth, or CurseForge.
- **MIT License:** `LICENSE.txt` is a standard MIT License (`Copyright (c) 2023 Direwolf20-MC`) with no other `LICENSE`/`COPYING`/`NOTICE` files in the repo. Publishing an unofficial Fabric port is permitted provided the original copyright and MIT permission notice are preserved (we kept `LICENSE.txt` intact and bundle it in the JAR as `LICENSE.txt_justdirethings`).

---

## 2. Git Branches

| Branch | Commit / State | Notes |
| --- | --- | --- |
| `main` | Upstream (`26.1.2` / NeoForge `26.1.2.21-beta`) | Unmodified upstream snapshot (`--depth=1`) |
| `fabric-26.1.2` | `bbb3b6f` (`Port JustDireThings 1.6.11 to Fabric 26.1.2`) | **Complete build + server smoke test passed.** Produces `justdirethings-1.6.11+26.1.2-fabric.jar` (3.6 MB) and sources JAR (2.0 MB). |
| `fabric-26.4.1` | Port complete | Builds, and passed automated in-game client runs and a dedicated-server run. |

> **Version note:** Minecraft **`26.4.2` does not exist yet** as of `2026-12-29` on Mojang (`piston-meta.mojang.com`) or Fabric (`meta.fabricmc.net`). The latest released 26.4.x version is **`26.4.1`** (`2026-12-17`).

---

## 3. What Works on `fabric-26.1.2`

- **Build:** `.\gradlew.bat build --no-daemon` passed (`compileJava`, `processResources`, `processIncludeJars`, `sourcesJar`, `jar`, `validateAccessWidener`, `check`).
  - Output JAR: `build\libs\justdirethings-1.6.11+26.1.2-fabric.jar` (bundles `teamreborn:energy:5.0.0` and `forgeconfigapiport-fabric:26.1.5` via JiJ, includes `fabric.mod.json`, `justdirethings.accesswidener`, `mixins.justdirethings.json`, and `LICENSE.txt_justdirethings`).
- **Runtime smoke test (`runServer`):** Loaded 47 mods cleanly with Fabric Loader `0.20.1`, applied all mixins (`AttachmentBlockEntityMixin`, `AttachmentEntityMixin`, `CollisionMixin`, `EntityMixin`, `FurnaceFuelRemainderMixin`), initialized all registries/capabilities/packets/configs without any mod errors, and stopped cleanly at the `eula.txt` prompt.
- **Note on `runServer` fix already included:** `DeferredHolder.get()` memoizes its instance and `JDTRegistration.init()` registers `FLUID_TYPES` → `FLUIDS` → `BLOCKS` → `FLUID_BLOCKS` so intrusive fluid holders are registered exactly once.

### Compat Layer Architecture (`src/main/java/com/direwolf20/justdirethings/compat/`)
- `transfer/` — Fabric-backed wrappers for NeoForge 26.1's Transfer API (`ResourceHandler`, `ItemResource`, `FluidResource`, `Transaction`, `TransactionContext`, `SnapshotJournal`, `ItemAccess`, `ItemStacksResourceHandler`, `FluidStacksResourceHandler`, `EnergyHandler`, `SimpleEnergyHandler`, `ItemAccessItemHandler`, `ItemAccessFluidHandler`, `ItemAccessEnergyHandler`, `PlayerInventoryWrapper`, `ResourceHandlerSlot`, `RangedResourceHandler`, `DelegatingResourceHandler`, `EmptyResourceHandler`, `ResourceHandlerUtil`, `ItemUtil`, `TransferPreconditions`).
- `capabilities/` — `Capabilities` bridges JDT blocks to Fabric `ItemStorage.SIDED`, `FluidStorage.SIDED` (converting `mB <-> droplets` at `81 droplets/mB`), and Team Reborn `EnergyStorage.SIDED`. `BlockCapabilityCache` wraps lookups.
- `attachments/` — `AttachmentType`, `AttachmentStore`, `IAttachmentHolder` (injected into `BlockEntity` and `Entity` via `loom:injected_interfaces` in `fabric.mod.json` and persisted via `AttachmentBlockEntityMixin` / `AttachmentEntityMixin` using `ValueInput`/`ValueOutput`).
- `registries/` — `DeferredRegister` & `DeferredHolder` (implements `Holder<R>` and registers directly into `BuiltInRegistries`).
- `fluids/` — `FluidType`, `FluidTypes`, `FluidStack`, `SimpleFluidContent`, `BaseFlowingFluid`.
- `network/` — `IPayloadContext`, `PacketDistributor`, `ClientPacketDistributor` wrapping Fabric Networking v1 (`ServerPlayNetworking`, `ClientPlayNetworking`, `PlayerLookup`).
- `common/` — `ItemAbility`, `ItemAbilities`, `SoundActions`, `Tags` (`c:` convention tags), `TicketController`, `BlockSnapshot`, `IMenuTypeExtension`, `MenuHelper`, `EventHooks`, `CommonHooks`, `TooltipHelper`, `ToolModifiedStateHelper`.
- `client/` — `ExtendedButton`, `ExtendedSlider`, `IItemDecorator`, `FluidTintSource`, `FluidTintSources`, `FluidModelHelper`, `VertexConsumerWrapper`, `RenderLevelStageEvent`.

---

## 4. `fabric-26.4.1` Status (updated 2026-12-29)

### Resolved Dependencies (`gradle.properties`)
- `minecraft_version=26.4.1` (`minecraft_version_range=>=26.4 <27`)
- `loom_version=1.20.2`
- `fabric_loader_version=0.20.1`
- `fabric_api_version=0.170.1+26.4.1`
- `team_reborn_energy_version=5.0.0`
- `forge_config_api_port_version=26.4.4` *(moved to `fuzs.forgeconfigapiport.fabric.api.v6.ConfigRegistry` and `fuzs.forgeconfigapiport.fabric.fml.config.ModConfig`)*
- `jei_mc_version=26.4.1`, `jei_version=32.5.0.18`
- `patchouli_version=26.1-94` *(no `26.4` Patchouli Fabric release exists on `maven.blamejared.com` yet; only used in `ConfigValueComponentProcessor.java` as `compileOnly`)*

### Already Completed on `fabric-26.4.1`
- Updated `gradle.properties` and `build.gradle` (also excluded `datagen/recipes/*Builder.java` since they are datagen-only).
- Updated `justdirethings.accesswidener` (removed stale `BufferBuilder.mode`, updated `SpriteContents$AnimationState.<init>` descriptor to `com.mojang.renderpearl.api.buffers.GpuBufferSlice`). **Passes `validateAccessWidener`.**
- Migrated 40 files to moved MC `26.4.1` packages:
  - `net.minecraft.client.renderer.RenderPipelines` → `net.minecraft.client.renderer.pipeline.RenderPipelines`
  - `com.mojang.blaze3d.pipeline.{BlendFunction,ColorTargetState,DepthStencilState}` → `com.mojang.renderpearl.api.pipeline.*`
  - `com.mojang.blaze3d.platform.CompareOp` → `com.mojang.renderpearl.api.pipeline.CompareOp`
  - `com.mojang.blaze3d.buffers.GpuBufferSlice` → `com.mojang.renderpearl.api.buffers.GpuBufferSlice`
  - `com.mojang.blaze3d.systems.RenderPass` → `com.mojang.renderpearl.api.commands.RenderPass`
  - `com.mojang.blaze3d.textures.*` → `com.mojang.renderpearl.api.textures.*`
  - `fuzs.forgeconfigapiport.fabric.api.v5.ConfigRegistry` → `v6.ConfigRegistry`
  - `net.neoforged.fml.config.ModConfig` → `fuzs.forgeconfigapiport.fabric.fml.config.ModConfig`
  - `SoundType` import → `net.minecraft.world.level.block.sounds.BlockSoundSets`
  - `GLFW.GLFW_KEY_*` → `InputConstants.KEY_*`

### Verified
- `.\gradlew.bat clean build` passes, including `validateAccessWidener`. Jar: `build\libs\justdirethings-1.6.11+26.4.1-fabric.jar`.
- `runServer` loads and stops at the EULA prompt (not accepted, so a dedicated server has never ticked a world).
- A temporary Fabric client gametest (removed afterwards) created a world, placed all 68 blocks, opened every block and item menu, showed all 186 items in the inventory, right-clicked each item, summoned the entities (except the time wand's, which crashes if `/summon`ed without a target block), and checked ore drops. No errors; screenshots looked correct.

### What changed beyond compile fixes
- Recipe advancements (392) and loot tables (54) converted to the 26.4 data format. Before this, no world could be created, and loot conditions were ignored.
- Custom item-model property/tint/renderer types and the rainbow sprite source are now registered (`ClientSetup.registerItemModelTypes`).
- NeoForge-only item models replaced with vanilla ones (armor trims, buckets, fluid canister), with a new bucket fluid mask texture.
- World highlights are now wired through Fabric's `LevelRenderEvents.COLLECT_SUBMITS`.
- Fuel values use the `COOKING_FUEL` component; the 12 separate flowing-fluid registrations are gone (26.4 merges source and flowing).

### Fixed after the port (2026-12-29)
Checked with temporary client gametests and a temporary dedicated-server test (all removed afterwards).

- Powered tools and armor pay durability damage with energy; Mending is no longer offered to them as a primary enchantment.
- Custom key and mouse ability bindings fire and spend energy on the server.
- Blazegold lava repair works on dropped items.
- Redstone wire connects to machines and sensors.
- Fluid bars show on fluid-holding items.
- The animated rainbow sprite is ported; the mod's fluids have the underwater overlay again.
- Phasing hides the in-block screen overlay.
- **Crash fixed:** the night-vision lightmap mixin targeted a method that no longer exists, so turning on phase (and likely the night-vision helmet) crashed the game. Mixins now use `defaultRequire: 1`, so a missing target fails at launch instead of silently.
- Goo Spread and Fluid Drop recipes and fuel burn times are sent to clients of a dedicated server.
- Block entity updates: the machine area cache is cleared and the paradox ambient sound stops on new data.
- Left-click with a polymorphic wand, re-equip animation and block-break reset hooks are mapped to Fabric.

### Behaviour differences and limits
- Config type `SERVER` became `SYNCED`, so that config file has a new name.
- Curios slot charging in `PocketGenerator` is omitted (no Curios on Fabric; Trinkets/Accessories support would be a new feature).
- JEI 32.5.0.18 was run in a client joined to a dedicated server: all mod categories, ability/paxel smithing recipes and hidden `_nbtclear` recipes work. That run also checked config and recipe sync, a generator, an ability key binding and the portal gun. Two simultaneous players have not been tested.
- A test client running a dedicated server inside its own process crashes that server with "Cannot get config value before config is loaded" when it disconnects, because both share one config tracker. A separate dedicated server did not show this.
- Not exercised in game: x-ray and void-shift visuals, teleport marker, armor trims, attack/enchanting-table interaction by hand, saving and reloading, two or more players.
- Upstream block models `experienceholder`, `energytransmitter` and `itemcollector` have untextured (`#missing`) faces, which log warnings.

---

## 5. Remaining Work

1. **Manual play-testing** on 26.4.1.
2. **Upstream `META-INF/neoforge.mods.toml` and `META-INF/accesstransformer.cfg`** can be deleted once everything is verified (harmless at runtime).
3. **`fabric-26.1.2`** has none of the fixes above and was not tested in a client.

---

## 6. Quick Resume Commands

```powershell
# From the repository root

# Check the working 26.1.2 branch
git checkout fabric-26.1.2
.\gradlew.bat build --no-daemon

# Build and play 26.4.1
git checkout fabric-26.4.1
.\gradlew.bat build --no-daemon
.\gradlew.bat runClient --no-daemon
```
