package com.netherlag.system;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Lưu vị trí người chơi theo từng world, tránh phải tìm người chơi gần nhất cho mỗi mob mỗi tick. */
public final class PlayerCache {
	private static final Map<World, double[]> CACHE = Collections.synchronizedMap(new WeakHashMap<>());

	private PlayerCache() {
	}

	public static void refresh(ServerWorld world) {
		List<ServerPlayerEntity> players = world.getPlayers();
		double[] data = new double[players.size() * 3];
		int i = 0;
		for (PlayerEntity p : players) {
			data[i++] = p.getX();
			data[i++] = p.getY();
			data[i++] = p.getZ();
		}
		CACHE.put(world, data);
	}

	/** Bình phương khoảng cách tới người chơi gần nhất; Double.MAX_VALUE nếu chưa có dữ liệu. */
	public static double nearestSq(World world, double x, double y, double z) {
		double[] data = CACHE.get(world);
		if (data == null || data.length == 0) {
			return Double.MAX_VALUE;
		}
		double best = Double.MAX_VALUE;
		for (int i = 0; i + 2 < data.length; i += 3) {
			double dx = data[i] - x;
			double dy = data[i + 1] - y;
			double dz = data[i + 2] - z;
			double d = dx * dx + dy * dy + dz * dz;
			if (d < best) {
				best = d;
			}
		}
		return best;
	}
}
