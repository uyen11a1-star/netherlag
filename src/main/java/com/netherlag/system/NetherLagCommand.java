package com.netherlag.system;

import com.mojang.brigadier.CommandDispatcher;
import com.netherlag.config.NetherLagConfig;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class NetherLagCommand {
	private NetherLagCommand() {
	}

	public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
			CommandRegistryAccess registryAccess, CommandManager.RegistrationEnvironment environment) {
		dispatcher.register(CommandManager.literal("netherlag")
				.requires(CommandManager.requirePermissionLevel(2))
				.then(CommandManager.literal("stats").executes(ctx -> {
					ServerCommandSource src = ctx.getSource();
					src.sendFeedback(() -> Text.literal("[NetherLag] MSPT=" + String.format("%.1f", AdaptiveLoad.lastMspt())
							+ " | scale=" + AdaptiveLoad.scale()), false);
					src.sendFeedback(() -> Text.literal("[NetherLag] AI tick bỏ qua: " + NetherLagStats.AI_TICKS_SKIPPED.sum()
							+ " | magma bỏ qua: " + NetherLagStats.MAGMA_STEPS_SKIPPED.sum()), false);
					src.sendFeedback(() -> Text.literal("[NetherLag] pigman bị giới hạn: " + NetherLagStats.PIGLINS_CULLED.sum()
							+ " | item đã gộp: " + NetherLagStats.ITEMS_MERGED.sum()), false);
					return 1;
				}))
				.then(CommandManager.literal("reload").executes(ctx -> {
					NetherLagConfig.load();
					ctx.getSource().sendFeedback(() -> Text.literal("[NetherLag] Đã nạp lại netherlag.json"), true);
					return 1;
				})));
	}
}
