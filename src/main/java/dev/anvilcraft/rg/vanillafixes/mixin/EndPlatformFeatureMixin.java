package dev.anvilcraft.rg.vanillafixes.mixin;

import dev.anvilcraft.rg.vanillafixes.VanillaFixesRules;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.EndPlatformFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * MC-253210: Preserve non-replaceable block entities (chests, shulker boxes, beacons, etc.)
 * when regenerating the End obsidian spawn platform.
 */
@Mixin(EndPlatformFeature.class)
public class EndPlatformFeatureMixin {
    @Inject(method = "createEndPlatform", at = @At("HEAD"), cancellable = true)
    private static void vanillaFixes$preserveBlocks(ServerLevelAccessor level, BlockPos pos, boolean dropBlocks, CallbackInfo ci) {
        if (!VanillaFixesRules.endPortalPlatformDestroysBlocksFix) return;
        BlockPos.MutableBlockPos cursor = pos.mutable();
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int dy = -1; dy < 3; dy++) {
                    cursor.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                    BlockState existing = level.getBlockState(cursor);
                    BlockState target = dy == -1 ? Blocks.OBSIDIAN.defaultBlockState() : Blocks.AIR.defaultBlockState();
                    if (existing.is(target.getBlock())) continue;
                    // Preserve any block with a BlockEntity instead of wiping it
                    if (level.getBlockEntity(cursor) != null) continue;
                    if (dropBlocks) {
                        level.destroyBlock(cursor, true, null);
                    }
                    level.setBlock(cursor, target, 3);
                }
            }
        }
        ci.cancel();
    }
}
