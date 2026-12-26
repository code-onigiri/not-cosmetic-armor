package dev.codeonigiri.notcosmeticarmor.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.codeonigiri.notcosmeticarmor.core.CosmeticDurability;
import dev.codeonigiri.notcosmeticarmor.core.CosmeticState;
import dev.codeonigiri.notcosmeticarmor.core.TickWindow;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Differential guard.
 *
 * <p>Every tick {@code LivingEntity#tick} calls {@code detectEquipmentUpdates}, which compares the
 * last known armor stacks with {@code getItemBySlot}, removes and re-adds attribute modifiers and
 * broadcasts {@code ClientboundSetEquipmentPacket} when they differ.
 *
 * <p>Two things must not happen: the query override must not feed the cosmetic stack into that
 * comparison (it would remove the modifiers of the wrong stack), and while the tick window holds the
 * cosmetic stacks in the real slots the diff must be skipped entirely - otherwise the cosmetic armor's
 * own modifiers would be applied on top of the mirrored ones and the client would be told about armor
 * it cannot see.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    // NeoForge's armor hurt hook asks getItemBySlot, not Inventory.armor. Give it the real
    // stacks even outside the tick window or it damages the cosmetic twice and skips the real one.
    @WrapMethod(method = "doHurtEquipment")
    private void notcosmeticarmor$damageEquipment(DamageSource source, float amount, EquipmentSlot[] slots,
            Operation<Void> original) {
        if (!((Object) this instanceof ServerPlayer player)) {
            original.call(source, amount, slots);
            return;
        }
        CosmeticState state = CosmeticState.of(player);
        boolean reopen = state.windowHeld;
        boolean previous = state.bookkeeping;
        TickWindow.close(player, state);
        state.bookkeeping = true;
        try {
            original.call(source, amount, slots);
            CosmeticDurability.hurtArmor(player, source, amount, slots);
        } finally {
            state.bookkeeping = previous;
            if (reopen) {
                TickWindow.open(player, state);
            }
        }
    }

    @Inject(method = "detectEquipmentUpdates", at = @At("HEAD"), cancellable = true)
    private void notcosmeticarmor$beforeDetectEquipmentUpdates(CallbackInfo ci) {
        if (!((Object) this instanceof ServerPlayer player)) {
            return;
        }
        CosmeticState state = CosmeticState.peek(player);
        if (state == null) {
            return;
        }
        if (state.windowHeld) {
            ci.cancel();
            return;
        }
        state.bookkeeping = true;
    }

    @Inject(method = "detectEquipmentUpdates", at = @At("RETURN"))
    private void notcosmeticarmor$afterDetectEquipmentUpdates(CallbackInfo ci) {
        if (!((Object) this instanceof ServerPlayer player)) {
            return;
        }
        CosmeticState state = CosmeticState.peek(player);
        if (state != null && !state.windowHeld) {
            state.bookkeeping = false;
        }
    }
}
