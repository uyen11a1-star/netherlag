package com.netherlag.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.netherlag.NetherLagMod;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** Cấu hình lưu tại config/netherlag.json. Dùng /netherlag reload để nạp lại. */
public final class NetherLagConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static volatile NetherLagConfig instance = new NetherLagConfig();

	// --- Hệ thống 1: AI LOD cho pigman (zombified piglin) theo khoảng cách tới người chơi ---
	public boolean piglinAiLod = true;
	public double aiNearRange = 32.0;     // trong tầm này: AI chạy đầy đủ
	public double aiMidRange = 64.0;
	public double aiFarRange = 128.0;
	public int aiMidInterval = 2;         // 32-64 block: chạy AI mỗi N tick
	public int aiFarInterval = 5;         // 64-128 block
	public int aiVeryFarInterval = 10;    // >128 block

	// --- Hệ thống 2: cache vị trí người chơi ---
	public int playerCacheIntervalTicks = 5;

	// --- Hệ thống 3: bỏ qua hiệu ứng giẫm magma cho thực thể miễn lửa ---
	public boolean magmaSkipFireImmune = true;

	// --- Hệ thống 4: giới hạn pigman mỗi chunk (MẶC ĐỊNH TẮT, vì xóa mob ảnh hưởng farm) ---
	public boolean piglinChunkCap = false;
	public int piglinMaxPerChunk = 64;
	public int piglinCapIntervalTicks = 100;

	// --- Hệ thống 5: gộp item rơi cùng một ô block ---
	public boolean itemMerge = true;
	public int itemMergeIntervalTicks = 40;
	public int itemMergeMinAgeTicks = 20;

	// --- Hệ thống 6: tải thích ứng, MSPT cao thì giãn AI LOD mạnh hơn ---
	public boolean adaptiveLoad = true;
	public double adaptiveMsptStart = 40.0;
	public double adaptiveMsptMax = 50.0;
	public int adaptiveMaxScale = 3;

	// --- Hệ thống 7 (client): không render pigman ở xa ---
	public boolean clientPiglinRenderCull = true;
	public double clientPiglinRenderDistance = 48.0;

	public static NetherLagConfig get() {
		return instance;
	}

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("netherlag.json");
	}

	public static synchronized void load() {
		Path p = path();
		NetherLagConfig cfg = new NetherLagConfig();
		if (Files.exists(p)) {
			try (Reader r = Files.newBufferedReader(p)) {
				NetherLagConfig read = GSON.fromJson(r, NetherLagConfig.class);
				if (read != null) {
					cfg = read;
				}
			} catch (Exception e) {
				NetherLagMod.LOGGER.error("Không đọc được netherlag.json, dùng mặc định", e);
			}
		}
		cfg.sanitize();
		instance = cfg;
		save(cfg);
	}

	private static void save(NetherLagConfig cfg) {
		try {
			Files.createDirectories(path().getParent());
			try (Writer w = Files.newBufferedWriter(path())) {
				GSON.toJson(cfg, w);
			}
		} catch (IOException e) {
			NetherLagMod.LOGGER.error("Không ghi được netherlag.json", e);
		}
	}

	private void sanitize() {
		aiNearRange = Math.max(8.0, aiNearRange);
		aiMidRange = Math.max(aiNearRange, aiMidRange);
		aiFarRange = Math.max(aiMidRange, aiFarRange);
		aiMidInterval = clamp(aiMidInterval, 1, 40);
		aiFarInterval = clamp(aiFarInterval, 1, 40);
		aiVeryFarInterval = clamp(aiVeryFarInterval, 1, 40);
		playerCacheIntervalTicks = clamp(playerCacheIntervalTicks, 1, 40);
		piglinMaxPerChunk = clamp(piglinMaxPerChunk, 1, 4096);
		piglinCapIntervalTicks = clamp(piglinCapIntervalTicks, 1, 1200);
		itemMergeIntervalTicks = clamp(itemMergeIntervalTicks, 1, 1200);
		itemMergeMinAgeTicks = clamp(itemMergeMinAgeTicks, 0, 6000);
		adaptiveMaxScale = clamp(adaptiveMaxScale, 1, 8);
		if (adaptiveMsptMax <= adaptiveMsptStart) {
			adaptiveMsptMax = adaptiveMsptStart + 1.0;
		}
		clientPiglinRenderDistance = Math.max(16.0, clientPiglinRenderDistance);
	}

	private static int clamp(int v, int lo, int hi) {
		return Math.max(lo, Math.min(hi, v));
	}
}
