package com.buildwithoutreason.villagersalive.shared;

import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

abstract class VariantMixins implements IMixinConfigPlugin {
    private final Variant variant;

    VariantMixins(Variant variant) {
        this.variant = variant;
    }

    @Override
    public final List<String> getMixins() {
        return variant.mixinsFor(MixinEnvironment.getCurrentEnvironment().getSide());
    }

    @Override public final void onLoad(String mixinPackage) {}
    @Override public final String getRefMapperConfig() { return null; }
    @Override public final boolean shouldApplyMixin(String target, String mixin) { return true; }
    @Override public final void acceptTargets(Set<String> own, Set<String> other) {}
    @Override public final void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public final void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
