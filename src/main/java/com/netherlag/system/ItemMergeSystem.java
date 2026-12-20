package com.netherlag.system;

import com.netherlag.config.NetherLagConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Gộp các stack item giống nhau (cùng item + component) đang nằm trong cùng một ô block. */
public final class ItemMergeSystem {
	private ItemMergeSystem() {
	}

	public static void run(ServerWorld world, NetherLagConfig cfg) {
		Map<Long, List<ItemEntity>> buckets = new HashMap<>();
		for (Entity e : world.iterateEntities()) {
			if (e instanceof ItemEntity item && !item.isRemoved() && item.getItemAge() >= cfg.itemMergeMinAgeTicks) {
				ItemStack s = item.getStack();
				if (s.isEmpty() || !s.isStackable() || s.getCount() >= s.getMaxCount()) {
					continue;
				}
				buckets.computeIfAbsent(item.getBlockPos().asLong(), k -> new ArrayList<>()).add(item);
			}
		}
		for (List<ItemEntity> list : buckets.values()) {
			if (list.size() < 2) {
				continue;
			}
			for (int i = 0; i < list.size(); i++) {
				ItemEntity a = list.get(i);
				if (a.isRemoved()) {
					continue;
				}
				for (int j = i + 1; j < list.size(); j++) {
					ItemEntity b = list.get(j);
					if (b.isRemoved()) {
						continue;
					}
					ItemStack sa = a.getStack();
					ItemStack sb = b.getStack();
					if (!ItemStack.areItemsAndComponentsEqual(sa, sb)) {
						continue;
					}
					int room = sa.getMaxCount() - sa.getCount();
					if (room <= 0) {
						break;
					}
					int move = Math.min(room, sb.getCount());
					a.setStack(sa.copyWithCount(sa.getCount() + move));
					int rest = sb.getCount() - move;
					if (rest <= 0) {
						b.discard();
					} else {
						b.setStack(sb.copyWithCount(rest));
					}
					NetherLagStats.ITEMS_MERGED.add(move);
				}
			}
		}
	}
}
