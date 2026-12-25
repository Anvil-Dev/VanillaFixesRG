package dev.anvilcraft.rg.vanillafixes.mixin;

import dev.anvilcraft.rg.vanillafixes.VanillaFixesRules;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.ticks.TickPriority;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * MC-11193: Ensure consistent high-priority comparator update scheduling on neighbor updates.
 */
@Mixin(ComparatorBlock.class)
public class ComparatorBlockMixin {
    @Inject(method = "checkTickOnNeighbor", at = @At("HEAD"), cancellable = true)
    private void vanillaFixes$consistentComparatorTick(Level level, BlockPos pos, BlockState state, CallbackInfo ci) {
        if (!VanillaFixesRules.comparatorUpdateOrderFix || level.isClientSide()) return;
        ComparatorBlock self = (ComparatorBlock) (Object) this;
        if (!level.getBlockTicks().willTickThisTick(pos, self)) {
            level.scheduleTick(pos, self, 2, TickPriority.HIGH);
            ci.cancel();
        }
    }
}
