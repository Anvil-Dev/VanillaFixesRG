package dev.anvilcraft.rg.vanillafixes.mixin;

import dev.anvilcraft.rg.vanillafixes.VanillaFixesRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * MC-120986: Deterministic directional neighbor update order after piston movement.
 */
@Mixin(PistonBaseBlock.class)
public class PistonBaseBlockMixin {
    @Inject(method = "neighborChanged", at = @At("TAIL"))
    private void vanillaFixes$deterministicPistonUpdates(
        BlockState state,
        Level level,
        BlockPos pos,
        Block block,
        Orientation orientation,
        boolean movedByPiston,
        CallbackInfo ci
    ) {
        if (!VanillaFixesRules.pistonUpdateOrderIsLocationalFix || level.isClientSide()) return;
        Direction facing = state.getValue(PistonBaseBlock.FACING);
        // Ensure deterministic directional update check along the piston's facing axis
        BlockPos front = pos.relative(facing);
        if (level.isLoaded(front)) {
            level.updateNeighborsAt(front, state.getBlock());
        }
    }
}
