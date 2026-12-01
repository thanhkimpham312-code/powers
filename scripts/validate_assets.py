#!/usr/bin/env python3
"""Validate every retained 1.21.11 item, exact item model, texture, recipe."""
import json
from pathlib import Path

assets=Path("src/main/resources/assets/weakpowers")
recipes=Path("src/main/resources/data/weakpowers/recipe")
items=["power_core","blood_pact","hunger_pact","experience_pact",
       "void_pact","ember_pact","crystal_pact","sky_pact"]
for item in items:
    definition=assets/"items"/f"{item}.json"
    model=assets/"models/item"/f"{item}.json"
    texture=assets/"textures/item"/f"{item}.png"
    recipe=recipes/f"{item}.json"
    for path in (definition,model,texture,recipe):
        assert path.is_file(),f"Missing: {path}"
    doc=json.loads(definition.read_text(encoding="utf-8"))
    mod=json.loads(model.read_text(encoding="utf-8"))
    assert doc["model"]["model"]==f"weakpowers:item/{item}"
    assert mod["textures"]["layer0"]==f"weakpowers:item/{item}"
    with texture.open("rb") as f:header=f.read(24)
    assert header[:8]==b"\x89PNG\r\n\x1a\n"
    assert int.from_bytes(header[16:20],"big")==32
    assert int.from_bytes(header[20:24],"big")==32
    data=json.loads(recipe.read_text(encoding="utf-8"))
    assert data["result"]["id"]==f"weakpowers:{item}"
    assert data["type"] in ("minecraft:crafting_shaped","minecraft:crafting_shapeless")
    if data["type"]=="minecraft:crafting_shaped":
        shape=data["pattern"]
        assert 1<=len(shape)<=3
        assert all(1<=len(row)<=3 for row in shape)
        assert all(len(row)==len(shape[0]) for row in shape)
        assert {c for row in shape for c in row if c!=" "}==set(data["key"])
for folder in (assets/"items",assets/"models/item",assets/"textures/item",recipes):
    assert {p.stem for p in folder.iterdir()}==set(items),f"Unexpected old item in {folder}"
for lang in ("vi_vn","en_us"):
    data=json.loads((assets/"lang"/f"{lang}.json").read_text(encoding="utf-8"))
    assert not any("fragment" in name or "gene_" in name or "supergene" in name for name in data)
    for name in items[1:]:
        pact=name[:-5]
        for field in ("reward","condition","use"):
            key=(f"tooltip.weakpowers.pact.{pact}.{field}" if field!="use"
                    else "tooltip.weakpowers.pact.use")
            assert key in data,f"Missing localized tooltip: {key}"
print("Assets passed: 8 items with 8 recipes, 7 conditional pact tooltips, zero fragments/genes.")
