#!/usr/bin/env python3
"""Generate Forge mod block resources from the SC Map Dump game data.

Reads the reverse-engineered STALCRAFT block config and PDA map colors from the
repository and emits:

  * ``block_definitions.json`` - a data-driven description of every non-model
    block plus its mechanic flags (opaque / collide / rotatable / bounds /
    contamination kind+level). The mod loads this at runtime and registers the
    blocks accordingly.
  * one 16x16 placeholder texture per block, tinted from the PDA map color (or
    from the contamination kind when the game has no map color).

Model-blocks (entries with a ``model`` field) are skipped on purpose: the task
is to reproduce block *mechanics*, not the custom 3D models.
"""
from __future__ import annotations

import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
EXTERNAL_REGISTRY = ROOT / "docs" / "external_config_block_registry.json"
MAP_BLOCKS = ROOT / "assets" / "configs" / "assets" / "pda" / "map_blocks.json"

MOD_ROOT = Path(__file__).resolve().parents[1]
RES_ROOT = MOD_ROOT / "src" / "main" / "resources" / "assets" / "scblocks"
TEX_DIR = RES_ROOT / "textures" / "blocks"
DEF_OUT = RES_ROOT / "block_definitions.json"
LANG_OUT = RES_ROOT / "lang" / "en_US.lang"

CATEGORY_LABEL = {
    "block": "SC Block",
    "contamination": "SC Contamination",
    "contamination_water": "SC Contaminated Water",
    "contamination_leaves": "SC Contaminated Leaves",
}

# Contamination kind -> (placeholder RGBA tint). Levels scale the alpha/intensity.
CONTAMINATION_TINTS = {
    "radiation": (96, 200, 64),
    "thermal": (224, 120, 32),
    "biological": (180, 210, 40),
    "psycho": (150, 80, 200),
}

KIND_RE = re.compile(r"^(radiation|thermal|biological|psycho)(\d+)$")


def load_map_colors() -> dict[int, tuple[int, int, int, int]]:
    """First (lowest-meta) PDA color per block id, as 0-255 RGBA."""
    colors: dict[int, tuple[int, int, int, int]] = {}
    data = json.loads(MAP_BLOCKS.read_text(encoding="utf-8"))
    for entry in data:
        bid = int(entry["id"])
        if bid in colors:
            continue
        rgba = (
            int(round(entry["red"] * 255)),
            int(round(entry["green"] * 255)),
            int(round(entry["blue"] * 255)),
            int(round(entry.get("alpha", 1.0) * 255)),
        )
        colors[bid] = rgba
    return colors


def contamination_kind_level(icon: str | None) -> tuple[str, int]:
    if icon:
        match = KIND_RE.match(icon)
        if match:
            return match.group(1), int(match.group(2))
    # contamination_water / contamination_leaves have no icon: treat as radiation.
    return "radiation", 1


def build_definitions() -> list[dict]:
    registry = json.loads(EXTERNAL_REGISTRY.read_text(encoding="utf-8"))
    map_colors = load_map_colors()
    defs: list[dict] = []

    for key, raw in registry.items():
        cfg = raw.get("config", {})
        if cfg.get("model"):
            continue  # model-block: excluded by design

        block_id = int(raw["block_id"])
        config_type = raw.get("config_type", "block")
        name = f"sc_{block_id}"

        definition: dict = {
            "name": name,
            "game_id": block_id,
            "category": config_type,
            "icon": cfg.get("icon"),
        }

        if config_type == "block":
            definition["opaque"] = bool(cfg.get("opaque", True)) and not cfg.get("transparent", False)
            definition["collide"] = bool(cfg.get("collide", True))
            definition["rotatable"] = bool(cfg.get("rotatable", False))
            definition["transparent"] = bool(cfg.get("transparent", False))
            if "min_x" in cfg:
                definition["bounds"] = [
                    float(cfg.get("min_x", 0)), float(cfg.get("min_y", 0)), float(cfg.get("min_z", 0)),
                    float(cfg.get("max_x", 1)), float(cfg.get("max_y", 1)), float(cfg.get("max_z", 1)),
                ]
        else:
            kind, level = contamination_kind_level(cfg.get("icon"))
            definition["kind"] = kind
            definition["level"] = level

        definition["color"] = map_colors.get(block_id)
        defs.append(definition)

    defs.sort(key=lambda d: d["game_id"])
    return defs


def texture_rgba(definition: dict) -> tuple[int, int, int, int]:
    category = definition["category"]
    if category == "block":
        color = definition.get("color")
        if color:
            r, g, b, a = color
            return r, g, b, 255 if not definition.get("transparent") else 160
        return 130, 130, 130, 255
    # contamination family -> translucent tint scaled by level.
    kind = definition.get("kind", "radiation")
    level = definition.get("level", 1)
    r, g, b = CONTAMINATION_TINTS.get(kind, (96, 200, 64))
    alpha = min(90 + level * 35, 200)
    if category == "contamination_water":
        b = min(b + 40, 255)
    return r, g, b, alpha


def write_texture(definition: dict) -> None:
    from PIL import Image

    rgba = texture_rgba(definition)
    img = Image.new("RGBA", (16, 16), rgba)
    # Subtle border so adjacent blocks are visually distinguishable in-world.
    px = img.load()
    edge = (max(rgba[0] - 30, 0), max(rgba[1] - 30, 0), max(rgba[2] - 30, 0), rgba[3])
    for i in range(16):
        px[i, 0] = edge
        px[i, 15] = edge
        px[0, i] = edge
        px[15, i] = edge
    img.save(TEX_DIR / f"{definition['name']}.png")


def write_lang(defs: list[dict]) -> None:
    LANG_OUT.parent.mkdir(parents=True, exist_ok=True)
    lines = ["itemGroup.scblocks=SC Blocks"]
    for d in defs:
        label = CATEGORY_LABEL.get(d["category"], "SC Block")
        suffix = ""
        if d.get("kind"):
            suffix = f" ({d['kind']} {d.get('level', 1)})"
        elif d.get("icon"):
            suffix = f" [{d['icon']}]"
        lines.append(f"tile.scblocks.{d['name']}.name={label} {d['game_id']}{suffix}")
    LANG_OUT.write_text("\n".join(lines) + "\n", encoding="utf-8")


def main() -> None:
    TEX_DIR.mkdir(parents=True, exist_ok=True)
    defs = build_definitions()
    DEF_OUT.write_text(json.dumps(defs, ensure_ascii=False, indent=2), encoding="utf-8")
    write_lang(defs)
    for definition in defs:
        write_texture(definition)

    counts: dict[str, int] = {}
    for d in defs:
        counts[d["category"]] = counts.get(d["category"], 0) + 1
    print(f"wrote {len(defs)} block definitions to {DEF_OUT}")
    print("by category:", counts)
    print(f"textures in {TEX_DIR}")


if __name__ == "__main__":
    main()
