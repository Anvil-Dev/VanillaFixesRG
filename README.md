# VanillaFixesRG

> Curated, toggleable Carpet-Fixes-style vanilla bug fixes for Minecraft 26.4.1 / NeoForge & RollingGate.
>
> 为 Minecraft 26.4.1 / NeoForge 与 RollingGate 精选的可开关原版漏洞修复模组（全部规则默认关闭，通过 `/rg` 按需启用）。

## Rules | 规则列表

All rules default to `false` under `@RGServerRules("vanilla_fixes_rg")`:

| Rule | MC Bug | Mechanism |
|---|---|---|
| `lightningKillsDropsFix` | MC-206922 | NeoForge `EntityStruckByLightningEvent` |
| `voidKillsLoyaltyTridentsFix` | MC-126092 | NeoForge `EntityTickEvent.Pre` |
| `endPortalPlatformDestroysBlocksFix` | MC-253210 | `EndPlatformFeatureMixin` |
| `tntCantUseNetherPortalsFix` | MC-9644 | NeoForge `EntityTickEvent.Pre` |
| `fallingBlocksCantUseNetherPortalsFix` | MC-9644 | NeoForge `EntityTickEvent.Pre` |
| `reloadSuffocationFix` | MC-2025 | NeoForge `EntityJoinLevelEvent` + `LivingIncomingDamageEvent` |
| `beeStuckInVoidFix` | MC-167279 | NeoForge `EntityTickEvent.Pre` |
| `villagerDiscountOverflowFix` | MC-159500 | `VillagerMixin` |
| `pistonUpdateOrderIsLocationalFix` | MC-120986 | `PistonBaseBlockMixin` |
| `comparatorUpdateOrderFix` | MC-11193 | `ComparatorBlockMixin` |
| `witherGriefingPortalFix` | MC-110265 | NeoForge `ExplosionEvent.Detonate` |
| `enderPearlChunkLoadingFix` | MC-189677 | NeoForge `EntityTickEvent.Pre` + `EntityLeaveLevelEvent` |
| `dupeRailFix` / `dupeCarpetFix` / `dupeTntFix` | Optional | NeoForge `PistonEvent.Pre` |
