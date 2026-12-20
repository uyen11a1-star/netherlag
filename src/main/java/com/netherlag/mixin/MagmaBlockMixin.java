package com.netherlag.mixin;

import com.netherlag.config.NetherLagConfig;
import com.netherlag.system.NetherLagStats;
import net.minecraft.block.BlockState;
import net.minecraft.block.MagmaBlock;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hệ thống 3: thực thể miễn lửa (pigman, ...) không bị sát thương magma, nên bỏ qua toàn bộ xử lý. */
@Mixin(MagmaBlock.class)
public abstract class MagmaBlockMixin {
	@Inject(method = "onSteppedOn", at = @At("HEAD"), cancellable = true)
	private void netherlag$skipFireImmune(World world, BlockPos pos, BlockState state, Entity entity, CallbackInfo ci) {
		if (NetherLagConfig.get().magmaSkipFireImmune && entity.isFireImmune()) {
			NetherLagStats.MAGMA_STEPS_SKIPPED.increment();
			ci.cancel();
		}
	}
}
