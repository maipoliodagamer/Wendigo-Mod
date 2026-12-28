package dev.hollow.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.hollow.HollowMod;
import dev.hollow.Wendigo;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class WendigoRenderer extends MobRenderer<Wendigo, WendigoModel> {
    private static final ResourceLocation SKIN = HollowMod.id("textures/entity/wendigo.png");
    private static final RenderType EYES = RenderType.eyes(HollowMod.id("textures/entity/wendigo_eyes.png"));

    public WendigoRenderer(EntityRendererProvider.Context context) {
        super(context, new WendigoModel(context.bakeLayer(WendigoModel.LAYER)), 0.8f);
        addLayer(new EyesLayer<Wendigo, WendigoModel>(this) {
            @Override public RenderType renderType() { return EYES; }
        });
    }

    @Override
    protected void scale(Wendigo entity, PoseStack pose, float partialTick) {
        pose.scale(1.25f, 1.25f, 1.25f);
    }

    @Override
    public ResourceLocation getTextureLocation(Wendigo entity) { return SKIN; }
}
