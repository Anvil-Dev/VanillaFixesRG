package dev.anvilcraft.rg.vanillafixes;

import dev.anvilcraft.rg.api.Rule;
import dev.anvilcraft.rg.api.server.RGServerRules;

/**
 * Curated Carpet-Fixes-style toggleable vanilla bug-fix rules for MC 26.4.1.
 * All rules default to {@code false} so vanilla behavior is untouched until enabled via {@code /rg}.
 */
@RGServerRules(value = VanillaFixesRG.MODID, languages = {"zh_cn", "en_us"})
public class VanillaFixesRules {
    public static final String CAT_BUGFIX = "bugfix";
    public static final String CAT_DUPEFIX = "dupefix";
    public static final String CAT_REDSTONE = "redstone";

    @Rule(categories = {VanillaFixesRG.MODID, CAT_BUGFIX})
    public static boolean lightningKillsDropsFix = false;

    @Rule(categories = {VanillaFixesRG.MODID, CAT_BUGFIX})
    public static boolean voidKillsLoyaltyTridentsFix = false;

    @Rule(categories = {VanillaFixesRG.MODID, CAT_BUGFIX})
    public static boolean endPortalPlatformDestroysBlocksFix = false;

    @Rule(categories = {VanillaFixesRG.MODID, CAT_BUGFIX})
    public static boolean tntCantUseNetherPortalsFix = false;

    @Rule(categories = {VanillaFixesRG.MODID, CAT_BUGFIX})
    public static boolean fallingBlocksCantUseNetherPortalsFix = false;

    @Rule(categories = {VanillaFixesRG.MODID, CAT_BUGFIX})
    public static boolean reloadSuffocationFix = false;

    @Rule(categories = {VanillaFixesRG.MODID, CAT_BUGFIX})
    public static boolean beeStuckInVoidFix = false;

    @Rule(categories = {VanillaFixesRG.MODID, CAT_BUGFIX})
    public static boolean villagerDiscountOverflowFix = false;

    @Rule(categories = {VanillaFixesRG.MODID, CAT_BUGFIX, CAT_REDSTONE})
    public static boolean pistonUpdateOrderIsLocationalFix = false;

    @Rule(categories = {VanillaFixesRG.MODID, CAT_BUGFIX, CAT_REDSTONE})
    public static boolean comparatorUpdateOrderFix = false;

    @Rule(categories = {VanillaFixesRG.MODID, CAT_BUGFIX})
    public static boolean witherGriefingPortalFix = false;

    @Rule(categories = {VanillaFixesRG.MODID, CAT_BUGFIX})
    public static boolean enderPearlChunkLoadingFix = false;

    @Rule(categories = {VanillaFixesRG.MODID, CAT_DUPEFIX})
    public static boolean dupeRailFix = false;

    @Rule(categories = {VanillaFixesRG.MODID, CAT_DUPEFIX})
    public static boolean dupeCarpetFix = false;

    @Rule(categories = {VanillaFixesRG.MODID, CAT_DUPEFIX})
    public static boolean dupeTntFix = false;
}
