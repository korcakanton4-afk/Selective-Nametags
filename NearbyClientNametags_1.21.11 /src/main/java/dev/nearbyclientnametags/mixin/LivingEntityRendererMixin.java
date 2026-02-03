package dev.nearbyclientnametags.mixin;

import dev.nearbyclientnametags.NearbyClientNametags;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Client-side: control when player nametags are rendered.
 *
 * Rule:
 * - Nametag is shown ONLY for players added via: /nnt add <name>
 * - Max distance: 24 blocks
 * - Line of sight check (prevents showing through walls)
 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity> {

    @Shadow
    protected abstract boolean hasLabel(T entity, double squaredDistance);

    private static final double MAX_DISTANCE_SQ = 24.0D * 24.0D;

    @Inject(method = "hasLabel(Lnet/minecraft/entity/LivingEntity;D)Z", at = @At("HEAD"), cancellable = true)
    private void nnt_hasLabel(LivingEntity entity, double squaredDistance, CallbackInfoReturnable<Boolean> cir) {
        if (!(entity instanceof PlayerEntity target)) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        PlayerEntity viewer = mc.player;
        if (target == viewer) return;

        // Only marked players
        if (!NearbyClientNametags.isMarked(target.getUuid(), target.getName().getString())) {
            cir.setReturnValue(false);
            return;
        }

        // Distance check (24 blocks)
        if (squaredDistance > MAX_DISTANCE_SQ) {
            cir.setReturnValue(false);
            return;
        }

        // LOS check
        if (!hasLineOfSight(mc, viewer, target)) {
            cir.setReturnValue(false);
            return;
        }

        cir.setReturnValue(true);
    }

    private static boolean hasLineOfSight(MinecraftClient mc, PlayerEntity viewer, PlayerEntity target) {
        Vec3d from = viewer.getCameraPosVec(1.0f);
        // Avoid mapping-specific Entity#getPos() name differences by using coordinates.
        Vec3d to = new Vec3d(
                target.getX(),
                target.getY() + target.getStandingEyeHeight() * 0.9,
                target.getZ()
        );

        HitResult hit = mc.world.raycast(new RaycastContext(
                from,
                to,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                viewer
        ));

        return hit.getType() == HitResult.Type.MISS;
    }
}
