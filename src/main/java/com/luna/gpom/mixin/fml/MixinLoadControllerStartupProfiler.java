package com.luna.gpom.mixin.fml;

import com.google.common.collect.BiMap;
import com.google.common.collect.ImmutableBiMap;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Multimap;
import com.google.common.eventbus.EventBus;
import com.luna.gpom.GPOM;
import com.luna.gpom.config.GpomEarlyConfig;
import com.luna.gpom.optimization.FmlParallelLoadingContext;
import com.luna.gpom.optimization.FmlParallelLoadingScheduler;
import com.luna.gpom.optimization.AoAConstructionOptimizations;
import com.luna.gpom.profiling.StartupProfiler;
import net.minecraftforge.fml.common.LoadController;
import net.minecraftforge.fml.common.LoaderState;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.ProgressManager;
import net.minecraftforge.fml.common.event.FMLEvent;
import net.minecraftforge.fml.common.event.FMLLoadCompleteEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = LoadController.class, remap = false)
public abstract class MixinLoadControllerStartupProfiler {
    @Unique
    private static final long gpom$gapDiagnosticThresholdNanos = 250_000_000L;
    @Unique
    private static long gpom$lastFmlEventEndNanos;
    @Unique
    private static String gpom$lastFmlEventName;

    @Shadow
    private List<ModContainer> activeModList;

    @Shadow
    private ImmutableMap<String, EventBus> eventChannels;

    @Shadow
    private Multimap<String, LoaderState.ModState> modStates;

    @Shadow
    private BiMap<ModContainer, Object> modObjectList;

    @Shadow
    public abstract ImmutableBiMap<ModContainer, Object> buildModObjectList();

    private long gpom$stateDispatchStartedAt;
    private String gpom$stateDispatchName;
    @Unique
    private long gpom$stateDispatchGapStartedAt;
    @Unique
    private String gpom$stateDispatchGapName;

    @Inject(method = "distributeStateMessage(Lnet/minecraftforge/fml/common/LoaderState;[Ljava/lang/Object;)V", at = @At("HEAD"))
    private void gpom$beginStatePhase(LoaderState state, Object[] eventData, CallbackInfo ci) {
        if (state != null && state.hasEvent()) {
            long now = System.nanoTime();
            gpom$stateDispatchStartedAt = StartupProfiler.beginProbe();
            gpom$stateDispatchName = state.name();
            gpom$stateDispatchGapStartedAt = now;
            gpom$stateDispatchGapName = state.name();
            StartupProfiler.beginPhase(state.name());
        }
    }

    @Inject(method = "distributeStateMessage(Lnet/minecraftforge/fml/common/LoaderState;[Ljava/lang/Object;)V", at = @At("RETURN"))
    private void gpom$endStatePhase(LoaderState state, Object[] eventData, CallbackInfo ci) {
        if (state != null && state.hasEvent()) {
            StartupProfiler.endPhase(state.name());
            gpom$stateDispatchStartedAt = 0L;
            gpom$stateDispatchName = null;
            gpom$stateDispatchGapStartedAt = 0L;
            gpom$stateDispatchGapName = null;
        }
    }

    @Inject(method = "propogateStateMessage", at = @At("HEAD"), cancellable = true)
    private void gpom$beginPropagatedPhase(FMLEvent event, CallbackInfo ci) {
        if (event != null) {
            long now = System.nanoTime();
            gpom$logStartupGap(
                    "between-events",
                    gpom$lastFmlEventEndNanos,
                    now,
                    (gpom$lastFmlEventName == null ? "startup" : gpom$lastFmlEventName)
                            + " -> " + event.getEventType()
            );
            gpom$logStartupGap(
                    "state-prepare",
                    gpom$stateDispatchGapStartedAt,
                    now,
                    (gpom$stateDispatchGapName == null ? "unknown-state" : gpom$stateDispatchGapName)
                            + " -> " + event.getEventType()
            );
            if (gpom$stateDispatchStartedAt != 0L) {
                StartupProfiler.endProbeAlways(
                        "FML " + event.getEventType() + " before propogateStateMessage"
                                + (gpom$stateDispatchName == null ? "" : " from " + gpom$stateDispatchName),
                        gpom$stateDispatchStartedAt
                );
                gpom$stateDispatchStartedAt = 0L;
                gpom$stateDispatchName = null;
            }
            StartupProfiler.beginPhase(event.getEventType());
            if (FmlParallelLoadingScheduler.shouldParallelize(event)) {
                try {
                    if (event instanceof FMLPreInitializationEvent) {
                        modObjectList = buildModObjectList();
                    }
                    FmlParallelLoadingScheduler.propagate(event, activeModList, eventChannels, modStates);
                    if (event instanceof FMLLoadCompleteEvent) {
                        AoAConstructionOptimizations.logFinalGrassRegistryState("after LoadComplete");
                    }
                } finally {
                    StartupProfiler.endPhase(event.getEventType());
                    gpom$markFmlEventEnd(event);
                    if (event instanceof FMLPreInitializationEvent) {
                        StartupProfiler.beginPostPreInitTransition();
                    }
                }
                ci.cancel();
            }
        }
    }

    @Inject(method = "propogateStateMessage", at = @At("RETURN"))
    private void gpom$endPropagatedPhase(FMLEvent event, CallbackInfo ci) {
        if (event != null) {
            if (event instanceof FMLLoadCompleteEvent) {
                AoAConstructionOptimizations.logFinalGrassRegistryState("after LoadComplete");
            }
            StartupProfiler.endPhase(event.getEventType());
            gpom$markFmlEventEnd(event);
            if (event instanceof FMLPreInitializationEvent) {
                StartupProfiler.beginPostPreInitTransition();
            }
        }
    }

    @Unique
    private static void gpom$markFmlEventEnd(FMLEvent event) {
        if (event == null) {
            return;
        }
        gpom$lastFmlEventEndNanos = System.nanoTime();
        gpom$lastFmlEventName = event.getEventType();
    }

    @Unique
    private static void gpom$logStartupGap(String label, long startedAt, long endedAt, String detail) {
        if (!GpomEarlyConfig.startupProfilerNonFmlGapLogsEnabled()
                || startedAt == 0L
                || endedAt <= startedAt) {
            return;
        }
        long elapsedNanos = endedAt - startedAt;
        if (elapsedNanos < gpom$gapDiagnosticThresholdNanos) {
            return;
        }
        GPOM.LOGGER.info(
                "[StartupGap] {} took {} ms - {}",
                label,
                elapsedNanos / 1_000_000L,
                detail == null ? "unknown" : detail
        );
    }

    @Inject(method = "activeContainer", at = @At("HEAD"), cancellable = true)
    private void gpom$threadLocalActiveContainer(CallbackInfoReturnable<ModContainer> cir) {
        ModContainer activeContainer = FmlParallelLoadingContext.getActiveContainer();
        if (activeContainer != null) {
            cir.setReturnValue(activeContainer);
        }
    }
}
