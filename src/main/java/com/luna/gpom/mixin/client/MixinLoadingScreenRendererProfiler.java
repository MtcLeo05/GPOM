package com.luna.gpom.mixin.client;

import com.luna.gpom.profiling.RuntimeSinkProfiler;
import net.minecraft.client.LoadingScreenRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value = LoadingScreenRenderer.class, remap = false)
public abstract class MixinLoadingScreenRendererProfiler {
    @Unique
    private long gpom$setLoadingProgressStartedAt;

    @Inject(
            method = {
                    "setLoadingProgress(I)V",
                    "func_73718_a(I)V"
            },
            at = @At("HEAD"),
            require = 0
    )
    private void gpom$beginSetLoadingProgressProbe(int progress, CallbackInfo ci) {
        gpom$setLoadingProgressStartedAt = RuntimeSinkProfiler.begin();
    }

    @Inject(
            method = {
                    "setLoadingProgress(I)V",
                    "func_73718_a(I)V"
            },
            at = @At("RETURN"),
            require = 0
    )
    private void gpom$finishSetLoadingProgressProbe(int progress, CallbackInfo ci) {
        if (gpom$setLoadingProgressStartedAt == 0L) {
            return;
        }
        RuntimeSinkProfiler.end("worldLoad", "LoadingScreenRenderer.setLoadingProgress", gpom$setLoadingProgressStartedAt);
        gpom$setLoadingProgressStartedAt = 0L;
    }
}
