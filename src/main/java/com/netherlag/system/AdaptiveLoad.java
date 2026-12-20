package com.netherlag.system;

import com.netherlag.config.NetherLagConfig;
import net.minecraft.server.MinecraftServer;

/** Đo MSPT trung bình của server và đưa ra hệ số nhân cho khoảng cách giữa các lần chạy AI. */
public final class AdaptiveLoad {
	private static volatile int scale = 1;
	private static volatile float lastMspt = 0f;

	private AdaptiveLoad() {
	}

	public static void tick(MinecraftServer server) {
		if (server.getTicks() % 20 != 0) {
			return;
		}
		NetherLagConfig cfg = NetherLagConfig.get();
		float mspt = server.getAverageTickTime();
		lastMspt = mspt;
		if (!cfg.adaptiveLoad || mspt <= cfg.adaptiveMsptStart) {
			scale = 1;
			return;
		}
		double t = (mspt - cfg.adaptiveMsptStart) / (cfg.adaptiveMsptMax - cfg.adaptiveMsptStart);
		t = Math.max(0.0, Math.min(1.0, t));
		scale = 1 + (int) Math.round(t * (cfg.adaptiveMaxScale - 1));
	}

	public static int scale() {
		return scale;
	}

	public static float lastMspt() {
		return lastMspt;
	}
}
