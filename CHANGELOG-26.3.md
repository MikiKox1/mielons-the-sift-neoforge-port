# Changelog — Minecraft 26.3 (NeoForge)

## 2.0.6

- Added Argentine Spanish translations.
- Weather in The Sift is now independent of the Overworld.
- Rifts now use 1:1 coordinates with the Overworld, remember their paired exits and find a safe place to arrive if an exit is missing. Return trips also work with unloaded chunks and passengers.
- Fixed Pitcher Pods and other plants becoming detached from their supporting blocks.
- Improved recovery of lost Siftite equipment and landmark saving and lookups.

[Release 2.0.6](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.6-mc26.3-neoforge)

## 2.0.5

- **World generation:** Optimized cave geology, vegetation, landmark and biome lookups using reusable buffers, early exits and section filtering. Existing terrain and legacy-chunk protection are unchanged.
- **Portals and Rifts:** Improved entrance detection and selection of saved emergency Rift anchors. Safe underground returns, portal frame matching, vehicle and passenger tickets, and shader rendering are unchanged.
- **Sculkflower growth:** Updated Sculkflower growth calculations on Sculk and Royal Sculk. Growth on Healthy Sculk is unchanged.
- **Monarch and Echo Golem:** Added the Monarch Spawn Egg to the Creative inventory and corrected the Echo Golem's arm pivots.
- **Creature spawning and compatibility:** Pigs no longer spawn naturally or during chunk generation in The Sift. Improved Ichorlogged block compatibility with Diagonal Blocks.
- **Localization:** Added Ukrainian, Hong Kong Chinese and Traditional Chinese (Taiwan). Updated Simplified Chinese and other existing translations. Original contributor credits are unchanged.
- **Ichor glass:** Updated Ichor Glass and Ichor Glass Pane motion-tag entries for Minecraft 26.3.

[Release 2.0.5](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.5-mc26.3-neoforge)

## 2.0.3

- **Monarch Echo shaders:** Fixed large black polygons and stretched magenta and cyan artifacts with Iris shader packs. The Echo glow now uses Minecraft's translucent emissive rendering pass when shaders are active. The normal Monarch, rendering without shaders, portals, clouds and other creatures are unchanged.
- **New advancement:** Earn “Make it for Bedrock please” by looking at naturally generated bedrock in The Sift. Player-placed blocks are tracked separately.
- **Creative Rifts:** Players in Creative mode can hit an active Rift to close it and remove its exit. Main portal and Rift return routes are unchanged.
- **Nuzzle dyeing:** Dyeing a Nuzzle consumes one dye in Survival and none in Creative.
- **Sifter Cap:** Updated the helmet model using NeoForge's armor model extension. The item ID, armor trims and enchantment glint are unchanged.
- **Nester and Rift item:** Improved Nester head rotation relative to its body and added a yellow tooltip to the Rift item.
- **Localization:** Updated Russian and Korean, added Simplified Chinese by kulisaiji, and added English and Polish text for the new advancement and tooltip.

[Release 2.0.3](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.3-mc26.3-neoforge)

## 2.0.2

- **Siftslate crafting:** Added smelting and blasting recipes for Siftslate ores and their recipe unlocks. Updated Siftslate Growth materials.
- **Portal and Rift travel:** Improved portal crossing at high speeds, saved return positions and safe underground arrivals, including travel with vehicles and passengers.
- **World generation:** Improved biome transitions, Abandoned Camp decorations, portal coral and the surrounding vegetation while preserving Minecraft-specific structure formats.
- **Chunk generation:** Reduced unnecessary chunk access using a bounded primitive-key LRU cache and reusable terrain lookups. The world layout is unchanged.
- **Visuals and sound:** Updated portal visuals, the Nester attack animation, Blub variants, Monarch sounds and biome music.
- **Shaders:** The eight-layer FLOW/ENDURE/THRIVE sky still works with Photon and Complementary, including depth-aware rendering and cloud visibility based on the weather and rendering mode.

[Release 2.0.2](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.2-mc26.3-neoforge)

## 2.0.1

