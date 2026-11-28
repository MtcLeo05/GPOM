package com.luna.gpom.core;

import java.util.Collections;
import java.util.List;
import zone.rong.mixinbooter.ILateMixinLoader;

/** Loads optional mod targets after their jars have joined the class path. */
public final class GpomLateMixins implements ILateMixinLoader {
    @Override
    public List<String> getMixinConfigs() {
        return Collections.singletonList("gpom.optional.mixin.json");
    }
}
