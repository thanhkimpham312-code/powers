#!/usr/bin/env python3
"""Check Hidden Gem-only activation, 30s automatic SON, no character GUI/outfit.
Actual Minecraft compile, launch smoke-test and JAR validation run separately.
"""
from pathlib import Path
import json,re
main=Path("src/main/java/vn/characterstyles")
client=Path("src/client/java/vn/characterstyles/client")
engine=(main/"CharacterEngine.java").read_text(encoding="utf-8")
kind=(main/"CharacterKind.java").read_text(encoding="utf-8")
mod=(main/"CharacterMod.java").read_text(encoding="utf-8")
gem=(main/"HiddenGemItems.java").read_text(encoding="utf-8")
controls=(client/"CharacterClient.java").read_text(encoding="utf-8")
types=re.findall(r'^    ([A-Z]+)\("[a-z]+","',kind,re.M)
assert types==["ASSASSIN","WIND","FLAME","STONE"]
assert "SON" in kind and "0x161616,30)" in kind
assert "hồi 30 giây" in kind
assert "consumeSonBlock(ServerPlayer p,DamageSource source)" in engine
assert "secondsLeft(p)>0" in engine
assert "p.level().getGameTime()+20L*30" in engine
assert "Hồi 30 giây" in engine
assert "ServerLivingEntityEvents.ALLOW_DAMAGE" in mod
assert "ASSASSIN_UNLOCKED" in engine and 'p.addTag(ASSASSIN_UNLOCKED)' in engine
assert "activateGem(ServerPlayer p)" in engine
assert 'p.addTag(SELECTED+CharacterKind.ASSASSIN.id)' in engine
assert 'firstUnlock=!assassinUnlocked(p)' in engine
assert "CharacterEngine.activateGem(player)" in gem
assert 'if(firstUnlock&&!player.getAbilities().instabuild)' in gem
assert "HiddenGemItems.initialize()" in mod
assert "migrateLegacyAssassin" in mod
assert "CHARACTER" not in engine or "CharacterKind" in engine  # keep game data
# Removing the selection screen must also remove its usable network command.
assert not (client/"CharacterScreen.java").exists()
assert "GLFW_KEY_C" not in controls and "MENU" not in controls
assert "CharacterScreen" not in controls
assert 'action.startsWith("select:")' not in engine
assert "CHANGE_LOCK" not in engine and "changeSecondsLeft" not in engine
assert "grantCostume" not in engine and "COSTUME" not in engine
assert "LEATHER_CHESTPLATE" not in engine and "DYED_COLOR" not in engine
assert "GLFW_KEY_1" not in controls
assert "MobEffects.SPEED,60,1" in engine
assert "MobEffects.HERO_OF_THE_VILLAGE,60,2" in engine
assert "getFoodLevel()>15" in engine and "ASSASSIN_HP_MODIFIER" in engine
assert 'GLFW_KEY_R' in controls  # legacy active skills, unrelated to SON
mixin=(main/"mixin/EnchantmentMenuMixin.java").read_text(encoding="utf-8")
assert "0.80f" in mixin and "CharacterKind.ASSASSIN" in mixin
assert "before+1" in mixin and "getMaxLevel()" in mixin
assert "clickMenuButton" in mixin
recipe=json.loads(Path("src/main/resources/data/characterstyles/recipe/hidden_gem_toandaden.json").read_text())
assert recipe["result"]["id"]=="characterstyles:hidden_gem_toandaden"
asset=Path("src/main/resources/assets/characterstyles")
model=json.loads((asset/"models/item/hidden_gem_toandaden.json").read_text())
assert model["textures"]["layer0"]=="characterstyles:item/hidden_gem_toandaden"
image=(asset/"textures/item/hidden_gem_toandaden.png").read_bytes()
assert image[:8].hex()=="89504e470d0a1a0a"
assert (int.from_bytes(image[16:20],"big"),int.from_bytes(image[20:24],"big"))==(64,64)
for lang in ("vi_vn","en_us"):
    entry=json.loads((asset/"lang"/f"{lang}.json").read_text(encoding="utf-8"))
    assert "key.characterstyles.menu" not in entry
    assert "key.characterstyles.son" not in entry
    assert "item.characterstyles.hidden_gem_toandaden" in entry
    assert "30" in entry["tooltip.characterstyles.hidden_gem_toandaden.3"]
metadata=json.loads(Path("src/main/resources/fabric.mod.json").read_text())
assert metadata["id"]=="characterstyles"
assert "characterstyles.mixins.json" in metadata["mixins"]
print("Gameplay audit passed: Gem-only toandaden, 30s SON, no menu/key C, no outfit, 64x64 texture.")
