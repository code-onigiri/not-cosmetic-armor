package dev.codeonigiri.notcosmeticarmor.compat.projecte;

import dev.codeonigiri.notcosmeticarmor.config.CnaConfig;
import dev.codeonigiri.notcosmeticarmor.core.CosmeticStacks;
import dev.codeonigiri.notcosmeticarmor.core.CosmeticState;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Shared helpers for the optional ProjectE patch. Nothing here references a ProjectE class, so this
 * file is safe to load even when the mod is missing.
 */
public final class ProjectECompat {
    public static final String GET_ITEM_BY_SLOT = "Lnet/minecraft/world/entity/player/Player;"
            + "getItemBySlot(Lnet/minecraft/world/entity/EquipmentSlot;)Lnet/minecraft/world/item/ItemStack;";

    /** Diagnostic counters exposed by {@code /notcosmeticarmor status}. */
    public static final AtomicLong CALLS = new AtomicLong();
    public static final AtomicLong HITS = new AtomicLong();

    private ProjectECompat() {
    }

    /** True when the patch should be applied at all. */
    public static boolean active() {
        return CnaConfig.enabled() && CnaConfig.overrideQueries() && CnaConfig.projectECompat();
    }

    /**
     * A real-priority piece can hide a cosmetic gem and vice versa. Return the actual stack, not
     * a tick-window copy: the key packet writes the step assist and night vision components to it.
     */
    public static ItemStack gemSlot(Player player, EquipmentSlot slot) {
        if (!active()) {
            return player.getItemBySlot(slot);
        }
        CALLS.incrementAndGet();
        int index = slot.getIndex();
        ItemStack cosmetic = CosmeticStacks.get(player, index);
        if (cosmetic.isEmpty()) {
            return player.getItemBySlot(slot);
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(cosmetic.getItem());
        if (id.getNamespace().equals("projecte") && id.getPath().equals(switch (slot) {
            case HEAD -> "gem_helmet";
            case CHEST -> "gem_chestplate";
            case LEGS -> "gem_leggings";
            case FEET -> "gem_boots";
            default -> "";
        })) {
            HITS.incrementAndGet();
            return cosmetic;
        }
        CosmeticState state = player instanceof ServerPlayer server ? CosmeticState.peek(server) : null;
        return state != null && state.windowHeld ? state.windowReal[index] : player.getInventory().armor.get(index);
    }
}
