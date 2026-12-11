# Dry Spell: a desert game drop for Minecraft 26.3 (Fabric)

*The water's gone, but the secrets are just surfacing.*

## What's in it

**New biome: Salt Flats.** It generates in the flattest, driest deserts.
- The ground is white **Salt Crust** cracked into polygons, with **Rock Salt** underneath.
- **Brine Pools** of rose-tinted water, ringed by glowing **Halite Clusters**.
- Scattered **Palm Trees**. Palms also line beaches, islands and the shores of warm and lukewarm oceans.

**New mobs**
- **Scorpion** (hostile). It buries itself in sand and salt with only its tail tip showing, then bursts out to ambush you. Its sting causes **Thirst**. It avoids water and drops **Carapace Shards**. Killed by a player, it can drop a **Scorpion Stinger**: one stinger and four arrows craft four Arrows of Poison.
- **Meerkat** (neutral, tameable with Dates). One meerkat in the group stands lookout. When a monster comes close it chirps an alarm that sculk sensors can hear, and the group dives into the sand. Right-click a tame meerkat to post it on watch. Monsters it spots start glowing.
- **Flamingo** (passive). Flocks wade through the brine pools, often on one leg. Chicks are grey. Adults shed **Pink Feathers**, which craft into 2 Pink Dye. Breed them with Kelp or Seagrass. Small flocks also wade along jungle rivers and shores.

**New structure: the Salt Works**
- On the surface: evaporation pans, a drying shed and a foreman's hut.
- A ladder shaft leads down to a salt mine with rails and a chest minecart.
- At the bottom is a **Scorpion Nest** guarding the best loot.
- Its chests can hold two new pottery sherds: **Brine** and **Caravan**.

**Oases.** Rare freshwater ponds ringed with grass, sugar cane and palms. They appear in Deserts and Salt Flats.

**Sandstorms.** When it "rains" over deserts, badlands or the Salt Flats:
- Sand blows sideways and a tan haze closes in.
- Players caught outside get Thirsty unless they wear a **Dust Veil**.
- In a thunderstorm, scorpions come out even in daylight.

**Thirst (new effect).** Your hunger drains, and drains faster while you sprint. Wading into water, drinking any potion or water bottle, or drinking milk cures it.

**New blocks and items**

| Category | Items |
|---|---|
| Salt | Salt Crust, Rock Salt, Polished Rock Salt, Rock Salt Bricks, Chiseled Rock Salt (with stairs, slabs and walls), Halite Cluster, Salt Lamp |
| Sandstone | Sandstone Bricks and Red Sandstone Bricks (with stairs, slabs and walls) |
| Palm wood | Full set, plus Palm Fronds and Palm Sapling. Fronds drop Dates |
| Drying Rack | Hang raw meat to dry into **Jerky** in the sun. Rub Salt in to cure it faster, even in the shade |
| Sundial | A redstone clock: outputs 1 at sunrise up to 15 at sunset |
| Salt | Melts ice and snow when you use it on them |
| Jerky | As filling as Steak, but salty. It sometimes makes you Thirsty |
| Dust Veil | Head slot. Keeps sandstorm haze out of your eyes and stops sandstorm Thirst. Made from Carapace Shards, Leather and String |

All recipes appear in the recipe book. Everything is in the **Dry Spell** creative tab.

## Requirements
- Minecraft Java Edition **26.3**
- Fabric Loader **0.20.1** or newer
- Fabric API for 26.3

## Installing
Download `dry-spell-1.0.0.jar` from the [Releases](../../releases) page and put it in your 26.3 instance's `mods` folder. Multiplayer needs the mod on the server and every client.

Biomes, structures, palms and herds only appear in newly generated chunks.

## Building from source
- You need a Java 25 JDK. Set `JAVA_HOME` to it.
- Run `gradlew build` (or `gradlew.bat build` on Windows, or double-click `build.bat`).
- The jar lands in `build/libs/dry-spell-1.0.0.jar`.

## Handy commands for testing
```
/locate biome dryspell:salt_flats
/locate structure dryspell:salt_works
/weather rain        (start a sandstorm in the desert)
```
