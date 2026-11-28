package com.luna.gpom;

import com.luna.gpom.config.GpomEarlyConfig;
import com.luna.gpom.compat.actuallyadditions.ActuallyAdditionsTileEntityMappingFix;
import com.luna.gpom.compat.architecturecraft.ArchitectureCraftTileEntityMappingFix;
import com.luna.gpom.compat.enderio.EnderIOTileEntityMappingFix;
import com.luna.gpom.compat.industrialforegoing.IndustrialForegoingTileEntityMappingFix;
import com.luna.gpom.proxy.CommonProxy;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLLoadCompleteEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


@Mod(
        modid = Reference.MOD_ID,
        name = Reference.MOD_NAME,
        version = Reference.VERSION,
        acceptedMinecraftVersions = "[1.12.2]",
        acceptableRemoteVersions = "*",
        dependencies = Reference.DEPENDENCIES
)
public final class GPOM {
    public static final Logger LOGGER = LogManager.getLogger(Reference.MOD_NAME);

    @SidedProxy(
            modId = Reference.MOD_ID,
            clientSide = "com.luna.gpom.proxy.ClientProxy",
            serverSide = "com.luna.gpom.proxy.CommonProxy"
    )
    public static CommonProxy proxy;

    static {
        GpomEarlyConfig.silenceGpomLoggersIfDisabled();
    }

    @Mod.EventHandler
    public void onPreInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
        if (GpomEarlyConfig.optimizationInfoLogsEnabled()) {
            LOGGER.info("{} initialized on {} side", Reference.MOD_NAME, proxy.isClient() ? "client" : "server");
        }
    }

    @Mod.EventHandler
    public void onLoadComplete(FMLLoadCompleteEvent event) {
        ActuallyAdditionsTileEntityMappingFix.repairIfEnabled();
        ArchitectureCraftTileEntityMappingFix.repairIfEnabled();
        EnderIOTileEntityMappingFix.repairIfEnabled();
        IndustrialForegoingTileEntityMappingFix.repairIfEnabled();
    }

}
