package dev.codeonigiri.notcosmeticarmor.core;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Ticks cosmetic stacks like worn armor.
 *
 * <p>Match NeoForge's global inventory slot index on both sides for movement prediction.
 *
 * <p>Moving items (jetpacks, propulsion, ...) call {@code setDeltaMovement} from their tick. For worn
 * armor the client predicts that movement itself, but a cosmetic stack only exists on the server, so
 * the change has to be shipped to its owner explicitly. Marking the player as hurt makes
 * {@code ServerEntity} send a {@code ClientboundSetEntityMotionPacket} to the owner as well (see
 * {@code ServerEntity#broadcastAndSend}), which applies the motion on the client.
 */
public final class CosmeticItemTicker {
    private CosmeticItemTicker() {
    }

    public static void tick(Player player) {
        int armorBase = player.getInventory().items.size();
        boolean server = player instanceof ServerPlayer;
        for (int i = 0; i < CosmeticSlots.COUNT; i++) {
            ItemStack cosmetic = CosmeticStacks.get(player, i);
            if (cosmetic.isEmpty()) {
                continue;
            }
            Vec3 before = player.getDeltaMovement();
            cosmetic.inventoryTick(player.level(), player, armorBase + i, false);
            if (server && !player.getDeltaMovement().equals(before)) {
                player.hurtMarked = true;
            }
        }
    }
}
