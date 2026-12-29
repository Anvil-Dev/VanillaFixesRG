package dev.anvilcraft.rg.vanillafixes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseCoralFanBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.piston.PistonStructureResolver;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent;
import net.neoforged.neoforge.common.world.chunk.TicketController;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.EntityStruckByLightningEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.level.PistonEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pure-NeoForge event handlers implementing 11 of the 15 toggleable vanilla bug fixes
 * without requiring any Mixins.
 */
@EventBusSubscriber(modid = VanillaFixesRG.MODID)
public final class VanillaFixesEvents {
    private static final long RELOAD_GRACE_TICKS = 20L;
    private static final Map<UUID, Long> RECENTLY_JOINED = new ConcurrentHashMap<>();
    private static final Map<UUID, ChunkAnchor> PEARL_FORCED_CHUNKS = new ConcurrentHashMap<>();

    public static final TicketController ENDER_PEARL_TICKET_CONTROLLER = new TicketController(
        VanillaFixesRG.id("ender_pearl_chunk_loader"),
        (level, ticketHelper) -> ticketHelper.getEntityTickets().keySet().forEach(ticketHelper::removeAllTickets)
    );

    private record ChunkAnchor(ServerLevel level, ChunkPos pos) {
    }

    private VanillaFixesEvents() {
    }

    public static void onRegisterTicketControllers(@NotNull RegisterTicketControllersEvent event) {
        event.register(ENDER_PEARL_TICKET_CONTROLLER);
    }

    /**
     * MC-206922: Prevent lightning bolts from destroying dropped item entities.
     */
    @SubscribeEvent
    public static void onEntityStruckByLightning(@NotNull EntityStruckByLightningEvent event) {
        if (!VanillaFixesRules.lightningKillsDropsFix) return;
        if (event.getEntity() instanceof ItemEntity) {
            event.setCanceled(true);
        }
    }

    /**
     * MC-2025: Record entity join tick to guard against chunk-reload wall suffocation.
     */
    @SubscribeEvent
    public static void onEntityJoinLevel(@NotNull EntityJoinLevelEvent event) {
        if (!VanillaFixesRules.reloadSuffocationFix) return;
        if (!event.getLevel().isClientSide()) {
            RECENTLY_JOINED.put(event.getEntity().getUUID(), event.getLevel().getGameTime());
        }
    }

    /**
     * MC-2025: Prevent wall suffocation damage immediately after chunk reload and nudge out.
     */
    @SubscribeEvent
    public static void onLivingIncomingDamage(@NotNull LivingIncomingDamageEvent event) {
        if (!VanillaFixesRules.reloadSuffocationFix) return;
        if (!event.getSource().is(DamageTypes.IN_WALL)) return;
        Entity entity = event.getEntity();
        if (entity.level().isClientSide()) return;
        Long joinTick = RECENTLY_JOINED.get(entity.getUUID());
        if (joinTick != null && (entity.level().getGameTime() - joinTick) <= RELOAD_GRACE_TICKS) {
            event.setCanceled(true);
            BlockPos pos = entity.blockPosition();
            if (!entity.level().getBlockState(pos.above()).isSuffocating(entity.level(), pos.above())) {
                entity.setPos(entity.getX(), Math.floor(entity.getY()) + 1.01, entity.getZ());
            }
        }
    }

    /**
     * Handles per-tick entity fixes:
     * - MC-126092: voidKillsLoyaltyTridentsFix
     * - MC-167279: beeStuckInVoidFix
     * - MC-9644: tntCantUseNetherPortalsFix & fallingBlocksCantUseNetherPortalsFix
     * - MC-189677: enderPearlChunkLoadingFix
     */
    @SubscribeEvent
    public static void onEntityTickPre(@NotNull EntityTickEvent.Pre event) {
        Entity entity = event.getEntity();
        Level level = entity.level();
        if (level.isClientSide() || !(level instanceof ServerLevel serverLevel)) return;

        // 1. Loyalty trident void return
        if (VanillaFixesRules.voidKillsLoyaltyTridentsFix && entity instanceof ThrownTrident trident) {
            if (trident.getY() < level.getMinY() + 1.0) {
                Entity owner = trident.getOwner();
                ItemStack weapon = trident.getWeaponItem();
                var loyaltyHolder = serverLevel.registryAccess()
                    .lookupOrThrow(Registries.ENCHANTMENT)
                    .get(Enchantments.LOYALTY);
                int loyalty = loyaltyHolder.map(h -> EnchantmentHelper.getItemEnchantmentLevel(h, weapon)).orElse(0);
                if (loyalty > 0 && owner != null && owner.isAlive() && owner.level() == level) {
                    trident.setNoPhysics(true);
                    trident.setPos(trident.getX(), level.getMinY() + 2.0, trident.getZ());
                    Vec3 toOwner = owner.getEyePosition().subtract(trident.position()).normalize().scale(0.6 * loyalty);
                    trident.setDeltaMovement(toOwner);
                }
            }
        }

        // 2. Bee stuck in void
        if (VanillaFixesRules.beeStuckInVoidFix && entity instanceof Bee bee) {
            if (bee.getY() < level.getMinY() + 2.0) {
                Vec3 motion = bee.getDeltaMovement();
                bee.setDeltaMovement(motion.x, Math.max(motion.y, 0.3), motion.z);
                bee.getNavigation().stop();
            }
        }

        // 3. Primed TNT & FallingBlock Nether Portal travel
        if ((VanillaFixesRules.tntCantUseNetherPortalsFix && entity instanceof PrimedTnt)
            || (VanillaFixesRules.fallingBlocksCantUseNetherPortalsFix && entity instanceof FallingBlockEntity)) {
            BlockPos pos = entity.blockPosition();
            BlockState state = serverLevel.getBlockState(pos);
            if (state.getBlock() instanceof NetherPortalBlock portal && !entity.isOnPortalCooldown()) {
                entity.setAsInsidePortal(portal, pos);
            }
        }

        // 4. Ender pearl chunk loading via dedicated TicketController (leaves admin /forceload untouched)
        if (entity instanceof ThrownEnderpearl pearl) {
            UUID pearlId = pearl.getUUID();
            if (VanillaFixesRules.enderPearlChunkLoadingFix) {
                ChunkPos current = pearl.chunkPosition();
                ChunkAnchor prev = PEARL_FORCED_CHUNKS.get(pearlId);
                if (prev == null || prev.level() != serverLevel || !prev.pos().equals(current)) {
                    if (prev != null) {
                        ENDER_PEARL_TICKET_CONTROLLER.forceChunk(
                            prev.level(), pearlId, prev.pos().x(), prev.pos().z(), false, true
                        );
                    }
                    ENDER_PEARL_TICKET_CONTROLLER.forceChunk(
                        serverLevel, pearlId, current.x(), current.z(), true, true
                    );
                    PEARL_FORCED_CHUNKS.put(pearlId, new ChunkAnchor(serverLevel, current));
                }
            } else {
                ChunkAnchor prev = PEARL_FORCED_CHUNKS.remove(pearlId);
                if (prev != null) {
                    ENDER_PEARL_TICKET_CONTROLLER.forceChunk(
                        prev.level(), pearlId, prev.pos().x(), prev.pos().z(), false, true
                    );
                }
            }
        }
    }

