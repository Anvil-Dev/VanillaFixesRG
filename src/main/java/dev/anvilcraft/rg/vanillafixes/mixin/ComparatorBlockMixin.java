package dev.anvilcraft.rg.vanillafixes.mixin;

import dev.anvilcraft.rg.vanillafixes.VanillaFixesRules;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.entity.ComparatorBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.ticks.TickPriority;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * MC-11193: Ensure consistent high-priority comparator update scheduling on neighbor updates
 * without skipping vanilla's output/powered change condition.
 */
@Mixin(ComparatorBlock.class)
public abstract class ComparatorBlockMixin {
    @Shadow
    private int calculateOutputSignal(Level level, BlockPos pos, BlockState state) {
        throw new AssertionError();
    }

    @Shadow
    protected abstract boolean shouldTurnOn(Level level, BlockPos pos, BlockState state);

    @Inject(method = "checkTickOnNeighbor", at = @At("HEAD"), cancellable = true)
    private void vanillaFixes$consistentComparatorTick(Level level, BlockPos pos, BlockState state, CallbackInfo ci) {
        if (!VanillaFixesRules.comparatorUpdateOrderFix || level.isClientSide()) return;
        ComparatorBlock self = (ComparatorBlock) (Object) this;
        if (!level.getBlockTicks().willTickThisTick(pos, self)) {
            int outputValue = this.calculateOutputSignal(level, pos, state);
            int oldValue = level.getBlockEntity(pos) instanceof ComparatorBlockEntity comparatorBlockEntity
                ? comparatorBlockEntity.getOutputSignal()
                : 0;
            if (outputValue != oldValue || state.getValue(ComparatorBlock.POWERED) != this.shouldTurnOn(level, pos, state)) {
                level.scheduleTick(pos, self, 2, TickPriority.HIGH);
            }
        }
        ci.cancel();
    }
}
