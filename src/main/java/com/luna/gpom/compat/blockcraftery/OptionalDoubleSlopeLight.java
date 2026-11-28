package com.luna.gpom.compat.blockcraftery;

import java.lang.reflect.Method;
import net.minecraft.block.state.IBlockState;
import net.minecraftforge.fml.common.Loader;

/** Lets framed-material lighting include an optional Improved Legacy slope. */
public final class OptionalDoubleSlopeLight {
    private static volatile Method secondaryState;
    private static volatile boolean lookupComplete;

    private OptionalDoubleSlopeLight() { }

    public static IBlockState secondaryState(Object tile) {
        if (tile == null || !Loader.isModLoaded("improvedlegacy")) return null;
        try {
            Method method = secondaryState;
            if (!lookupComplete) {
                synchronized (OptionalDoubleSlopeLight.class) {
                    if (!lookupComplete) {
                        Class<?> type = Class.forName(
                                "com.luna.improvedlegacy.integration.blockcraftery.BlockcrafteryDoubleSlopeCompat",
                                false, OptionalDoubleSlopeLight.class.getClassLoader());
                        secondaryState = type.getMethod("secondaryState", Object.class);
                        lookupComplete = true;
                    }
                    method = secondaryState;
                }
            }
            Object result = method == null ? null : method.invoke(null, tile);
            return result instanceof IBlockState ? (IBlockState) result : null;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return null;
        }
    }
}
