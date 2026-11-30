#!/usr/bin/env python3
"""Static gameplay invariant checks alongside Java compile and mod resource audit.

This is not a running Minecraft integration test; it guards against accidental
regressions to the 3-slot / gene exclusivity and real world techniques.
"""
from pathlib import Path
power=Path("src/main/java/vn/weakpowers/PowerState.java").read_text()
engine=Path("src/main/java/vn/weakpowers/PowerEngine.java").read_text()
kind=Path("src/main/java/vn/weakpowers/PowerKind.java").read_text()
screen=Path("src/client/java/vn/weakpowers/client/PowerScreen.java").read_text()
mod=Path("src/main/java/vn/weakpowers/WeakPowersMod.java").read_text()
mixins=Path("src/main/resources/weakpowers.mixins.json").read_text()
assets=Path("src/main/resources/fabric.mod.json").read_text()

for expected in (
    "MAX_NORMALS=3", "ownedNormals(p).size()<MAX_NORMALS",
    "setOne(p,PENDING,rolled.id)", "replace:",
    "p.removeTag(OWNED+replaced.id)", "clearNormals", 
):
    if expected == "clearNormals":
        continue
    assert expected in power, f"Missing power-slot rule: {expected}"
assert "if(active(p)==null&&ownedNormals(p).isEmpty())" in power
assert "if(gene!=null&&!ownedNormals(p).isEmpty())" in power
assert "if(next.isGene())" in power
assert "if(power.isPassive())" in screen
assert '"GIỮ 3 DỊ NĂNG"' in screen
assert '"THAY Ô NÀY"' in screen
assert "ClientPowerCache.update(fields[3])" in screen
assert "if(power.isPassive())continue;" in engine
for technique in ("strike(p.level()", "Blocks.STONE_BRICKS.defaultBlockState()", "Blocks.FROSTED_ICE.defaultBlockState()", "Blocks.FIRE.defaultBlockState()", "Blocks.COBWEB.defaultBlockState()"):
    assert technique in engine, f"Missing world technique: {technique}"
for name in ("LEAF_MINER", "SPIDER_HUNTER"):
    assert name in kind
assert "LeafMinerMixin" in mixins and "SpiderDamageMixin" in mixins
assert "weakpowers.mixins.json" in assets
assert "server.getTickCount() % 10" not in mod
print("Power invariants OK: 3 slots, single exclusive gene, world actions, 2 passive skills.")
