package com.luna.gpom.proxy;

import com.luna.gpom.compat.advancedrocketry.AdvancedRocketryOxygenOverlayHandoffGuard;
import com.luna.gpom.compat.betterportals.BetterPortalsClientWorldCleanup;
import com.luna.gpom.compat.journeymap.JourneyMapLeakCleanupEvents;
import com.luna.gpom.compat.mousetweaks.MouseTweaksDragCompat;
import com.luna.gpom.compat.thaumcraft.ThaumcraftResearchClientProbe;
import com.luna.gpom.client.ClientOnlyModeEvents;
import com.luna.gpom.profiling.WorldLifecycleProfilerEvents;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

public final class ClientProxy extends CommonProxy {
    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        ClientOnlyModeEvents.register();
        BetterPortalsClientWorldCleanup.register();
        JourneyMapLeakCleanupEvents.register();
        ThaumcraftResearchClientProbe.register();
        WorldLifecycleProfilerEvents.register();
        AdvancedRocketryOxygenOverlayHandoffGuard.register();
        MouseTweaksDragCompat.register();
    }

    @Override
    public boolean isClient() {
        return true;
    }
}