- **World and biomes:** Expanded The Sift to **11 biomes**, including Coral Meadow, Coral Forest, Organic Desert, Corrupted Sift and three underground cave biomes, with reworked caves, Ichor terraces, canyons and giant rib fossils.
- **Tides and sky:** Added the **FLOW, ENDURE and THRIVE** phases with an animated eight-layer sky, changing weather and sleeping during Endure Tide or thunderstorms.
- **Exploration:** Added **Abandoned Camps, Ichor Domes, Soulshale Shelters, Soulshale Towers**, biome-specific Abandoned Portals and the underground **Sculkers' Lair**, plus four exploration maps.
- **The Monarch:** Added the Monarch boss and its summoning ritual, Royal Sculk, Monarch Membrane and the Monarch Upgrade Smithing Template. Upgrade Elytra into **Monarch Elytra** to gain altitude while gliding.
- **Sifters:** Added **Seedling, Nester and Pollinator**, each with its own attacks, along with **Sifter Hide** and a **Sifter Cap** that prevents unprovoked Sifter attacks.
- **Creatures:** Added Stalkers, Scavengers, breedable **Slabbers and Nuzzles**, dyeable and shearable Nuzzle wool, and new creature sounds.
- **Blubs and Echo Golems:** Added Blub variants, **Blubby Berries**, stackable Blub towers and player-built Echo Golems made from Polished Soulshale and a Carved Pumpkin.
- **Ichor and enchantments:** Reworked Ichor to damage unprotected players. **Soul Absorption I** prevents damage; **Soul Absorption II** grants Regeneration. Ichor Bottles and Ichor Snowballs also interact with the enchantment.
- **Blocks and equipment:** Added the Soulshale block family and ores, the full **Ash Willow** wood set, coral and sculk vegetation, Charoite/Siftite storage blocks and **Siftite Beacon** support.
- **Progression and atmosphere:** Added **16 advancements**, a 3×3 Monarch painting, ten ambient tracks by **Lealeanz**, updated loot and Singer bartering, and Polish, Russian and Brazilian Portuguese localization.
- **Ancient City portal:** Updated portal visuals and feedback for wrong notes. Improved overlapping melody attempts and stopped portal checks from accessing unloaded chunks.
- **Rifts and upstream fixes:** Added the **the_sift:spawn_rifts** gamerule (enabled by default) to control natural Rift spawning. Fixed Ichorlogged initialization and an Ichor Dome structure palette.
- **NeoForge portal travel:** Ancient City portals and paired Rifts keep separate return routes, with safer underground arrival locations.
- **World and data compatibility:** Adapted the full Sculkers' Lair, biomes, loot, advancements, entities and item behavior to Minecraft and NeoForge.
- **Visual compatibility:** The eight-layer Sift sky, Sonorous beams, portals and Ichor weather work without shaders and with **Photon / Complementary** through Iris/Sodium.
- **Optional integrations:** Charoite enchanting and rerolls with compatible versions of **Easy Magic + Puzzles Lib**, plus support for LambDynamicLights and compatible shader mods.

[Release 2.0.1](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.1-mc26.3-neoforge)

## 1.1.2.1

- Fixed Singer rendering artifacts with Sodium 0.9.3-beta.1 and Iris 1.11.7; the issue was not present with Sodium 0.9.3-alpha.1.
- Fixed the Sift portal rendering.

[Release 1.1.2.1](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v1.1.2.1-mc26.3-neoforge)

## 1.1.2

- **Ichor Regeneration I** now detects contact with flowing Ichor, cauldrons and Ichor-containing blocks. It refreshes the effect without replacing stronger effects from other sources.
- Updated **Dark Sniffer Sonic Sniff** to track targets by UUID for each wave and fixed saved player motion.
- Fixed Ichor rain and snow rendering in their respective biomes.
- Reworked the **six-layer Sift sky** using smooth RGBA gradient textures and interpolated texture coordinates.
- Improved **Complementary Shaders** rendering by removing prominent sky bands, rings and triangular facets.
- Added **Photon Shaders** final-pass depth-masked sky composition that preserves terrain, moonlight and clouds.
- With **Photon**, sky textures and GPU buffers are prepared before the rendering pass.
- The original animated sky also renders without shaders.
- Preserved portal/Rift, Singer lighting, Sonorous beams, Ichor buckets, Charoite and optional Easy Magic integration from Port 1.1.1.

[Release 1.1.2](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v1.1.2-mc26.3-neoforge)

## 1.1.1

- Adapted block and entity registration, world generation, dimension access, networking, fluid behavior and client rendering to NeoForge.
- Preserved the original `the_sift` ID, 10 biomes, world structures, creatures, items, Siftite and Charoite progression, Rifts, sounds and advancements.
- **Ichor:** Fluid flow, bucket collection, pickup and waterlogging interactions.
- **Ancient City portals and Rifts:** Portal activation and return travel.
- **Singer and Sonorous beams:** Dynamic lighting and beam effects.
- **Vegetation and sounds:** Sift plants respond to fluid contact; Echo Golem sounds and the Sift sky are included.
- Added optional **Easy Magic 26.3.0** support for Charoite enchanting. Vanilla enchanting still works, and LambDynamicLights remains optional.
- Set the minimum NeoForge loader to **26.3.0.64-beta**, with no upper loader bound.

[Release 1.1.1](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v1.1.1-neoforge.2-community.3-fix.1)

**Original mod:** Mielon (MIT). **Unofficial NeoForge port:** MikiKox1. See [README.md](README.md) for the current, version-specific dependencies and [SOURCE_PROVENANCE.md](SOURCE_PROVENANCE.md) for credits.
