#!/usr/bin/env python3
"""Static SON/SONHUB invariants, complemented by Java compile and Fabric startup."""
from pathlib import Path
import json
main=Path("src/main/java/vn/characterstyles")
client=Path("src/client/java/vn/characterstyles/client")
engine=(main/"SonEngine.java").read_text(encoding="utf-8")
items=(main/"HiddenGemItems.java").read_text(encoding="utf-8")
mod=(main/"CharacterMod.java").read_text(encoding="utf-8")
keys=(client/"CharacterClient.java").read_text(encoding="utf-8")
assert "characterstyles.son.unlocked" in engine
assert "characterstyles.son.ultimate" in engine
assert "characterstyles.unlocked.toandaden" in engine
assert "characterstyles.selected.toandaden" in engine
assert "player.addTag(UNLOCK)" in engine and "player.addTag(ULTIMATE)" in engine
assert "SonEngine.useGem(user)" in items
assert "if(SonEngine.useGem(user)&&" in items
assert "hidden_gem_son" in items and "hidden_gem_toandaden" in items
assert "GLFW_KEY_1" in keys and "GLFW_KEY_C" not in keys and "GLFW_KEY_R" not in keys
for p in ["CharacterScreen.java"]:
    assert not (client/p).exists(),p
for p in ["CharacterEngine.java","CharacterKind.java",
          "mixin/EnchantmentMenuMixin.java","network/CharacterStatePayload.java"]:
    assert not (main/p).exists(),p
assert not Path("src/main/resources/characterstyles.mixins.json").exists()
assert "ServerLivingEntityEvents.ALLOW_DAMAGE" in mod
assert "ServerTickEvents.END_SERVER_TICK" in mod
assert "SON_INTERRUPTED_COOLDOWN=10*20" in engine
assert "DOMAIN_DURATION=20*20" in engine
assert "DOMAIN_RADIUS=20.0" in engine and "SON_RANGE=20.0" in engine
assert "SON_COOLDOWNS.remove(owner)" in engine
assert "red.setColor(ChatFormatting.RED)" in engine
assert "scoreboard.addPlayerToTeam(name,red)" in engine
assert "target.setGlowingTag(true)" in engine
assert "target.setGlowingTag(h.originalGlow)" in engine
assert "domainParticles" in engine and "inDomain(monster)" in engine
assert "MARKS.containsKey(player.getUUID())" in engine
assets=Path("src/main/resources/assets/characterstyles")
for item in ("hidden_gem_son","hidden_gem_toandaden"):
    definition=json.loads((assets/"items"/f"{item}.json").read_text())
    model=json.loads((assets/"models/item"/f"{item}.json").read_text())
    assert definition["model"]["model"]==f"characterstyles:item/{item}"
    assert model["textures"]["layer0"]==f"characterstyles:item/{item}"
    png=(assets/"textures/item"/f"{item}.png").read_bytes()
    assert png[:8].hex()=="89504e470d0a1a0a"
    assert (int.from_bytes(png[16:20],"big"),int.from_bytes(png[20:24],"big"))==(64,64)
recipes=Path("src/main/resources/data/characterstyles/recipe")
assert (recipes/"hidden_gem_son.json").is_file()
assert not (recipes/"hidden_gem_toandaden.json").exists()
r=json.loads((recipes/"hidden_gem_son.json").read_text())
assert r["result"]["id"]=="characterstyles:hidden_gem_son"
meta=json.loads(Path("src/main/resources/fabric.mod.json").read_text())
assert meta["id"]=="characterstyles" and "mixins" not in meta
for lang in ("vi_vn","en_us"):
    data=json.loads((assets/"lang"/f"{lang}.json").read_text(encoding="utf-8"))
    assert "key.characterstyles.cast" in data
    assert "key.characterstyles.menu" not in data
    assert "item.characterstyles.hidden_gem_son" in data
print("SON/SONHUB: red outline, two-stage Gem, 10s interrupt, 20-block/20s domain; character mechanics removed.")
