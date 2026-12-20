package com.netherlag.mixin;

import com.netherlag.config.NetherLagConfig;
import com.netherlag.system.AdaptiveLoad;
import com.netherlag.system.NetherLagStats;
import com.netherlag.system.PlayerCache;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.ZombifiedPiglinEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hệ thống 1: AI LOD. Pigman càng xa người chơi thì AI chạy càng thưa. */
@Mixin(MobEntity.class)
public abstract class MobEntityMixin {
	@Inject(method = "tickNewAi", at = @At("HEAD"), cancellable = true)
	private void netherlag$aiLod(CallbackInfo ci) {
		MobEntity self = (MobEntity) (Object) this;
		if (!(self instanceof ZombifiedPiglinEntity)) {
			return;
		}
		NetherLagConfig cfg = NetherLagConfig.get();
		if (!cfg.piglinAiLod) {
			return;
		}
		World world = self.getEntityWorld();
		if (world.isClient()) {
			return;
		}
		// Đang tức giận, có mục tiêu hoặc đang tấn công: luôn chạy AI đầy đủ.
		if (self.getTarget() != null || self.isAttacking() || self.hasVehicle() || self.hasPassengers()) {
			return;
		}
		double d2 = PlayerCache.nearestSq(world, self.getX(), self.getY(), self.getZ());
		int interval;
		if (d2 <= cfg.aiNearRange * cfg.aiNearRange) {
			return;
		} else if (d2 <= cfg.aiMidRange * cfg.aiMidRange) {
			interval = cfg.aiMidInterval;
		} else if (d2 <= cfg.aiFarRange * cfg.aiFarRange) {
			interval = cfg.aiFarInterval;
		} else {
			interval = cfg.aiVeryFarInterval;
		}
		interval *= AdaptiveLoad.scale();
		if (interval > 1 && (self.age + self.getId()) % interval != 0) {
			NetherLagStats.AI_TICKS_SKIPPED.increment();
			ci.cancel();
		}
	}
}
