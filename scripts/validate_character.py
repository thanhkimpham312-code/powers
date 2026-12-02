#!/usr/bin/env python3
"""Lightweight source assertions; GitHub Actions also compiles and starts Fabric."""
from pathlib import Path
import re,json

main=Path("src/main/java/vn/characterstyles")
client=Path("src/client/java/vn/characterstyles/client")
kind=(main/"CharacterKind.java").read_text()
engine=(main/"CharacterEngine.java").read_text()
mod=(main/"CharacterMod.java").read_text()
screen=(client/"CharacterScreen.java").read_text()
keys=(client/"CharacterClient.java").read_text()
classes=re.findall(r'^    ([A-Z]+)\("[a-z]+","',kind,re.M)
assert classes==["ASSASSIN","WIND","FLAME","STONE"],classes
assert all(f"case {name} ->" in engine for name in classes)
assert "CharacterKind.byId" in engine
assert 'p.getTags()' in engine and 'p.addTag(SELECTED+choice.id)' in engine
assert "DataComponents.DYED_COLOR" in engine
assert "DataComponents.CUSTOM_NAME" in engine
assert "COSTUME+kind.id" in engine
assert "if(old!=null&&changeSecondsLeft(p)>0)" in engine
assert "CAST_UNTIL" in engine and "CHANGE_UNTIL" in engine
assert "ASSASSIN_HP_ID" in engine
assert "ASSASSIN_HP_MODIFIER" in engine
assert "MobEffects.SPEED,60,1" in engine
assert "MobEffects.HERO_OF_THE_VILLAGE,60,2" in engine
assert "getFoodLevel()>15" in engine
assert "SON_READY" not in engine and "consumeSonBlock" in engine
assert "secondsLeft(p)>0" in engine
assert "CAST_UNTIL.put(p.getUUID(),p.level().getGameTime()+20L*60)" in engine
assert "ASSASSIN_UNLOCKED" in engine
assert "activateGem(ServerPlayer p)" in engine
assert "CharacterKind.ASSASSIN&&!assassinUnlocked(p)" in engine
assert '"|"+(assassinUnlocked(p)?"1":"0")' in engine
assert "ServerLivingEntityEvents.ALLOW_DAMAGE" in mod
mixin=Path("src/main/java/vn/characterstyles/mixin/EnchantmentMenuMixin.java").read_text()
assert "0.80f" in mixin
assert "CharacterKind.ASSASSIN" in mixin
assert "before+1" in mixin and "getMaxLevel()" in mixin
assert "clickMenuButton" in mixin
assert "characterstyles.mixins.json" in Path("src/main/resources/fabric.mod.json").read_text()
assert "ServerPlayNetworking.send" in engine
assert "ServerTickEvents.END_SERVER_TICK" in mod
assert "GLFW_KEY_C" in keys and "GLFW_KEY_R" in keys
assert 'CharacterClient.sendAction("select:"+kind.id)' in screen
assert "select.active=!isSelected&&changeLeft==0" in screen
assert "cardX(i)" in screen and "cardY(i)" in screen
assert "GLFW_KEY_1" not in keys
assert '"key.characterstyles.son"' not in keys
assert "isAssassinSelected()" in keys
assert "&&(kind!=CharacterKind.ASSASSIN||assassinUnlocked)" in screen
assert 'fields.length!=4' in screen
item=Path("src/main/java/vn/characterstyles/HiddenGemItems.java").read_text()
assert 'hidden_gem_toandaden' in item
assert 'CharacterEngine.activateGem(player)' in item
assert 'if(unlocked&&!player.getAbilities().instabuild)' in item
assert 'HiddenGemItems.initialize()' in mod
recipe=json.loads(Path("src/main/resources/data/characterstyles/recipe/hidden_gem_toandaden.json").read_text())
assert recipe["result"]["id"]=="characterstyles:hidden_gem_toandaden"
definition=json.loads(Path("src/main/resources/assets/characterstyles/items/hidden_gem_toandaden.json").read_text())
assert definition["model"]["model"]=="characterstyles:item/hidden_gem_toandaden"
model=json.loads(Path("src/main/resources/assets/characterstyles/models/item/hidden_gem_toandaden.json").read_text())
assert model["textures"]["layer0"]=="characterstyles:item/hidden_gem_toandaden"
texture=Path("src/main/resources/assets/characterstyles/textures/item/hidden_gem_toandaden.png")
assert texture.is_file(), "Missing unique Hidden Gem texture"
raw=texture.read_bytes()
assert len(raw)>500, "Texture suspiciously empty"
assert raw[:8].hex()=="89504e470d0a1a0a"
assert (int.from_bytes(raw[16:20],"big"),int.from_bytes(raw[20:24],"big"))==(64,64)
metadata=json.loads(Path("src/main/resources/fabric.mod.json").read_text())
assert metadata["id"]=="characterstyles"
assert "weakpowers" not in str(metadata)
for name in ("vi_vn","en_us"):
    lang=json.loads((Path("src/main/resources/assets/characterstyles/lang")/f"{name}.json").read_text())
    assert "key.characterstyles.menu" in lang
    assert "key.characterstyles.cast" in lang
print("Character assertions passed: 4 classes, gem unlock, unique 64x64 texture, automatic SON, enchant and stats.")
