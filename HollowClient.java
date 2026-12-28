package dev.hollow.client;

import dev.hollow.HollowMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class HollowClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(WendigoModel.LAYER, WendigoModel::createBodyLayer);
        ParticleFactoryRegistry.getInstance().register(HollowMod.HOOFPRINT, sprites ->
                (type, level, x, y, z, yaw, unusedY, unusedZ) ->
                        new HoofprintParticle(level, x, y, z, (float) yaw, sprites));
        EntityRendererRegistry.register(HollowMod.WENDIGO, WendigoRenderer::new);
    }
}
