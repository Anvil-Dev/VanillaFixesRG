package dev.anvilcraft.rg.vanillafixes;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

@Mod(VanillaFixesRG.MODID)
public class VanillaFixesRG {
    public static final String MODID = "vanilla_fixes_rg";
    public static final Logger LOGGER = LogUtils.getLogger();

    public VanillaFixesRG(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(VanillaFixesEvents::onRegisterTicketControllers);
    }

    public static @NotNull Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }
}
