package com.luna.gpom.mixin.client;

import com.luna.gpom.client.ClientDimensionHandoffCleanup;
import com.luna.gpom.client.RenderUpdateDeduplicator;
import com.luna.gpom.compat.minecraft.MinecraftMappingCompat;
import com.luna.gpom.config.GpomEarlyConfig;
import com.luna.gpom.compat.betterportals.BetterPortalsClientWorldCleanup;
import com.luna.gpom.compat.journeymap.JourneyMapLeakCleanup;
import com.luna.gpom.profiling.RuntimeSinkProfiler;
import com.luna.gpom.profiling.WorldLifecycleProfiler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.WorldClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;

@Mixin(value = Minecraft.class, remap = false)
public abstract class MixinMinecraftWorldLifecycleProfiler {
    private static Field gpom$worldField;
    private static Field gpom$playerField;
    private static Field gpom$currentScreenField;
    private long gpom$loadWorldStartedAt;
    private long gpom$loadRenderersStartedAt;
    private long gpom$createPlayerStartedAt;
    private long gpom$runTickStartedAt;
    private long gpom$runGameLoopStartedAt;

    @Inject(
            method = {
                    "runGameLoop()V",
                    "func_71411_J()V"
            },
            at = @At("HEAD"),
            require = 0
    )
    private void gpom$beginRunGameLoopProbe(CallbackInfo ci) {
        gpom$runGameLoopStartedAt = RuntimeSinkProfiler.begin();
    }

    @Inject(
            method = {
                    "runGameLoop()V",
                    "func_71411_J()V"
            },
            at = @At("RETURN"),
            require = 0
    )
    private void gpom$endRunGameLoopProbe(CallbackInfo ci) {
        RuntimeSinkProfiler.end("minecraft", "runGameLoop frame", gpom$runGameLoopStartedAt);
        gpom$runGameLoopStartedAt = 0L;
    }

    @Inject(
            method = {
                    "loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V",
                    "func_71353_a(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V"
            },
            at = @At("HEAD"),
            require = 0
    )
    private void gpom$loadWorldStarted(WorldClient worldClient, String message, CallbackInfo ci) {
        gpom$loadWorldStartedAt = RuntimeSinkProfiler.begin();
        WorldClient previousWorld = gpom$getWorld();
        WorldLifecycleProfiler.beginLoadWorld((Minecraft) (Object) this, previousWorld, worldClient, message);
        if (previousWorld != null && previousWorld != worldClient) {
            ClientDimensionHandoffCleanup.cleanup("Minecraft loadWorld boundary");
            BetterPortalsClientWorldCleanup.cleanup("Minecraft loadWorld boundary");
            if (GpomEarlyConfig.journeyMapCleanupLeaksOnDimensionHandoffEnabled()) {
                JourneyMapLeakCleanup.cleanup("Minecraft loadWorld boundary");
            } else {
                JourneyMapLeakCleanup.suppressClientWorldUnloadCleanup("Minecraft loadWorld boundary");
            }
        }
    }

    @Inject(
            method = {
                    "loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V",
                    "func_71353_a(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V"
            },
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderGlobal;setWorldAndLoadRenderers(Lnet/minecraft/client/multiplayer/WorldClient;)V"),
            require = 0
    )
    private void gpom$loadRenderers(WorldClient worldClient, String message, CallbackInfo ci) {
        gpom$loadRenderersStartedAt = RuntimeSinkProfiler.begin();
    }

    @Inject(
            method = {
                    "loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V",
                    "func_71353_a(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V"
            },
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderGlobal;setWorldAndLoadRenderers(Lnet/minecraft/client/multiplayer/WorldClient;)V", shift = At.Shift.AFTER),
            require = 0
    )
    private void gpom$loadedRenderers(WorldClient worldClient, String message, CallbackInfo ci) {
        RuntimeSinkProfiler.end("worldLoad", "RenderGlobal.setWorldAndLoadRenderers", gpom$loadRenderersStartedAt);
        gpom$loadRenderersStartedAt = 0L;
    }

