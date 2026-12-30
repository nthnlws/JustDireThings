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
| `fabric-26.4.1` | Port complete | Builds, and passed an automated in-game client run plus `runServer` up to the EULA. |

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

### Behaviour differences and limits
- On a dedicated server, the client cannot resolve vanilla fuel times, so the fuel tooltip shows nothing there.
- Config type `SERVER` became `SYNCED`, so that config file has a new name.
- The animated rainbow sprite classes are excluded from compilation; polymorphic fluid uses a static sprite with a tint.
- `BaseMachineBE`'s old `onDataPacket` area-cache clear is not wired on Fabric.
- Not exercised in game: in-world ability highlights (x-ray, teleport marker, void shift), armor trims, machines actually running, saving and reloading, multiplayer.

## 5. Known Runtime / Feature Gaps to Revisit (Both Branches)

These were intentionally stubbed or deferred during the initial port and should be wired/tested in a real client:
1. **Curios slot charging** in `PocketGenerator.java` (no Curios on Fabric; optional Trinkets/Accessories compat can be added later).
2. **Screen-effect hook:** `RenderEvents.shouldSuppressBlockOverlay` still needs wiring. (World-render hooks are wired on 26.4.1, not on 26.1.2.)
3. **Custom key/mouse ability triggers:** `EventKeyInput.onKeyPress(int)` and `EventKeyInput.onMousePress(int)` need client keyboard/mouse input mixin hooks wired in.
4. **Polymorphic fluid rainbow sprite cycling:** `FluidModels` sets live tint color via `FluidModelHelper`; `RainbowFluidSpriteSource.loadTinted` currently calls the standard `loader.loadSprite(id, res)` instead of `RainbowFluidSpriteContents`.
5. **JEI client recipe sync:** `JEIRecipeSync.CLIENT_RECIPES` is declared cleanly, but needs Fabric recipe-sync wiring so custom Goo Spread / Fluid Drop recipes appear in JEI on a client connected to a server.
6. **Client fluid overlay (`IClientFluidTypeExtensions`)** and **custom `ItemDecorator` (`FluidbarDecorator`)** registration hooks need wiring if desired in-game.
7. **NeoForge-only item hooks** whose `@Override`s were dropped (`damageItem`, `shouldCauseReequipAnimation`, `shouldCauseBlockBreakReset`, `onEntityItemUpdate`, `isPrimaryItemFor`, `getBurnTime`, `onLeftClickEntity`, `canConnectRedstone`, `handleUpdateTag`/`onDataPacket`) should be hooked via Fabric APIs or small targeted mixins where behavior matters (e.g., powered tool energy-instead-of-durability, lava repair on dropped items, fuel canister burn time via `CookingFuel` / `FuelRegistryEvents`).
8. **Upstream `META-INF/neoforge.mods.toml` and `META-INF/accesstransformer.cfg`** can be deleted once everything is verified on Fabric (harmless at runtime).
9. **In-game client testing** has not been run on `fabric-26.1.2`. It likely has the same unregistered item-model types and NeoForge-only item models that were fixed on 26.4.1 (not checked).
10. **Manual play-testing** on 26.4.1 (abilities, machines running, keybinds).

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
