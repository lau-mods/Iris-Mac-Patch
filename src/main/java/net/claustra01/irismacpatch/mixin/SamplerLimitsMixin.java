package net.claustra01.irismacpatch.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.platform.GlStateManager;
import net.claustra01.irismacpatch.IrisMacPatch;
import org.lwjgl.opengl.GL20;
import org.lwjgl.system.Platform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.irisshaders.iris.gl.sampler.SamplerLimits", remap = false)
public abstract class SamplerLimitsMixin {
    @ModifyExpressionValue(method = "<init>()V", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/platform/GlStateManager;_getInteger(I)I", ordinal = 0))
    private int irismacpatch$extendTextureUnits(int original) {
        if (Platform.get() != Platform.MACOSX) return original;
        return IrisMacPatch.allocationLimit(original,
                GlStateManager._getInteger(GL20.GL_MAX_COMBINED_TEXTURE_IMAGE_UNITS));
    }
}