    @SubscribeEvent
    public static void onEntityLeaveLevel(@NotNull EntityLeaveLevelEvent event) {
        UUID id = event.getEntity().getUUID();
        RECENTLY_JOINED.remove(id);
        ChunkAnchor anchor = PEARL_FORCED_CHUNKS.remove(id);
        if (anchor != null) {
            ENDER_PEARL_TICKET_CONTROLLER.forceChunk(
                anchor.level(), id, anchor.pos().x(), anchor.pos().z(), false, true
            );
        }
    }

    @SubscribeEvent
    public static void onServerStopping(@NotNull ServerStoppingEvent event) {
        RECENTLY_JOINED.clear();
        for (Map.Entry<UUID, ChunkAnchor> entry : PEARL_FORCED_CHUNKS.entrySet()) {
            UUID pearlId = entry.getKey();
            ChunkAnchor anchor = entry.getValue();
            ENDER_PEARL_TICKET_CONTROLLER.forceChunk(
                anchor.level(), pearlId, anchor.pos().x(), anchor.pos().z(), false, true
            );
        }
        PEARL_FORCED_CHUNKS.clear();
    }

    /**
     * MC-110265: Prevent Wither explosions from destroying portal blocks.
     */
    @SubscribeEvent
    public static void onExplosionDetonate(@NotNull ExplosionEvent.Detonate event) {
        if (!VanillaFixesRules.witherGriefingPortalFix) return;
        Entity source = event.getExplosion().getDirectSourceEntity();
        if (!(source instanceof WitherBoss) && !(source instanceof WitherSkull)) return;
        Level level = event.getLevel();
        event.getAffectedBlocks().removeIf(pos -> {
            BlockState state = level.getBlockState(pos);
            return state.is(Blocks.END_PORTAL)
                || state.is(Blocks.END_PORTAL_FRAME)
                || state.is(Blocks.END_GATEWAY)
                || state.is(Blocks.NETHER_PORTAL);
        });
    }

    /**
     * Optional toggleable piston dupe fixes (rail, carpet, TNT duping).
     */
    @SubscribeEvent
    public static void onPistonPre(@NotNull PistonEvent.Pre event) {
        if (!VanillaFixesRules.dupeRailFix && !VanillaFixesRules.dupeCarpetFix && !VanillaFixesRules.dupeTntFix) {
            return;
        }
        if (!(event.getLevel() instanceof Level level) || level.isClientSide()) return;
        PistonStructureResolver resolver = event.getStructureHelper();
        if (resolver == null || !resolver.resolve()) return;

        List<BlockPos> pushed = resolver.getToPush();
        boolean hasSlimeOrHoney = false;
        boolean hasRail = false;
        boolean hasCarpet = false;
        boolean hasTnt = false;
        boolean hasCoralFan = false;

        for (BlockPos pos : pushed) {
            BlockState state = level.getBlockState(pos);
            if (state.is(Blocks.SLIME_BLOCK) || state.is(Blocks.HONEY_BLOCK)) {
                hasSlimeOrHoney = true;
            }
            if (state.is(BlockTags.RAILS)) {
                hasRail = true;
            }
            if (state.getBlock() instanceof CarpetBlock) {
                hasCarpet = true;
            }
            if (state.is(Blocks.TNT)) {
                hasTnt = true;
            }
            if (state.getBlock() instanceof BaseCoralFanBlock) {
                hasCoralFan = true;
            }
        }

        if (VanillaFixesRules.dupeRailFix && hasSlimeOrHoney && hasRail) {
            event.setCanceled(true);
            return;
        }
        if (VanillaFixesRules.dupeCarpetFix && hasSlimeOrHoney && hasCarpet) {
            event.setCanceled(true);
            return;
        }
        if (VanillaFixesRules.dupeTntFix && hasSlimeOrHoney && hasTnt && hasCoralFan) {
            event.setCanceled(true);
        }
    }
}
