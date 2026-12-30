# Just Dire Things (Unofficial Fabric Port)

An unofficial Fabric port of [Just Dire Things](https://github.com/Direwolf20-MC/JustDireThings) by Direwolf20, for Minecraft 26.4.1. It is not made or supported by Direwolf20, so please report problems with this port [here](https://github.com/nthnlws/JustDireThings/issues), not to the original author.

## Download

- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/just-dire-things-unofficial-fabric-port)
- [Modrinth](https://modrinth.com/mod/just-dire-things-unofficial-fabric-port)

Both listings are new and may not be visible until their moderators approve them.

## What's in it

- **Goo and resources:** goo blocks that spread onto ordinary materials and turn them into Ferricore, Blazegold, Celestigem and Eclipse Alloy, plus tiers of better fuel
- **Tools and armor:** abilities such as ore scanning that you install as upgrades and bind to keys or mouse buttons
- **Machines:** block breakers and placers, clickers, sensors, droppers, collectors, swappers, generators and energy transmitters
- **Gadgets:** portal guns, the time wand, the paradox machine and more
- **JEI support:** goo spreading, fluid drop, ore and smithing upgrade recipes

## Requirements

- Minecraft 26.4.1
- Java 25
- [Fabric Loader](https://fabricmc.net/use/) 0.20.1 or newer
- [Fabric API](https://modrinth.com/mod/fabric-api)
- [JEI](https://modrinth.com/mod/jei) (optional)

Team Reborn Energy and Forge Config API Port are bundled in the jar.

## Installing

Install Fabric Loader, then put Fabric API and this mod's jar in your `mods` folder. On multiplayer, both the server and each client need the mod.

## Differences and known limits

- The Pocket Generator cannot charge Curios slots
- Long-running worlds have had little testing, so back up your world first

## Building

With JDK 25 installed:

```
./gradlew build
```

The jar is written to `build/libs/`.

## Credits and license

The original mod, its design and its art are by [Direwolf20](https://github.com/Direwolf20-MC) and contributors. Released under the [MIT License](LICENSE.txt), Copyright (c) 2023 Direwolf20-MC.
