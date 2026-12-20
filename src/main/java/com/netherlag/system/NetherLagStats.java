package com.netherlag.system;

import java.util.concurrent.atomic.LongAdder;

public final class NetherLagStats {
	public static final LongAdder AI_TICKS_SKIPPED = new LongAdder();
	public static final LongAdder MAGMA_STEPS_SKIPPED = new LongAdder();
	public static final LongAdder PIGLINS_CULLED = new LongAdder();
	public static final LongAdder ITEMS_MERGED = new LongAdder();
	public static final LongAdder CLIENT_RENDERS_CULLED = new LongAdder();

	private NetherLagStats() {
	}
}
