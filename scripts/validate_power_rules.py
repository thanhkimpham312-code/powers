#!/usr/bin/env python3
"""Static gameplay invariants. Real runtime startup is tested separately."""
from pathlib import Path
import re

main=Path("src/main/java/vn/weakpowers")
client=Path("src/client/java/vn/weakpowers/client")
power=(main/"PowerState.java").read_text()
types=(main/"PowerKind.java").read_text()
pacts=(main/"PactKind.java").read_text()
items=(main/"ModItems.java").read_text()
mining=(main/"mixin/LeafMinerMixin.java").read_text()
combat=(main/"mixin/SpiderDamageMixin.java").read_text()
engine=(main/"PassiveEngine.java").read_text()
menu=(client/"PowerScreen.java").read_text()
controls=(client/"WeakPowersClient.java").read_text()

assert "MAX_NORMALS=3" in power
assert "ownedNormals(p).size()<MAX_NORMALS" in power
assert "replace:" in power and "roll(p,true)" in power
assert "spendFragments(p,3)" in power
assert "SHARD_ROLL=\"weakpowers.roll_from_fragments\"" in power
assert "WeakPowersClient.sendAction(\"replace:\"+replaced.id)" in menu
assert "GACHA: 3 MẢNH" in menu and "ClientPowerCache.update(data[2])" in menu
assert "GLFW_KEY_G" not in controls
assert "GENE_" not in types and "GENE_" not in items
assert not (main/"PowerEngine.java").exists()
assert not any((main/"ModItems.java").read_text().find(x)>=0 for x in
               ("geneItem(", "installGene(", "supergene"))
# Precisely 24 passive abilities
constants=re.findall(r'^    ([A-Z][A-Z0-9_]*)\("[^"]+","[^"]+","[^"]+"\)',types,re.M)
assert len(constants)==24,(len(constants),constants)
# Seven different, directly applied buffs with individual drawbacks
for buff in ("STRENGTH","SPEED","RESISTANCE","INVISIBILITY",
             "HASTE","REGENERATION","JUMP_BOOST"):
    assert "MobEffects."+buff in pacts
assert len(re.findall(r'^    [A-Z]+\("[a-z]+","Khế Ước',pacts,re.M))==7
assert 'PactKind.byKey(type)' in items and 'pact.activate(player)' in items
assert "getDestroySpeed" in mining and "hurtServer" in combat
for skill in ("LEAF_MINER","SPIDER_HUNTER","ENDER_HUNTER","RAIDER_HUNTER"):
    assert skill in types
assert "MobEffects.DOLPHINS_GRACE" in engine
assert 'weakpowers.mixins.json' in Path("src/main/resources/fabric.mod.json").read_text()
print("Gameplay audit OK: 24 passive powers, max 3 slots, 7 direct buff contracts, no genes.")
