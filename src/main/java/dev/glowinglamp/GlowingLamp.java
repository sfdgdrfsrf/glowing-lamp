package dev.glowinglamp;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(GlowingLamp.MOD_ID)
public final class GlowingLamp {
    public static final String MOD_ID = "glowing_lamp";
    public static final Logger LOGGER = LogUtils.getLogger();

    public GlowingLamp() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, LampConfig.SPEC);
        MinecraftForge.EVENT_BUS.register(this);
        LOGGER.info("Glowing Lamp foundation loaded. Schematicraft integration is opt-in.");
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("Glowing Lamp server services ready.");
    }
}
