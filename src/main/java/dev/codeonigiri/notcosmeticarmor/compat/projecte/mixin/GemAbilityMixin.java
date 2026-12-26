package dev.codeonigiri.notcosmeticarmor.compat.projecte.mixin;

import dev.codeonigiri.notcosmeticarmor.compat.projecte.ProjectECompat;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Use the same gem pieces for key actions and the chestplate's fire protection identity check. */
@Pseudo
@Mixin(targets = {
        "moze_intel.projecte.network.packets.to_server.KeyPressPKT",
        "moze_intel.projecte.gameObjs.items.armor.GemChest"
}, remap = false)
public abstract class GemAbilityMixin {
    @Redirect(method = {"handle", "canProtectAgainstFire"},
            at = @At(value = "INVOKE", target = ProjectECompat.GET_ITEM_BY_SLOT), require = 0)
    private ItemStack notcosmeticarmor$gemSlot(Player player, EquipmentSlot slot) {
        return ProjectECompat.gemSlot(player, slot);
    }
}
