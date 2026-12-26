package dev.codeonigiri.notcosmeticarmor.core;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;

/**
 * Layer 1: keeps a set of transient attribute modifiers in sync with the cosmetic armor.
 *
 * <p>The modifiers are never derived from {@code getItemBySlot}, so this layer keeps working even
 * while vanilla is diffing equipment. Separate IDs prevent collisions with real armor in the same slot.
 */
public final class AttributeMirror {
    private AttributeMirror() {
    }

    public static void tick(ServerPlayer player, CosmeticState state) {
        for (int i = 0; i < CosmeticSlots.COUNT; i++) {
            ItemStack cosmetic = CosmeticStacks.get(player, i);
            if (ItemStack.matches(cosmetic, state.lastCosmetic[i])) {
                continue;
            }
            removeSlot(player, state, i);
            if (!cosmetic.isEmpty()) {
                applySlot(player, state, i, cosmetic);
            }
            state.lastCosmetic[i] = cosmetic.copy();
        }
    }

    private static void applySlot(ServerPlayer player, CosmeticState state, int slot, ItemStack cosmetic) {
        var applied = state.applied[slot];
        cosmetic.forEachModifier(CosmeticSlots.byIndex(slot), (attribute, source) -> {
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance != null) {
                ResourceLocation id = ResourceLocation.fromNamespaceAndPath("notcosmeticarmor", slot + "/" + applied.size());
                instance.addTransientModifier(new AttributeModifier(id, source.amount(), source.operation()));
                applied.put(attribute, id);
            }
        });
    }

    private static void removeSlot(ServerPlayer player, CosmeticState state, int slot) {
        var applied = state.applied[slot];
        applied.forEach((attribute, id) -> {
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance != null) {
                instance.removeModifier(id);
            }
        });
        applied.clear();
    }

    /** Removes every modifier this mod ever added for the player. */
    public static void clear(ServerPlayer player, CosmeticState state) {
        for (int i = 0; i < CosmeticSlots.COUNT; i++) {
            removeSlot(player, state, i);
            state.lastCosmetic[i] = ItemStack.EMPTY;
        }
    }
}
