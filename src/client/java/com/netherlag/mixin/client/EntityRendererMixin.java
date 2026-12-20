package com.netherlag.mixin.client;

import com.netherlag.config.NetherLagConfig;
import com.netherlag.system.NetherLagStats;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.ZombifiedPiglinEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hệ thống 7 (client): không render pigman quá xa camera. */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
	@Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
	private void netherlag$cullFarPiglin(Entity entity, Frustum frustum, double x, double y, double z,
			CallbackInfoReturnable<Boolean> cir) {
		if (!(entity instanceof ZombifiedPiglinEntity)) {
			return;
		}
		NetherLagConfig cfg = NetherLagConfig.get();
		if (!cfg.clientPiglinRenderCull) {
			return;
		}
		double dx = entity.getX() - x;
		double dy = entity.getY() - y;
		double dz = entity.getZ() - z;
		double lim = cfg.clientPiglinRenderDistance;
		if (dx * dx + dy * dy + dz * dz > lim * lim) {
			NetherLagStats.CLIENT_RENDERS_CULLED.increment();
			cir.setReturnValue(false);
		}
	}
}
