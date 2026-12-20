package com.netherlag;

import com.netherlag.config.NetherLagConfig;
import com.netherlag.system.AdaptiveLoad;
import com.netherlag.system.ItemMergeSystem;
import com.netherlag.system.NetherLagCommand;
import com.netherlag.system.PiglinCapSystem;
import com.netherlag.system.PlayerCache;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.world.ServerWorld;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NetherLagMod implements ModInitializer {
	public static final String MOD_ID = "netherlag";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		NetherLagConfig.load();
		ServerTickEvents.END_SERVER_TICK.register(AdaptiveLoad::tick);
		ServerTickEvents.END_WORLD_TICK.register(NetherLagMod::onWorldTick);
		CommandRegistrationCallback.EVENT.register(NetherLagCommand::register);
		LOGGER.info("Nether Lag Fix loaded");
	}

	private static void onWorldTick(ServerWorld world) {
		NetherLagConfig cfg = NetherLagConfig.get();
		long time = world.getTime();

		// Hệ thống 2: cache vị trí người chơi (dùng cho AI LOD)
		if (time % cfg.playerCacheIntervalTicks == 0) {
			PlayerCache.refresh(world);
		}
		// Hệ thống 4: giới hạn pigman mỗi chunk (mặc định tắt)
		if (cfg.piglinChunkCap && time % cfg.piglinCapIntervalTicks == 0) {
			PiglinCapSystem.run(world, cfg);
		}
		// Hệ thống 5: gộp item rơi cùng ô (vàng, nugget...)
		if (cfg.itemMerge && time % cfg.itemMergeIntervalTicks == 0) {
			ItemMergeSystem.run(world, cfg);
		}
	}
}
