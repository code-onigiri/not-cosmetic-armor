package dev.codeonigiri.notcosmeticarmor.compat.projecte.mixin;

import dev.codeonigiri.notcosmeticarmor.compat.projecte.ProjectECompat;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Gem set checks and fluid walking. ProjectE's creative flight predicate is ring-only on 1.21.1. */
@Pseudo
@Mixin(targets = {
        "moze_intel.projecte.gameObjs.items.armor.GemArmorBase",
        "moze_intel.projecte.handlers.InternalAbilities"
}, remap = false)
public abstract class GemArmorBaseMixin {
    @Redirect(method = {"hasAnyPiece", "hasFullSet", "canWalkOnWater", "canWalkOnLava"},
            at = @At(value = "INVOKE", target = ProjectECompat.GET_ITEM_BY_SLOT), require = 0)
    private static ItemStack notcosmeticarmor$gemSlot(Player player, EquipmentSlot slot) {
        return ProjectECompat.gemSlot(player, slot);
    }
}