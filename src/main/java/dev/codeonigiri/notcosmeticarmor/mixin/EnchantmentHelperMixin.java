package dev.codeonigiri.notcosmeticarmor.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.codeonigiri.notcosmeticarmor.config.CnaConfig;
import dev.codeonigiri.notcosmeticarmor.core.CosmeticStacks;
import dev.codeonigiri.notcosmeticarmor.core.CosmeticState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {
    // 1.21 visits one stack per slot, not getArmorSlots(). Never visit a temporary tick copy.
    @WrapOperation(method = "runIterationOnEquipment", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;runIterationOnItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/enchantment/EnchantmentHelper$EnchantmentInSlotVisitor;)V"))
    private static void notcosmeticarmor$visitArmor(ItemStack visible, EquipmentSlot slot, LivingEntity entity,
            EnchantmentHelper.EnchantmentInSlotVisitor visitor, Operation<Void> original) {
        if (slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR && entity instanceof ServerPlayer player
                && CnaConfig.overrideQueries()) {
            int index = slot.getIndex();
            ItemStack cosmetic = CosmeticStacks.get(player, index);
            if (!cosmetic.isEmpty()) {
                CosmeticState state = CosmeticState.peek(player);
                ItemStack real = state != null && state.windowHeld
                        ? state.windowReal[index] : player.getInventory().armor.get(index);
                original.call(real, slot, entity, visitor);
                visible = cosmetic;
            }
        }
        original.call(visible, slot, entity, visitor);
    }
}
