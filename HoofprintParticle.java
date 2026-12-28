package dev.hollow.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;

/** A print lying flat on the ground for one minute. */
public class HoofprintParticle extends TextureSheetParticle {
    private final float yaw;

    HoofprintParticle(ClientLevel level, double x, double y, double z, float yaw, SpriteSet sprites) {
        super(level, x, y, z);
        this.yaw = yaw;
        this.lifetime = 1200;
        this.quadSize = 0.22f;
        this.gravity = 0;
        this.hasPhysics = false;
        setParticleSpeed(0, 0, 0);
        pickSprite(sprites);
    }

    @Override
    public FacingCameraMode getFacingCameraMode() {
        return (rotation, camera, partialTick) -> rotation.rotationY(yaw).rotateX(-Mth.HALF_PI);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
