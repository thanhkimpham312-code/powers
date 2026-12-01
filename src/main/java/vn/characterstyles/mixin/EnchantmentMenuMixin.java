package vn.characterstyles.mixin;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.characterstyles.CharacterEngine;
import vn.characterstyles.CharacterKind;

/**
 * Assassin enchanting specialty: 80% chance per successful enchanting table
 * operation to improve each rolled enchantment by one vanilla-legal level.
 * Applies AFTER the vanilla result; no enchanted items are created for free.
 */
@Mixin(EnchantmentMenu.class)
public abstract class EnchantmentMenuMixin {
    @Shadow @Final private Container enchantSlots;

    @Inject(method="clickMenuButton",at=@At("RETURN"))
    private void characterstyles$bonusEnchants(Player player,int button,
                                               CallbackInfoReturnable<Boolean> cir){
        if(!cir.getReturnValueZ()||!(player instanceof ServerPlayer server))return;
        if(CharacterEngine.selected(server)!=CharacterKind.ASSASSIN
                ||server.getRandom().nextFloat()>=0.80f)return;
        ItemStack stack=enchantSlots.getItem(0);
        if(stack.isEmpty())return;
        boolean isBook=stack.is(Items.ENCHANTED_BOOK);
        ItemEnchantments existing=stack.getOrDefault(
                isBook?DataComponents.STORED_ENCHANTMENTS:DataComponents.ENCHANTMENTS,
                ItemEnchantments.EMPTY);
        if(existing.isEmpty())return;
        ItemEnchantments.Mutable upgraded=new ItemEnchantments.Mutable(existing);
        boolean changed=false;
        for(Holder<Enchantment> enchant:existing.keySet()){
            int before=existing.getLevel(enchant);
            int after=Math.min(enchant.value().getMaxLevel(),before+1);
            if(after>before){
                upgraded.set(enchant,after);
                changed=true;
            }
        }
        if(changed){
            stack.set(isBook?DataComponents.STORED_ENCHANTMENTS:DataComponents.ENCHANTMENTS,
                    upgraded.toImmutable());
            enchantSlots.setChanged();
        }
    }
}
