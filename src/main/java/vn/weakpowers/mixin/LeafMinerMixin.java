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

/** Narrow mining perks; no potion/status effect is granted. */
@Mixin(Player.class)
public abstract class LeafMinerMixin {
    private boolean weakpowers$has(Player p,PowerKind kind){
        if(p.level().isClientSide())return ClientPowerCache.contains(kind.id);
        return p instanceof ServerPlayer server&&PowerState.hasNormal(server,kind);
    }
    @Inject(method="getDestroySpeed",at=@At("RETURN"),cancellable=true)
    private void weakpowers$mine(BlockState block,CallbackInfoReturnable<Float> result){
        Player p=(Player)(Object)this;
        float scale=1.0f;
        if(block.is(BlockTags.LEAVES)&&weakpowers$has(p,PowerKind.LEAF_MINER))scale*=1.50f;
        if(block.is(BlockTags.LOGS)&&weakpowers$has(p,PowerKind.LOG_SPLITTER))scale*=1.35f;
        if(block.is(BlockTags.MINEABLE_WITH_PICKAXE)&&weakpowers$has(p,PowerKind.STONE_MINER))scale*=1.20f;
        if((block.is(Blocks.SAND)||block.is(Blocks.RED_SAND)||block.is(Blocks.GRAVEL))
                &&weakpowers$has(p,PowerKind.SAND_DIGGER))scale*=1.50f;
        if((block.is(Blocks.OBSIDIAN)||block.is(Blocks.CRYING_OBSIDIAN))
                &&weakpowers$has(p,PowerKind.OBSIDIAN_MINER))scale*=1.25f;
        if((block.is(Blocks.GLASS)||block.is(Blocks.GLASS_PANE)||block.is(Blocks.TINTED_GLASS))
                &&weakpowers$has(p,PowerKind.GLASS_BREAKER))scale*=1.40f;
        if(block.is(Blocks.NETHERRACK)&&weakpowers$has(p,PowerKind.NETHER_MINER))scale*=1.40f;
        if((block.is(Blocks.ICE)||block.is(Blocks.PACKED_ICE)||block.is(Blocks.BLUE_ICE)
                ||block.is(Blocks.FROSTED_ICE))&&weakpowers$has(p,PowerKind.ICE_BREAKER))scale*=1.35f;
        long day=p.level().getDayTime()%24000L;
        if(day>=13000&&day<=23000&&weakpowers$has(p,PowerKind.NIGHT_EYES))scale*=1.25f;
        if(p.isUnderWater()&&weakpowers$has(p,PowerKind.DEEP_BREATH))scale*=1.30f;
        if(p.level().isRainingAt(p.blockPosition())
                &&weakpowers$has(p,PowerKind.RAIN_RUNNER))scale*=1.20f;
        if((block.is(Blocks.SNOW)||block.is(Blocks.SNOW_BLOCK)||block.is(Blocks.POWDER_SNOW))
                &&weakpowers$has(p,PowerKind.SNOW_STEP))scale*=1.50f;
        if((block.is(Blocks.MUD)||block.is(Blocks.CLAY))
                &&weakpowers$has(p,PowerKind.MUD_WALKER))scale*=1.40f;
        if(scale!=1.0f)result.setReturnValue(result.getReturnValue()*scale);
    }
}
