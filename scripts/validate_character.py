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
assert classes==["WIND","FLAME","STONE"],classes
assert all(f"case {name} ->" in engine for name in classes)
assert "CharacterKind.byId" in engine
assert 'p.getTags()' in engine and 'p.addTag(SELECTED+choice.id)' in engine
assert "DataComponents.DYED_COLOR" in engine
assert "DataComponents.CUSTOM_NAME" in engine
assert "COSTUME+kind.id" in engine
assert "if(old!=null&&changeSecondsLeft(p)>0)" in engine
assert "CAST_UNTIL" in engine and "CHANGE_UNTIL" in engine
assert "ServerPlayNetworking.send" in engine
assert "ServerTickEvents.END_SERVER_TICK" in mod
assert "GLFW_KEY_C" in keys and "GLFW_KEY_R" in keys
assert 'CharacterClient.sendAction("select:"+kind.id)' in screen
assert "select.active=!isSelected&&changeLeft==0" in screen  # buttons honor character-change cooldown
metadata=json.loads(Path("src/main/resources/fabric.mod.json").read_text())
assert metadata["id"]=="characterstyles"
assert "weakpowers" not in str(metadata)
for name in ("vi_vn","en_us"):
    lang=json.loads((Path("src/main/resources/assets/characterstyles/lang")/f"{name}.json").read_text())
    assert "key.characterstyles.menu" in lang
    assert "key.characterstyles.cast" in lang
print("Character mod assertions passed: 3 characters, C+R controls, selection, cooldown, costumes.")
