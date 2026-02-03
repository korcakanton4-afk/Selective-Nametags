package dev.nearbyclientnametags.mixin;

import dev.nearbyclientnametags.NearbyClientNametags;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Marks players when you right-click them.
 *
 * Important: we do NOT cancel the interaction, so trading / interacting still works.
 */
@Mixin(ClientPlayerInteractionManager.class)
public class ClientPlayerInteractionManagerMixin {

    private static final double MAX_DIST_SQ = 24.0 * 24.0;

    @Inject(method = "interactEntity", at = @At("HEAD"))
    private void ncnt_markOnInteract(PlayerEntity player, Entity entity, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
        if (player == null || entity == null) return;
        if (!(entity instanceof PlayerEntity target)) return;
        if (target == player) return;

        // Keep it predictable: only main-hand right click marks
        if (hand != Hand.MAIN_HAND) return;

        if (player.squaredDistanceTo(target) > MAX_DIST_SQ) return;

        // Mark (no unmark feature by design)
        NearbyClientNametags.markByUuid(target.getUuid(), target.getName().getString());
        NearbyClientNametags.msg("Marked: " + target.getName().getString());
    }
}
