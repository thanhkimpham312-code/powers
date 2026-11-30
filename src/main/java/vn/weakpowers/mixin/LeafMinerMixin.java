package vn.weakpowers.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.weakpowers.ClientPowerCache;
import vn.weakpowers.PowerKind;
import vn.weakpowers.PowerState;

/** Eight niche harvesting traits; getDestroySpeed is Mojang's 1.21.11 name. */
@Mixin(Player.class)
public abstract class LeafMinerMixin {
    private boolean weakpowers$has(Player p,PowerKind kind){
        if(p.level().isClientSide())return ClientPowerCache.contains(kind.id);
        return p instanceof ServerPlayer server&&PowerState.hasNormal(server,kind);
    }
    @Inject(method="getDestroySpeed",at=@At("RETURN"),cancellable=true)
    private void weakpowers$mine(BlockState block,CallbackInfoReturnable<Float> cir){
        Player player=(Player)(Object)this;
        float scale=1.0f;
        if(block.is(BlockTags.LEAVES)&&weakpowers$has(player,PowerKind.LEAF_MINER))
            scale*=1.50f;
        if(block.is(BlockTags.LOGS)&&weakpowers$has(player,PowerKind.LOG_SPLITTER))
            scale*=1.35f;
        if(block.is(BlockTags.MINEABLE_WITH_PICKAXE)&&weakpowers$has(player,PowerKind.STONE_MINER))
            scale*=1.20f;
        if((block.is(Blocks.SAND)||block.is(Blocks.RED_SAND)||block.is(Blocks.GRAVEL))
                &&weakpowers$has(player,PowerKind.SAND_DIGGER))
            scale*=1.50f;
        if((block.is(Blocks.OBSIDIAN)||block.is(Blocks.CRYING_OBSIDIAN))
                &&weakpowers$has(player,PowerKind.OBSIDIAN_MINER))
            scale*=1.25f;
        if((block.is(Blocks.GLASS)||block.is(Blocks.GLASS_PANE)
                ||block.is(Blocks.TINTED_GLASS))
                &&weakpowers$has(player,PowerKind.GLASS_BREAKER))
            scale*=1.40f;
        if(block.is(Blocks.NETHERRACK)&&weakpowers$has(player,PowerKind.NETHER_MINER))
            scale*=1.40f;
        if((block.is(Blocks.ICE)||block.is(Blocks.PACKED_ICE)||block.is(Blocks.BLUE_ICE)
                ||block.is(Blocks.FROSTED_ICE))
                &&weakpowers$has(player,PowerKind.ICE_BREAKER))
            scale*=1.35f;
        if(scale!=1.0f)cir.setReturnValue(cir.getReturnValue()*scale);
    }
}
