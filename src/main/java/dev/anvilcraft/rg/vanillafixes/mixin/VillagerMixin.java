package dev.anvilcraft.rg.vanillafixes.mixin;

import dev.anvilcraft.rg.vanillafixes.VanillaFixesRules;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * MC-159500: Clamp villager player reputation/discount value to [-200, 200] to prevent overflow.
 */
@Mixin(Villager.class)
public class VillagerMixin {
    @Inject(method = "getPlayerReputation", at = @At("RETURN"), cancellable = true)
    private void vanillaFixes$clampReputation(Player player, CallbackInfoReturnable<Integer> cir) {
        if (!VanillaFixesRules.villagerDiscountOverflowFix) return;
        int rep = cir.getReturnValue();
        int clamped = Math.clamp(rep, -200, 200);
        if (clamped != rep) {
            cir.setReturnValue(clamped);
        }
    }
}
