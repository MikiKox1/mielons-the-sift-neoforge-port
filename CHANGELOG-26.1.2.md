# Changelog — Minecraft 26.1.2 (NeoForge)

## 2.0.6

- Added Argentine Spanish, translated by Rafacraft.
- Weather in The Sift is now independent of the Overworld.
- Rifts use matching 1:1 coordinates, remember their paired exits and choose safe arrival positions when an exit is missing. Return trips also handle unloaded chunks and passengers.
- Updated Pitcher Pod and other vegetation placement to keep plants attached to their supporting blocks.
- Improved recovery of lost Siftite equipment and how landmarks are saved and found.

[Release 2.0.6](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.6-mc26.1.2-neoforge)

## 2.0.5

- **World generation:** Optimized cave geology, vegetation, landmark and biome lookups with reusable buffers, early exits and section filtering, preserving existing terrain data and the port's protected legacy-chunk behavior.
- **Portals and Rifts:** Improved detecting the actual entrance and choosing a recorded emergency Rift anchor, retaining safe underground portal returns, matching portal frames, vehicle/passenger tickets and existing shader-aware rendering.
- **Sculkflower growth:** Updated crop growth calculations for Sculkflower on ordinary Sculk and Royal Sculk, while preserving earlier Healthy Sculk behavior.
- **Monarch and Echo Golem:** Added the Monarch Spawn Egg to the Creative inventory and corrected the Echo Golem's arm pivots.
- **Creature spawning and compatibility:** Prevented natural/chunk-generation pig spawns inside The Sift and improved Ichorlogged compatibility with the optional Diagonal Blocks mod.
- **Localization:** Added Ukrainian, Hong Kong Chinese and Traditional Chinese (Taiwan), refreshed Simplified Chinese and existing translations, and preserved the original contributor credits.

[Release 2.0.5](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.5-mc26.1.2-neoforge)

## 2.0.3

- **New advancement:** Earn “Make it for Bedrock please” by looking at naturally generated bedrock in The Sift; an additional persistent record distinguishes blocks placed by players.
- **Creative Rifts:** Creative players can strike an active Rift to close it, immediately removing the offered exit while preserving main-portal and Rift return routing.
- **Nuzzle dyeing:** Explicitly handles valid dye interactions, including one-item consumption in Survival and no consumption in Creative.
- **Sifter Cap:** Updated native helmet geometry through NeoForge's supported armor-model extension, preserving the item ID and the standard armor trim and enchantment-glint pipeline.
- **Nester and Rift item:** More stable head rotation relative to the body; a descriptive yellow tooltip for the Rift item.
- **Localization:** Revised Russian and Korean strings, added Simplified Chinese by kulisaiji, and supplied the new English/Polish advancement and tooltip text.

[Release 2.0.3](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.3-mc26.1.2-neoforge)

## 2.0.2

- **Siftslate crafting:** Added smelting and blasting recipes for Siftslate ores, matching recipe discoveries and updated Siftslate Growth materials.
- **Portal and Rift travel:** Improved high-speed portal crossing, remembered Overworld/Sift return positions and safe underground arrivals, including passenger and vehicle travel.
- **World generation:** Improved biome transitions, Abandoned Camp decorations, portal coral and the surrounding vegetation while preserving Minecraft-specific structure formats.
- **Chunk-generation efficiency:** Reduced unnecessary chunk access with bounded primitive-key LRU storage and reusable terrain lookups, without changing the intended world layout.
- **Visuals, creatures and sound:** Updated native portal presentation, Nester attack animation, Blub variants, Monarch audio and biome music behavior.
- **Shader compatibility:** Maintained the eight-layer FLOW/ENDURE/THRIVE sky with Photon and Complementary, including depth-aware composition and cloud visibility appropriate to weather and rendering mode.

[Release 2.0.2](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.2-mc26.1.2-neoforge)

## 2.0.1

