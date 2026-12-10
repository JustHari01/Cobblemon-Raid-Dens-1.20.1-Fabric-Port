# Cobblemon Raid Dens (Unofficial 1.20.1 Fabric Port)

An unofficial Fabric 1.20.1 port of **Cobblemon Raid Dens** by NecroSo1. This is a community-maintained port and is not affiliated with or endorsed by the upstream author.

- Upstream Modrinth project: https://modrinth.com/mod/cobblemonraiddens
- Upstream CurseForge project: https://www.curseforge.com/minecraft/mc-mods/cobblemonraiddens
- Upstream source: https://github.com/necro50n3/cobblemon-raiddens
- Port source: https://github.com/JustHari01/Cobblemon-Raid-Dens-1.20.1-Fabric-Port
- Port base commit: a25b732c43506528ee9aa9dc3915f73184577e55

The upstream project currently targets newer Minecraft releases. This port targets Minecraft 1.20.1 Fabric only.

## Compatibility

- Minecraft 1.20.1
- Fabric Loader 0.17.3+
- Fabric API 0.92.12+
- Cobblemon 1.5.2+
- GeckoLib 4.7.4+

CobbleDollars 1.5.2 is optional. The 1.20.1 API integration compiles and the mod loads alongside CobbleDollars; the raid-win currency payout still needs an in-world test. Other optional integrations retained from upstream have not been verified on 1.20.1. Add-ons targeting only 1.21.1 are not claimed to work with this port.

## Features

The port keeps the core raid-dens gameplay: generated raid crystals across all seven tiers, hosted and joinable raids in a separate battle dimension, shared boss health, raid rewards, configuration, and datapack support for custom bosses and den behavior.

The upstream optional integration with Cobblemon Size Variations is not included. Its published companion builds target Minecraft 1.21.1, so they cannot be used with this 1.20.1 port.

## Build and test status

Build with:

    ./gradlew :fabric:build

The Fabric 1.20.1 build and source-JAR task pass. A local client loaded the port with Cobblemon 1.5.2 and CobbleDollars 1.5.2, and completed mod initialization and asset loading. A full in-world raid and reward test has not yet been completed, so this port should be treated as beta until that test passes.

## License and attribution

The upstream project code is licensed under MIT; its `LICENSE` is retained with the original notice. The bundled Cobblemon Showdown resources retain their MPL-2.0 notice; see `LICENSE-MPL-2.0` and `THIRD_PARTY_NOTICES.md`. Release JARs include these license texts and third-party notices under `META-INF/licenses/`. Upstream authorship and links above refer to the original project, not this port.

AI disclosure: AI assistance was used for the 1.20.1 port, compatibility work, and release documentation.
