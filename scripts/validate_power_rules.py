#!/usr/bin/env python3
"""Static mechanics validation (Minecraft server start smoke test runs later)."""
from pathlib import Path
import re

base=Path("src/main/java/vn/weakpowers")
client=Path("src/client/java/vn/weakpowers/client")
kind=(base/"PowerKind.java").read_text()
state=(base/"PowerState.java").read_text()
pacts=(base/"PactKind.java").read_text()
items=(base/"ModItems.java").read_text()
menu=(client/"PowerScreen.java").read_text()
controls=(client/"WeakPowersClient.java").read_text()
mining=(base/"mixin/LeafMinerMixin.java").read_text()
damage=(base/"mixin/SpiderDamageMixin.java").read_text()
mod=(base/"WeakPowersMod.java").read_text()

constants=re.findall(r'^    ([A-Z][A-Z0-9_]*)\("[^"]+","[^"]+","[^"]+"\)',kind,re.M)
assert len(constants)==24,f"Expected 24 niche abilities, got {len(constants)}"
assert "MobEffects" not in kind
assert not (base/"PassiveEngine.java").exists()
assert not (base/"PowerEngine.java").exists()
assert "MobEffectInstance" not in mining
assert "MobEffectInstance" not in damage
assert "MobEffects" not in mining and "MobEffects" not in damage
assert "ServerTickEvents" not in mod
assert "MAX_NORMALS=3" in state
assert "ownedNormals(p).size()<MAX_NORMALS" in state
assert "if(!hasNormal(p,kind))available.add(kind)" in state
assert "replace:" in state and "give(p,ModItems.CORE,1)" in state
assert "FRAGMENT" not in state and "FRAGMENT" not in items
assert "reroll" not in menu and "fragments" not in menu
assert 'WeakPowersClient.sendAction("replace:"+replaced.id)' in menu
assert "GLFW_KEY_G" not in controls
assert "GENE_" not in kind
assert "PactKind.byKey(type).activate(player)" in items
assert "if(!ready(p))" in pacts
assert "return false;" in pacts
assert "MobEffects.STRENGTH" in pacts and "MobEffects.HASTE" in pacts
assert "MobEffects.SLOWNESS" not in pacts
assert "MobEffects.HUNGER" not in pacts
assert "MobEffects.WEAKNESS" not in pacts
assert "MobEffects.BLINDNESS" not in pacts
assert "MobEffects.MINING_FATIGUE" not in pacts
assert len(re.findall(r'^    [A-Z]+\("[a-z]+","Khế Ước',pacts,re.M))==7
for marker in ("p.getHealth()<=", "p.isSprinting()", "getOffhandItem()",
               "getDayTime()", "p.getBlockY()<=", "p.getBlockY()>="):
    assert marker in pacts,marker
for trait in ("LEAF_MINER","NIGHT_EYES","RAIN_RUNNER","SNOW_STEP","MUD_WALKER"):
    assert trait in mining
for trait in ("SPIDER_HUNTER","FEATHER_STEP","MAGMA_GUARD","WATER_GLIDER"):
    assert trait in damage
assert "getDestroySpeed" in mining and "hurtServer" in damage
assert "weakpowers.mixins.json" in Path("src/main/resources/fabric.mod.json").read_text()
print("Rules passed: 24 non-potion passives, max 3, no shards, 7 conditional-only buff pacts.")
