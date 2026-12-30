# Changelog — Minecraft 26.2 (NeoForge)

## 2.0.8

- Ichor and lava now form obsidian when the lava is a source block, and Soulshale when it is flowing.
- Updated the noise pattern in Rift and portal shaders and fixed the timing of the Rift loading animation.
- Fixed overlapping sky effects with Euphoria Patches.
- Moved willow foliage tinting to NeoForge's native block tint API.
- Fixed Ancient City center replacement to respect custom datapack overrides.
- Updated Argentine Spanish and Ukrainian translations.

[Release 2.0.8](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.8-mc26.2-neoforge)

## 2.0.6

- Added Argentine Spanish translations.
- Weather in The Sift is now independent of the Overworld.
- Rifts now use 1:1 coordinates with the Overworld, remember their paired exits and find a safe place to arrive if an exit is missing. Return trips also work with unloaded chunks and passengers.
- Fixed Pitcher Pods and other plants becoming detached from their supporting blocks.
- Improved recovery of lost Siftite equipment and landmark saving and lookups.

[Release 2.0.6](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.6-mc26.2-neoforge)

## 2.0.5

- Optimized cave generation, vegetation, landmark and biome lookups using reusable buffers, early exits and section filtering.
- Improved portal entrance detection and selection of saved emergency Rift anchors.
- Updated Sculkflower growth on Sculk and Royal Sculk.
- Added the Monarch Spawn Egg to Creative and fixed Echo Golem arm pivots.
- Pigs no longer spawn naturally or during chunk generation in The Sift. Improved Ichorlogged block compatibility with Diagonal Blocks.
- Added Ukrainian, Hong Kong Chinese and Traditional Chinese (Taiwan), and updated Simplified Chinese and other translations.

[Release 2.0.5](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.5-mc26.2-neoforge)

## 2.0.3

- Added the advancement “Make it for Bedrock please” for looking at naturally generated bedrock in The Sift. Player-placed blocks are tracked separately.
- Creative players can now hit an active Rift to close it and remove its exit.
- Dyeing a Nuzzle consumes one dye in Survival and none in Creative.
- Updated the Sifter Cap armor model for NeoForge.
- Improved Nester head rotation and added a yellow tooltip to the Rift item.
- Updated Russian and Korean, added Simplified Chinese by kulisaiji, and added English and Polish text for the new advancement and tooltip.

[Release 2.0.3](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.3-mc26.2-neoforge)

## 2.0.2

- Added smelting and blasting recipes for Siftslate ores, including recipe unlocks. Updated Siftslate Growth materials.
- Improved high-speed portal crossings, saved return positions and safe underground arrivals, including vehicles and passengers.
- Improved biome transitions, Abandoned Camp decorations, portal coral and vegetation.
- Reduced unnecessary chunk access with a bounded LRU cache and reusable terrain lookups.
- Updated portal visuals, Nester attack animation, Blub variants, Monarch sounds and biome music.
- Updated eight-layer sky rendering for Photon and Complementary, including depth-aware rendering and weather-dependent clouds.

[Release 2.0.2](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.2-mc26.2-neoforge)

## 2.0.1

- Reworked The Sift's world generation with 11 biomes, including Coral Meadow, Coral Forest, Organic Desert, Corrupted Sift and three underground biomes. Added cave entrances, Ichor terraces, canyons and giant rib fossils.
- Added Flow, Endure and Thrive tides, an animated eight-layer sky and changing weather. Players can sleep during Endure Tide or thunderstorms.
- Added Abandoned Camps, Ichor Domes, Soulshale Shelters and Towers, biome-specific Abandoned Portals, Sculkers' Lair and four exploration maps.
- Added the Monarch boss and its summoning ritual, Royal Sculk, Monarch Membrane and the Monarch Upgrade Smithing Template. Monarch Elytra can gain altitude while gliding.
- Added Seedling, Nester and Pollinator Sifters with different attacks, Sifter Hide and a Sifter Cap that prevents unprovoked Sifter attacks.
- Added Stalkers, Scavengers, breedable Slabbers and Nuzzles, dyeable and shearable Nuzzle wool, and new creature sounds.
- Added Blub variants, Blubby Berries, Blub towers and player-built Echo Golems made from Polished Soulshale and a Carved Pumpkin.
- Ichor now damages unprotected players. Soul Absorption I prevents damage; level II grants Regeneration. The enchantment also affects Ichor Bottles and Snowballs.
- Added Soulshale blocks and ores, Ash Willow wood, coral and sculk vegetation, Charoite and Siftite storage blocks, and Siftite Beacon support.
- Added 16 advancements, the 3×3 Monarch painting, ten ambient tracks by Lealeanz, updated loot and Singer bartering, and Polish, Russian and Brazilian Portuguese translations.
- Updated Ancient City portal visuals and wrong-note feedback. Improved overlapping melodies and stopped portal checks from accessing unloaded chunks.
- Added the `the_sift:spawn_rifts` gamerule, enabled by default. Fixed Ichorlogged initialization and an Ichor Dome structure palette.
- Ancient City portals and paired Rifts keep separate return routes and use safer underground arrivals.
- Adapted Sculkers' Lair, biomes, loot, advancements, entities and item behavior to NeoForge.
- The animated sky, Sonorous beams, portals and Ichor weather work with and without Photon or Complementary through Iris/Sodium.
- Added optional Charoite enchanting and rerolls through Easy Magic and Puzzles Lib, and support for LambDynamicLights and compatible shader mods.

[Release 2.0.1](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.1-mc26.2-neoforge)

## 1.1.2.1

- Fixed the Sift portal rendering.

[Release 1.1.2.1](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v1.1.2.1-mc26.2-neoforge)

## 1.1.2

- Ported the original 26.2 dimension, biomes, world generation, features, carvers, structures, entities, fluids, networking, menus and registries to NeoForge.
- Kept the original `the_sift` content and ID, advancements, blocks, mobs, structures and loot.
- Adapted portal, Rift, Sonorous beam, Singer and sky rendering to the 26.2 graphics APIs.
- Ichor grants Regeneration I on contact with flowing Ichor, Ichor-containing blocks and cauldrons.
- Dark Sniffer Sonic Sniff affects each target once per wave. Player motion is saved when leaving and rejoining.
- Ichor rain and snow appear in their respective biomes, including Ichor-Snowy Peaks.
- Kept Ancient City portals, Rift returns, Charoite enchanting and anvil restrictions. Adapted willow growth, bonemeal, stripping and composting.
- The animated six-layer sky uses smooth RGBA gradients and interpolated UVs, including Complementary support.
- Photon depth-masked sky rendering runs after Iris's final pass and keeps the sky behind terrain.
- Added optional Easy Magic 26.2.0 support.

[Release 1.1.2](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v1.1.2-mc26.2-neoforge)

**Original mod:** Mielon (MIT). **Unofficial NeoForge port:** MikiKox1. See [README.md](README.md) for the current, version-specific dependencies and [SOURCE_PROVENANCE.md](SOURCE_PROVENANCE.md) for credits.