    @Inject(
            method = {
                    "loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V",
                    "func_71353_a(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V"
            },
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;createPlayer(Lnet/minecraft/world/World;Lnet/minecraft/stats/StatisticsManager;Lnet/minecraft/stats/RecipeBook;)Lnet/minecraft/client/entity/EntityPlayerSP;"),
            require = 0
    )
    private void gpom$createClientPlayer(WorldClient worldClient, String message, CallbackInfo ci) {
        gpom$createPlayerStartedAt = RuntimeSinkProfiler.begin();
    }

    @Inject(
            method = {
                    "loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V",
                    "func_71353_a(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V"
            },
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;createPlayer(Lnet/minecraft/world/World;Lnet/minecraft/stats/StatisticsManager;Lnet/minecraft/stats/RecipeBook;)Lnet/minecraft/client/entity/EntityPlayerSP;", shift = At.Shift.AFTER),
            require = 0
    )
    private void gpom$createdClientPlayer(WorldClient worldClient, String message, CallbackInfo ci) {
        RuntimeSinkProfiler.end("worldLoad", "PlayerControllerMP.createPlayer", gpom$createPlayerStartedAt);
        gpom$createPlayerStartedAt = 0L;
    }

    @Inject(
            method = {
                    "loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V",
                    "func_71353_a(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V"
            },
            at = @At("RETURN"),
            require = 0
    )
    private void gpom$loadWorldFinished(WorldClient worldClient, String message, CallbackInfo ci) {
        RuntimeSinkProfiler.end("worldLoad", "Minecraft.loadWorld " + gpom$worldLoadLabel(worldClient, message), gpom$loadWorldStartedAt);
        gpom$loadWorldStartedAt = 0L;
        WorldLifecycleProfiler.endLoadWorld((Minecraft) (Object) this, gpom$getWorld(), gpom$getPlayer(), gpom$getCurrentScreen());
    }

    @Inject(
            method = {
                    "runTick()V",
                    "func_71407_l()V"
            },
            at = @At("HEAD"),
            require = 0
    )
    private void gpom$beginRunTickProbe(CallbackInfo ci) {
        RenderUpdateDeduplicator.nextClientTick();
        gpom$runTickStartedAt = RuntimeSinkProfiler.begin();
    }

    @Inject(
            method = {
                    "runTick()V",
                    "func_71407_l()V"
            },
            at = @At("RETURN"),
            require = 0
    )
    private void gpom$finishWorldLoadingAfterClientTick(CallbackInfo ci) {
        RuntimeSinkProfiler.end("minecraft", "runTick client", gpom$runTickStartedAt);
        gpom$runTickStartedAt = 0L;
        WorldLifecycleProfiler.clientTick((Minecraft) (Object) this);
    }

    private WorldClient gpom$getWorld() {
        try {
            Field field = gpom$worldField;
            if (field == null) {
                field = gpom$findMinecraftField("field_71441_e", "world");
                gpom$worldField = field;
            }
            return (WorldClient) field.get(this);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private Object gpom$getPlayer() {
        try {
            Field field = gpom$playerField;
            if (field == null) {
                field = gpom$findMinecraftField("field_71439_g", "player");
                gpom$playerField = field;
            }
            return field.get(this);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private GuiScreen gpom$getCurrentScreen() {
        try {
            Field field = gpom$currentScreenField;
            if (field == null) {
                field = gpom$findMinecraftField("field_71462_r", "currentScreen");
                gpom$currentScreenField = field;
            }
            return (GuiScreen) field.get(this);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private String gpom$worldLabel(WorldClient world) {
        if (world == null) {
            return "";
        }
        try {
            Integer dimension = MinecraftMappingCompat.worldDimension(world);
            return dimension == null ? world.getClass().getSimpleName() : "Dimension " + dimension;
        } catch (Throwable ignored) {
            return world.getClass().getSimpleName();
        }
    }

    private String gpom$worldLoadLabel(WorldClient world, String message) {
        if (world == null) {
            return message == null || message.isEmpty() ? "unload" : "unload message=\"" + message + "\"";
        }
        String label = gpom$worldLabel(world);
        if (message == null || message.isEmpty()) {
            return label;
        }
        return label + " message=\"" + message + "\"";
    }

    private static Field gpom$findMinecraftField(String... names) throws NoSuchFieldException {
        Class<?> type = Minecraft.class;
        for (String name : names) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
            }
        }
        throw new NoSuchFieldException(String.join("/", names));
    }

}
