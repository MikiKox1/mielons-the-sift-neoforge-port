# Mielon's The Sift — NeoForge Port

Unofficial NeoForge port of [Mielon's The Sift](https://modrinth.com/mod/mielons-the-sift), maintained by MikiKox1. Explore a dimension of Ichor, ancient ruins and strange creatures. The current port is based on version 2.0.5 and uses the original `the_sift` mod ID.

## Downloads

| Minecraft | NeoForge minimum | GeckoLib minimum (5.x) | Easy Magic (optional) | Release | Source |
| --- | --- | --- | --- | --- | --- |
| 26.1.2 | 26.1.2.100 | 5.5.2 | 26.1.0 | [2.0.5](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.5-mc26.1.2-neoforge) | [Source](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/tree/minecraft/26.1.2) · [Changelog](CHANGELOG-26.1.2.md) |
| 26.2 | 26.2.0.90 | 5.5.6 | 26.2.0 | [2.0.5](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.5-mc26.2-neoforge) | [Source](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/tree/minecraft/26.2) · [Changelog](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/blob/main/CHANGELOG-26.2.md) |
| 26.3 | 26.3.0.64-beta | 5.5.7 | 26.3.1 | [2.0.5](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.5-mc26.3-neoforge) | [Source](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/tree/minecraft/26.3) · [Changelog](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/blob/main/CHANGELOG-26.3.md) |

Requires Java 25, NeoForge and GeckoLib for your Minecraft version. Use only one version of The Sift at a time; don't install the original Fabric build alongside this port. Back up your world before upgrading from 1.x.

## The Sift

- 11 biomes, including underground caves, Coral Meadow, Coral Forest, Organic Desert and Corrupted Sift.
- Three tides (FLOW, ENDURE and THRIVE), an animated sky and changing weather. Sleep during Endure Tide or thunderstorms.
- Abandoned Camps, Ichor Domes, Soulshale Shelters and Towers, Abandoned Portals and the Sculkers' Lair.
- The Monarch boss, Royal Sculk, a Monarch Upgrade Smithing Template and Monarch Elytra.
- Singers, Echo Golems, Dark Sniffers, Stalkers, Scavengers, three types of Sifter, Blubs, Slabbers and Nuzzles.
- Soulshale, Ash Willow wood, coral and sculk vegetation, Siftite and Charoite equipment and blocks.
- New advancements, paintings, music and loot.

### Getting there

1. Play a Goat Horn in the center of an Ancient City to awaken a Singer and eight Sonorous Deepslate blocks.
2. Place a Note Block on each awakened block and tune it by right-clicking.
3. Left-click the Note Blocks in sequence: **0 → 2 → 6 → 5 → 4 → 1 → 3 → 7**.

The correct melody opens the Reinforced Deepslate portal. The Sift uses 1:1 Overworld coordinates. Rifts stay open for five minutes and transport players, mobs, vehicles, items and projectiles. Ancient City portals and paired Rifts retain their own return routes.

### Progression

- Ichor damages unprotected players. Soul Absorption I prevents damage; level II grants Regeneration.
- Siftite upgrades Netherite equipment at a Smithing Table. Mini Rifts can return lost Siftite equipment after death. Siftite blocks and ingots also work with Beacons.
- Charoite boosts eligible enchantments beyond normal levels for additional XP.
- Craft a Sifter Cap to avoid unprovoked Sifter attacks. Blubs eat Blubby Berries; Nuzzles can be dyed and sheared.
- Find the Monarch Upgrade Smithing Template in the Sculkers' Lair. Complete the Monarch totem with a Sculkflower and use the boss's membrane to upgrade Elytra. Press jump while gliding to gain altitude.

## Optional integrations

- **Iris / Sodium** — Photon v1.4 and Complementary Unbound/Reimagined r5.9.3 shader integration. The port also renders normally without shaders.
- **Easy Magic + Puzzles Lib** — Charoite enchanting and Easy Magic's reroll behavior.
- **LambDynamicLights** — dynamic lighting.

Use versions compatible with your Minecraft and NeoForge installation. These mods are not bundled.

## Building

Check out the branch for your Minecraft version and run `./gradlew build` (Java 25). The JARs are generated in `build/libs/`.

## Credits

- Mielon — original mod.
- MikiKox1 — unofficial NeoForge port.

[Original mod on Modrinth](https://modrinth.com/mod/mielons-the-sift) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/mielons-the-sift) · [Earlier source snapshot](https://github.com/Arta48/Mielons-The-Sift)

[Source and contributor credits](SOURCE_PROVENANCE.md) · [MIT License](LICENSE)
