#!/usr/bin/env python3
"""Protect the exactly-50 passive-power design; server smoke-test follows.

This is not a full in-game integration test. It verifies that every gacha
enum constant has executable mining/damage hook code rather than being a
menu-only placeholder, and checks preserved gameplay limits.
"""
from pathlib import Path
import re

base=Path("src/main/java/vn/weakpowers")
client=Path("src/client/java/vn/weakpowers/client")
kind=(base/"PowerKind.java").read_text(encoding="utf-8")
state=(base/"PowerState.java").read_text(encoding="utf-8")
pacts=(base/"PactKind.java").read_text(encoding="utf-8")
items=(base/"ModItems.java").read_text(encoding="utf-8")
menu=(client/"PowerScreen.java").read_text(encoding="utf-8")
controls=(client/"WeakPowersClient.java").read_text(encoding="utf-8")
mining=(base/"mixin/LeafMinerMixin.java").read_text(encoding="utf-8")
damage=(base/"mixin/SpiderDamageMixin.java").read_text(encoding="utf-8")
mod=(base/"WeakPowersMod.java").read_text(encoding="utf-8")

matches=re.findall(r'^    ([A-Z][A-Z0-9_]*)\("([^"]+)","([^"]+)","([^"]+)"\)',kind,re.M)
assert len(matches)==50,f"Exactly 50 powers required, found {len(matches)}"
names=[a for a,_,_,_ in matches]
ids=[b for _,b,_,_ in matches]
assert len(set(names))==50 and len(set(ids))==50,"Duplicate enum name or saved ID"
assert "GACHA_POOL=values()" in kind,"New abilities must be in equal-weight gacha"
for name in names:
    assert len(re.findall(r"PowerKind\."+name+r"\b",mining+damage))>=1,\
        f"Ability {name} has no in-game passive action"
assert len(re.findall(r"PowerKind\.[A-Z][A-Z0-9_]*",mining+damage))>=50
assert "MobEffects" not in kind
assert not (base/"PassiveEngine.java").exists()
assert not (base/"PowerEngine.java").exists()
assert "MobEffectInstance" not in mining and "MobEffectInstance" not in damage
assert "MobEffects" not in mining and "MobEffects" not in damage
assert "ServerTickEvents" not in mod
assert "MAX_NORMALS=5" in state
assert "ownedNormals(p).size()<MAX_NORMALS" in state
assert "for(int i=MAX_NORMALS;i<owned.size();i++)" in state
assert "ownedNormals(p).size()==MAX_NORMALS" in state
assert "for(int i=0;i<5;i++)" in menu
assert "BỘ SƯU TẬP 5 Ô" in menu
assert 'owned.size()+"/5"' in menu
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
for effect in ("STRENGTH","SPEED","RESISTANCE","INVISIBILITY",
               "HASTE","REGENERATION","JUMP_BOOST"):
    assert "MobEffects."+effect in pacts
for negative in ("SLOWNESS","HUNGER","WEAKNESS","BLINDNESS","MINING_FATIGUE"):
    assert "MobEffects."+negative not in pacts
assert len(re.findall(r'^    [A-Z]+\("[a-z]+","Khế Ước',pacts,re.M))==7
for marker in ("p.getHealth()<=", "p.isSprinting()", "getOffhandItem()",
               "getDayTime()", "p.getBlockY()<=", "p.getBlockY()>="):
    assert marker in pacts,marker
assert "getDestroySpeed" in mining and "hurtServer" in damage
assert "weakpowers.mixins.json" in Path("src/main/resources/fabric.mod.json").read_text()
for damage_type in ("DamageTypeTags.IS_EXPLOSION","DamageTypeTags.IS_PROJECTILE",
                    "DamageTypes.DROWN","DamageTypes.FREEZE"):
    assert damage_type in damage
print("Gameplay rules passed: 50 functional niche powers (unique IDs), 5 slots, 7 conditional buff pacts, no fragments/genes.")
