package dev.hollow.client;

import dev.hollow.HollowMod;
import dev.hollow.Wendigo;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class HollowClient implements ClientModInitializer {
    /** 0 is clear, 1 is full fog. */
    public static float fog;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.level == null || client.player == null) {
                fog = 0;
                return;
            }
            boolean hunted = false;
            for (Entity entity : client.level.entitiesForRendering()) {
                if (entity instanceof Wendigo w && w.isAlive() && w.isHunting()
                        && w.distanceToSqr(client.player) < 64 * 64) hunted = true;
            }
            fog = Mth.clamp(fog + (hunted ? 0.025f : -0.01f), 0f, 1f);
        });
        EntityModelLayerRegistry.registerModelLayer(WendigoModel.LAYER, WendigoModel::createBodyLayer);
        ParticleFactoryRegistry.getInstance().register(HollowMod.HOOFPRINT, sprites ->
                (type, level, x, y, z, yaw, unusedY, unusedZ) ->
                        new HoofprintParticle(level, x, y, z, (float) yaw, sprites));
        EntityRendererRegistry.register(HollowMod.WENDIGO, WendigoRenderer::new);
    }
}
