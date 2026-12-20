package com.netherlag.system;

import com.netherlag.config.NetherLagConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.ZombifiedPiglinEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Giới hạn số pigman mỗi chunk. Chỉ xóa pigman không có tên, không persistent, không có mục tiêu. */
public final class PiglinCapSystem {
	private PiglinCapSystem() {
	}

	public static void run(ServerWorld world, NetherLagConfig cfg) {
		Map<Long, List<ZombifiedPiglinEntity>> perChunk = new HashMap<>();
		for (Entity e : world.iterateEntities()) {
			if (e instanceof ZombifiedPiglinEntity z && z.isAlive() && !z.isRemoved()) {
				perChunk.computeIfAbsent(z.getChunkPos().toLong(), k -> new ArrayList<>()).add(z);
			}
		}
		for (List<ZombifiedPiglinEntity> list : perChunk.values()) {
			int excess = list.size() - cfg.piglinMaxPerChunk;
			if (excess <= 0) {
				continue;
			}
			for (int i = list.size() - 1; i >= 0 && excess > 0; i--) {
				ZombifiedPiglinEntity z = list.get(i);
				if (z.isPersistent() || z.hasCustomName() || z.getTarget() != null || z.hasVehicle()) {
					continue;
				}
				z.discard();
				NetherLagStats.PIGLINS_CULLED.increment();
				excess--;
			}
		}
	}
}
