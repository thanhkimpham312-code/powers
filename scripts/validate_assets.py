#!/usr/bin/env python3
"""CI guard: every ordinary item has a recipe, texture, model and item definition.

Power Fragment is intentionally special: duplicate gacha is its ONLY source.
"""
import json
from pathlib import Path

ASSET = Path("src/main/resources/assets/weakpowers")
RECIPES = Path("src/main/resources/data/weakpowers/recipe")
ITEMS = [
    "power_core", "power_fragment", "supergene",
    "gene_gravity", "gene_time", "gene_teleport", "gene_space",
    "gene_fire", "gene_ice", "gene_electric", "gene_heal",
    "blood_pact", "hunger_pact", "experience_pact", "void_pact",
    "ember_pact", "crystal_pact", "sky_pact",
]
REMOVED = ["gene_weather", "gene_matter", "gene_telekinesis"]
for item in ITEMS:
    definition = ASSET / "items" / f"{item}.json"
    model = ASSET / "models/item" / f"{item}.json"
    texture = ASSET / "textures/item" / f"{item}.png"
    for path in (definition, model, texture):
        assert path.is_file(), f"Missing asset: {path}"
    data = json.loads(definition.read_text(encoding="utf-8"))
    model_json = json.loads(model.read_text(encoding="utf-8"))
    assert data["model"]["model"] == f"weakpowers:item/{item}", item
    assert model_json["textures"]["layer0"] == f"weakpowers:item/{item}", item
    with texture.open("rb") as f:
        header = f.read(24)
    assert header[:8] == b"\x89PNG\r\n\x1a\n", f"Not a PNG: {texture}"
    width = int.from_bytes(header[16:20], "big")
    height = int.from_bytes(header[20:24], "big")
    assert (width, height) == (32, 32), f"{texture} must be 32x32"
    recipe = RECIPES / f"{item}.json"
    if item == "power_fragment":
        assert not recipe.exists(), "Power Fragment must be gacha-only"
        continue
    assert recipe.is_file(), f"Missing crafting recipe: {recipe}"
    doc = json.loads(recipe.read_text(encoding="utf-8"))
    assert doc["result"]["id"] == f"weakpowers:{item}", recipe
    assert doc["type"] in ("minecraft:crafting_shaped", "minecraft:crafting_shapeless")
    if doc["type"] == "minecraft:crafting_shaped":
        assert 1 <= len(doc["pattern"]) <= 3
        assert all(len(row) == len(doc["pattern"][0]) for row in doc["pattern"])
        keys = {symbol for row in doc["pattern"] for symbol in row if symbol != " "}
        assert keys == set(doc["key"]), recipe
for item in REMOVED:
    for path in (
        ASSET / "items" / f"{item}.json",
        ASSET / "models/item" / f"{item}.json",
        ASSET / "textures/item" / f"{item}.png",
        RECIPES / f"{item}.json",
    ):
        assert not path.exists(), f"Retired ability still present: {path}"
assert len(list(RECIPES.glob("*.json"))) == len(ITEMS) - 1, "Unexpected extra or missing crafting recipes"
print("Validation OK: 18 item assets, 17 craftable recipes, 1 special gacha-only fragment.")
