#!/usr/bin/env python3
"""CI: all remaining 9 items have unique 32px textures and craftable recipes.

There is intentionally no recipe for the fragment (duplicate-gacha only).
Everything from the removed engineered-gene tier must be absent.
"""
import json
from pathlib import Path

ASSETS=Path("src/main/resources/assets/weakpowers")
RECIPES=Path("src/main/resources/data/weakpowers/recipe")
ITEMS=[
    "power_core","power_fragment",
    "blood_pact","hunger_pact","experience_pact","void_pact",
    "ember_pact","crystal_pact","sky_pact",
]
for item in ITEMS:
    model=ASSETS/"models/item"/f"{item}.json"
    definition=ASSETS/"items"/f"{item}.json"
    texture=ASSETS/"textures/item"/f"{item}.png"
    for path in (model,definition,texture):
        assert path.is_file(),f"Missing asset: {path}"
    doc=json.loads(definition.read_text(encoding="utf-8"))
    model_json=json.loads(model.read_text(encoding="utf-8"))
    assert doc["model"]["model"]==f"weakpowers:item/{item}"
    assert model_json["textures"]["layer0"]==f"weakpowers:item/{item}"
    with texture.open("rb") as f: header=f.read(24)
    assert header[:8]==b"\x89PNG\r\n\x1a\n",f"Invalid PNG: {texture}"
    assert (int.from_bytes(header[16:20],"big"),
            int.from_bytes(header[20:24],"big"))==(32,32),f"Not 32x32: {texture}"
    recipe=RECIPES/f"{item}.json"
    if item=="power_fragment":
        assert not recipe.exists(),"Fragments must only be obtainable via duplicate gacha"
        continue
    assert recipe.exists(),f"Missing crafting recipe: {recipe}"
    data=json.loads(recipe.read_text(encoding="utf-8"))
    assert data["result"]["id"]==f"weakpowers:{item}",recipe
    assert data["type"] in ("minecraft:crafting_shaped","minecraft:crafting_shapeless")
    if data["type"]=="minecraft:crafting_shaped":
        shape=data["pattern"]
        assert 1<=len(shape)<=3 and all(1<=len(r)<=3 for r in shape)
        assert all(len(r)==len(shape[0]) for r in shape)
        assert {c for row in shape for c in row if c!=" "}==set(data["key"])
for folder in (ASSETS/"models/item",ASSETS/"items",ASSETS/"textures/item",RECIPES):
    for path in folder.iterdir():
        assert path.stem in ITEMS,f"Removed/unknown item still distributed: {path}"
assert len(list(RECIPES.glob("*.json")))==8
assert len(list((ASSETS/"textures/item").glob("*.png")))==9
lang=json.loads((ASSETS/"lang/vi_vn.json").read_text(encoding="utf-8"))
assert not any("gene_" in x or "supergene" in x for x in lang)
print("Item audit OK: 9 textures/models, 8 recipes, 7 buff contracts, no engineered genes.")