- **World and biomes:** Expanded The Sift to **11 biomes**, including Coral Meadow, Coral Forest, Organic Desert, Corrupted Sift and three underground cave biomes, with reworked caves, Ichor terraces, canyons and giant rib fossils.
- **Tides and sky:** Added the **FLOW, ENDURE and THRIVE** phases with an animated eight-layer sky, changing weather and sleeping during Endure Tide or thunderstorms.
- **Exploration:** Added **Abandoned Camps, Ichor Domes, Soulshale Shelters, Soulshale Towers**, biome-specific Abandoned Portals and the underground **Sculkers' Lair**, plus four exploration maps.
- **The Monarch:** Introduced the Monarch boss and its summoning ritual, Royal Sculk, Monarch Membrane and the Monarch Upgrade Smithing Template. Upgrade Elytra into **Monarch Elytra**, with upward movement while gliding.
- **Sifters:** Introduced **Seedling, Nester and Pollinator** with distinct attacks, plus **Sifter Hide** and a **Sifter Cap** that prevents unprovoked Sifter attacks.
- **Creatures:** Added Stalkers, Scavengers, breedable **Slabbers and Nuzzles**, dyeable and shearable Nuzzle wool, and new creature sounds.
- **Blubs and Echo Golems:** Added Blub variants, **Blubby Berries**, stackable Blub towers and player-built Echo Golems made from Polished Soulshale and a Carved Pumpkin.
- **Ichor and enchantments:** Reworked Ichor to damage unprotected players. **Soul Absorption I** prevents damage; **Soul Absorption II** grants Regeneration. Ichor Bottles and Ichor Snowballs also interact with the enchantment.
- **Blocks and equipment:** Added the Soulshale block family and ores, the full **Ash Willow** wood set, coral and sculk vegetation, Charoite/Siftite storage blocks and **Siftite Beacon** support.
- **Progression and atmosphere:** Added **16 advancements**, a 3×3 Monarch painting, ten ambient tracks by **Lealeanz**, updated loot and Singer bartering, and Polish, Russian and Brazilian Portuguese localization.
- **Ancient City portal:** Updated portal visuals and wrong-note melody feedback; improved overlapping note attempts and prevented unloaded-chunk access during portal checks.
- **Rifts and upstream fixes:** Added the enabled-by-default **the_sift:spawn_rifts** gamerule to control natural Rift spawning, and corrected Ichorlogged initialization and an Ichor Dome structure palette.
- **NeoForge portal travel:** Preserved separate routes for main Ancient City portals and paired Rifts, including safer underground return locations.
- **World and data compatibility:** Adapted the full Sculkers' Lair and original biome, loot, advancement, entity and item behavior to the target Minecraft/NeoForge APIs.
- **Visual compatibility:** Preserved the eight-layer Sift sky, Sonorous beams, portals and Ichor weather, with optional **Photon / Complementary** integrations via Iris/Sodium and native rendering without shaders.
- **Optional integrations:** Retained Charoite enchanting and rerolls with matching **Easy Magic + Puzzles Lib**, plus optional LambDynamicLights and compatible shader mods.

[Release 2.0.1](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v2.0.1-mc26.1.2-neoforge)

## 1.1.2.1

- Fixed the Sift portal rendering.

[Release 1.1.2.1](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v1.1.2.1-mc26.1.2-neoforge)

## 1.1.2

- **Dimension and world:** Ten Sift biomes, terrain, caves, original structures, blocks, items, creatures and progression, adapted to Minecraft 26.1.2.
- **Portals and Rifts:** Ancient City portal activation, Rift travel and return routes, networking, menus and GeckoLib models and animations.
- **Ichor:** Regeneration I on contact with flowing fluid, fluid-containing blocks and full Ichor cauldrons, without replacing stronger effects.
- **Creatures:** Dark Sniffer Sonic Sniff affects each target once per wave, with player movement retained across save/rejoin. Singer, Echo Golem, Blub and Sifter are included.
- **Weather and sky:** Ichor rain and snow, including Ichor-Snowy Peaks, and an animated six-layer sky using smooth RGBA gradients.
- **Shaders and visuals:** Photon depth-masked sky rendering after Iris compositing, Complementary compatibility, Sonorous beams, portals, Rifts and fluid effects.
- **Optional integrations:** Easy Magic 26.1.0 with Puzzles Lib support for Charoite enchanting, LambDynamicLights 4.11.2 and compatible Iris/Sodium rendering.

[Release 1.1.2](https://github.com/MikiKox1/mielons-the-sift-neoforge-port/releases/tag/v1.1.2-neoforge.1-mc26.1.2)

**Original mod:** Mielon (MIT). **Unofficial NeoForge port:** MikiKox1. See [README.md](README.md) for dependencies and [SOURCE_PROVENANCE.md](SOURCE_PROVENANCE.md) for credits.
