package dev.codeonigiri.notcosmeticarmor.compat.projecte.mixin;

import dev.codeonigiri.notcosmeticarmor.car.CarBridge;
import dev.codeonigiri.notcosmeticarmor.compat.projecte.ProjectECompat;
import dev.codeonigiri.notcosmeticarmor.core.CosmeticStacks;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Notify CAR after ProjectE mutates a cosmetic stack in place. */
@Pseudo
@Mixin(targets = {
        "moze_intel.projecte.gameObjs.items.armor.GemFeet",
        "moze_intel.projecte.gameObjs.items.armor.GemHelmet"
}, remap = false)
public abstract class GemToggleMixin {
    @Inject(method = {"toggleStepAssist", "toggleNightVision"}, at = @At("RETURN"), require = 0)
    private static void notcosmeticarmor$syncToggle(ItemStack stack, Player player, CallbackInfo ci) {
        if (!ProjectECompat.active() || player.level().isClientSide()) {
            return;
        }
        int slot = ((ArmorItem) stack.getItem()).getEquipmentSlot().getIndex();
        if (stack == CosmeticStacks.get(player, slot)) {
            CarBridge.set(player.getUUID(), slot, stack);
        }
    }
}
