package dev.hollow.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.hollow.client.HollowClient;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public class FogMixin {
    @Inject(method = "setupFog", at = @At("TAIL"))
    private static void hollow$huntFog(Camera camera, FogRenderer.FogMode mode, float far,
            boolean thick, float partialTick, CallbackInfo info) {
        float fog = HollowClient.fog;
        if (fog <= 0 || camera.getFluidInCamera() != FogType.NONE) return;
        RenderSystem.setShaderFogStart(Mth.lerp(fog, RenderSystem.getShaderFogStart(), 2f));
        RenderSystem.setShaderFogEnd(Mth.lerp(fog, RenderSystem.getShaderFogEnd(), 24f));
    }
}
