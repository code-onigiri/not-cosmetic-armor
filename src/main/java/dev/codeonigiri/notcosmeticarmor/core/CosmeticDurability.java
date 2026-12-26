package dev.codeonigiri.notcosmeticarmor.core;

import dev.codeonigiri.notcosmeticarmor.car.CarBridge;
import dev.codeonigiri.notcosmeticarmor.config.CnaConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

/**
 * Lets the cosmetic armor wear out like worn armor.
 *
 * Write changes through CAR so the client receives durability and break updates.
 */
public final class CosmeticDurability {
    private CosmeticDurability() {
    }

    public static void hurtArmor(ServerPlayer player, DamageSource source, float amount, EquipmentSlot[] slots) {
        if (!CnaConfig.enabled() || !CnaConfig.cosmeticDurability() || !CnaConfig.mirrorAttributes()) {
            return;
        }
        if (amount <= 0.0F || !CarBridge.available()) {
            return;
        }
        int perSlot = (int) Math.max(1, amount / 4);
        for (EquipmentSlot slot : slots) {
            if (slot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) {
                continue;
            }
            int i = slot.getIndex();
            ItemStack cosmetic = CosmeticStacks.get(player, i);
            if (!(cosmetic.getItem() instanceof ArmorItem) || !cosmetic.canBeHurtBy(source)) {
                continue;
            }
            ItemStack damaged = cosmetic.copy();
            damaged.hurtAndBreak(perSlot, player, slot);
            CarBridge.set(player.getUUID(), i, damaged.isEmpty() ? ItemStack.EMPTY : damaged);
        }
    }
}
