# SC Blocks (Minecraft 1.7.10 Forge mod)

A Minecraft **1.7.10 Forge** mod that recreates the **block mechanics** of the
SC Map Dump (STALCRAFT) data found in this repository. Model-blocks (entries
with a custom 3D `model`) are intentionally **excluded** — only mechanic
behaviour is reproduced, not the custom models.

## What it adds

The blocks are decoded from `docs/external_config_block_registry.json` and
coloured from `assets/configs/assets/pda/map_blocks.json`. 184 blocks are
registered, in four mechanic families:

| Family | Count | Mechanics |
| --- | --- | --- |
| `block` | 163 | Solid cube. Honours `opaque`, `collide`, `rotatable` (orientation stored on placement) and custom AABB bounds from the game config. |
| `contamination` | 13 | Passable anomaly field that damages living entities inside it — radiation / thermal / biological / psycho, scaled by the in-game level. |
| `contamination_water` | 4 | Passable, translucent water-material field that contaminates entities swimming through it. |
| `contamination_leaves` | 4 | Solid, non-opaque (cutout) foliage that contaminates entities moving through it. |

Vanilla Minecraft blocks (game ids 1–173) are **not** re-implemented — they
already exist in Minecraft.

## Design

The code keeps a light, data-driven structure (SOLID applied only where it pays
off):

- `data/` — `BlockDefinition` (immutable data) + `BlockDefinitionLoader`
  (parses the bundled JSON). Parsing is isolated from the rest of the mod.
- `contamination/` — `ContaminationEffect` strategy with one implementation per
  anomaly family, plus a `ContaminationEffects` registry. New anomaly types can
  be added without touching existing effects (Open/Closed).
- `blocks/` — `BlockSC` (configurable cube) and the `BlockContamination`
  hierarchy.
- `registry/` — `BlockFactory` (category → block provider map) and
  `SCBlockRegistry` (orchestrates Forge registration). The factory is injected
  into the registry, so creation and registration stay separate.

## Resource generation

Block data, textures, and the language file are generated from the repository's
game data:

```bash
python datagen/generate_block_data.py
```

This writes `src/main/resources/assets/scblocks/block_definitions.json`, one
placeholder 16×16 texture per block (tinted from the PDA map colour, or from the
contamination kind when the game has no map colour), and `lang/en_US.lang`.

> The real STALCRAFT block textures are not part of this repository, so the mod
> ships colour-coded placeholders. The focus of the task is mechanics, not art.

## Building

Requires JDK 8 (used to compile against MC 1.7.10) and JDK 17 (to run Gradle).
The build uses [RetroFuturaGradle](https://github.com/GTNewHorizons/RetroFuturaGradle).

```bash
./gradlew build
```

The mod jar is written to `build/libs/sc-blocks-mod-1.0.0.jar`.
