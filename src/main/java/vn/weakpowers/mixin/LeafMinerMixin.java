package vn.weakpowers.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.weakpowers.ClientPowerCache;
import vn.weakpowers.PowerKind;
import vn.weakpowers.PowerState;

/** 50% leaf mining speed (Mojang 1.21.11 getDestroySpeed mapping), including leaves broken without shears. */
@Mixin(Player.class)
public abstract class LeafMinerMixin {
    @Inject(method="getDestroySpeed",at=@At("RETURN"),cancellable=true)
    private void weakpowers$mineLeaves(BlockState block,CallbackInfoReturnable<Float> cir){
        Player player=(Player)(Object)this;
        if(!block.is(BlockTags.LEAVES))return;
        boolean owned;
        if(player.level().isClientSide()){
            owned=ClientPowerCache.contains(PowerKind.LEAF_MINER.id);
        }else if(player instanceof ServerPlayer serverPlayer){
            owned=PowerState.hasNormal(serverPlayer,PowerKind.LEAF_MINER);
        }else return;
        if(owned)cir.setReturnValue(cir.getReturnValue()*1.5f);
    }
}
