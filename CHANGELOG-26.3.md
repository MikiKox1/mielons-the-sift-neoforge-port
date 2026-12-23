# Changelog — Minecraft 26.3 (NeoForge)

## 2.0.6

- Added Argentine Spanish translations.
- Weather in The Sift is now independent of the Overworld.
- Rifts now use 1:1 coordinates with the Overworld, remember their paired exits and find a safe place to arrive if an exit is missing. Return trips also work with unloaded chunks and passengers.
- Fixed Pitcher Pods and other plants becoming detached from their supporting blocks.
- Improved recovery of lost Siftite equipment and landmark saving and lookups.

[Release 2.0.6](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.6-mc26.3-neoforge)

## 2.0.5

- Optimized cave generation, vegetation, landmark and biome lookups using reusable buffers, early exits and section filtering. Existing terrain and legacy chunks are unchanged.
- Improved portal entrance detection and selection of saved emergency Rift anchors. Safe returns, frame matching, vehicle and passenger tickets, and shaders are unchanged.
- Updated Sculkflower growth on Sculk and Royal Sculk. Growth on Healthy Sculk is unchanged.
- Added the Monarch Spawn Egg to Creative and fixed Echo Golem arm pivots.
- Pigs no longer spawn naturally or during chunk generation in The Sift. Improved Ichorlogged block compatibility with Diagonal Blocks.
- Added Ukrainian, Hong Kong Chinese and Traditional Chinese (Taiwan), and updated Simplified Chinese and other translations.
- Updated Ichor Glass and Ichor Glass Pane motion tags for Minecraft 26.3.

[Release 2.0.5](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.5-mc26.3-neoforge)

## 2.0.3

- Fixed large black polygons and stretched magenta/cyan artifacts around the Monarch Echo with Iris. The glow uses Minecraft's translucent emissive pass with shaders; normal Monarch rendering, portals, clouds and other creatures are unchanged.
- Added the advancement “Make it for Bedrock please” for looking at naturally generated bedrock in The Sift. Player-placed blocks are tracked separately.
- Creative players can now hit an active Rift to close it and remove its exit. Main portal and return routes are unchanged.
- Dyeing a Nuzzle consumes one dye in Survival and none in Creative.
- Updated the Sifter Cap armor model for NeoForge. Item ID, trims and enchantment glint are unchanged.
- Improved Nester head rotation and added a yellow tooltip to the Rift item.
- Updated Russian and Korean, added Simplified Chinese by kulisaiji, and added English and Polish text for the new advancement and tooltip.

[Release 2.0.3](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.3-mc26.3-neoforge)

## 2.0.2

- Added smelting and blasting recipes for Siftslate ores, including recipe unlocks. Updated Siftslate Growth materials.
- Improved high-speed portal crossings, saved return positions and safe underground arrivals, including vehicles and passengers.
- Improved biome transitions, Abandoned Camp decorations, portal coral and vegetation while preserving version-specific structure formats.
- Reduced unnecessary chunk access with a bounded LRU cache and reusable terrain lookups. World layout is unchanged.
- Updated portal visuals, Nester attack animation, Blub variants, Monarch sounds and biome music.
- Kept the eight-layer sky working with Photon and Complementary, including depth-aware rendering and weather-dependent clouds.

[Release 2.0.2](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.2-mc26.3-neoforge)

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

[Release 2.0.1](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.1-mc26.3-neoforge)

## 1.1.2.1

- Fixed Singer rendering artifacts with Sodium 0.9.3-beta.1 and Iris 1.11.7; the issue was not present with Sodium 0.9.3-alpha.1.
- Fixed the Sift portal rendering.

[Release 1.1.2.1](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v1.1.2.1-mc26.3-neoforge)

## 1.1.2

- Contact with flowing Ichor, cauldrons and Ichor-containing blocks refreshes Regeneration I without replacing stronger effects.
- Dark Sniffer Sonic Sniff tracks targets by UUID once per wave. Fixed saved player motion.
- Fixed Ichor rain and snow rendering in their respective biomes.
- Reworked the six-layer sky with smooth RGBA gradients and interpolated texture coordinates.
- Removed prominent sky bands, rings and triangular artifacts with Complementary.
- Added Photon final-pass depth-masked sky rendering that preserves terrain, moonlight and clouds.
- Photon sky textures and GPU buffers are prepared before the render pass.
- Kept the original animated sky without shaders and retained portal, Rift, Singer lighting, Sonorous beams, Ichor buckets, Charoite and Easy Magic support from 1.1.1.

[Release 1.1.2](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v1.1.2-mc26.3-neoforge)

## 1.1.1

- Adapted block and entity registration, world generation, dimension access, networking, fluids and rendering to NeoForge.
- Kept the original `the_sift` ID, ten biomes, structures, creatures, items, Siftite and Charoite progression, Rifts, sounds and advancements.
- Ported Ichor flow, bucket collection, pickup and waterlogging, Ancient City portal activation and Rift returns.
- Added Singer lighting and Sonorous beam effects, plant responses to fluids, Echo Golem sounds and the Sift sky.
- Added optional Easy Magic 26.3.0 support for Charoite enchanting. Vanilla enchanting still works; LambDynamicLights is optional.
- Set the minimum NeoForge version to 26.3.0.64-beta with no upper bound.

[Release 1.1.1](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v1.1.1-neoforge.2-community.3-fix.1)

**Original mod:** Mielon (MIT). **Unofficial NeoForge port:** MikiKox1. See [README.md](README.md) for the current, version-specific dependencies and [SOURCE_PROVENANCE.md](SOURCE_PROVENANCE.md) for credits.
