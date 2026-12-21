# Mielon's The Sift 2.0.6 — NeoForge (Unofficial Port)

Explore The Sift, a dimension of Ichor, ancient ruins and strange creatures. The port uses the original `the_sift` mod ID.

**Original creator:** [Mielon](https://modrinth.com/mod/mielons-the-sift) · **Unofficial NeoForge port:** MikiKox1 · **License:** [MIT](LICENSE)

## Downloads and requirements

| Minecraft | Version | Minimum NeoForge | Java | Minimum GeckoLib | Links |
| --- | --- | --- | --- | --- | --- |
| **26.1.2** | **2.0.6** | 26.1.2.100 | 25 | 5.5.2 | [Source](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/tree/minecraft/26.1.2) · [Release](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.6-mc26.1.2-neoforge) |
| **26.2** | **2.0.6** | 26.2.0.90 | 25 | 5.5.6 | [Source](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/tree/minecraft/26.2) · [Release](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.6-mc26.2-neoforge) |
| **26.3** | **2.0.6** | 26.3.0.64-beta | 25 | 5.5.7 | [Source](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/tree/minecraft/26.3) · [Release](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.6-mc26.3-neoforge) |
| **26.4.1** | **2.0.6** | 26.4.1.0-beta | 25 | 5.6 | [Source](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/tree/minecraft/26.4.1) · [Release](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.6-mc26.4.1-neoforge) |

MC 26.4.1 requires a compatible NeoForge beta loader. Install GeckoLib 5.x for your exact Minecraft and NeoForge version. Do not combine this port with the original Fabric mod. Back up your world before upgrading from 1.x.

## Content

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

## Compatibility

Optional integrations:

- **Iris / Sodium** — Photon v1.4 and Complementary Unbound/Reimagined r5.10.1 shader integration. The port also renders normally without shaders.
- **Easy Magic + Puzzles Lib** — Charoite enchanting and Easy Magic's reroll behavior. Use Easy Magic 26.1.0 (MC 26.1.2), 26.2.0 (MC 26.2), 26.3.1 (MC 26.3) or 26.4.1 (MC 26.4.1).
- **LambDynamicLights** — dynamic lighting.

Optional mods are not bundled. Use versions compatible with your Minecraft and NeoForge installation.

## Changelogs

[26.1.2](CHANGELOG-26.1.2.md) · [26.2](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/blob/main/CHANGELOG-26.2.md) · [26.3](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/blob/main/CHANGELOG-26.3.md) · [26.4.1](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/blob/main/CHANGELOG-26.4.1.md)

## Build from source

This branch targets Minecraft **26.1.2**. Use **Java 25** and run:

```sh
./gradlew build
```

On Windows use `gradlew.bat build`. The output is in `build/libs/`.

## Credits

Mielon created the original mod and assets. The unofficial NeoForge port is maintained by MikiKox1.

Original mod: [CurseForge](https://www.curseforge.com/minecraft/mc-mods/mielons-the-sift) · [Modrinth](https://modrinth.com/mod/mielons-the-sift) · [Earlier source snapshot](https://github.com/Arta48/Mielons-The-Sift).

Rafacraft contributed Argentine Spanish localization. See [LICENSE](LICENSE) and [SOURCE_PROVENANCE.md](SOURCE_PROVENANCE.md) for contributor credits.
