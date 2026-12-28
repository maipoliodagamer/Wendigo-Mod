package dev.hollow.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** A print pressed flat on the ground for 30 seconds. */
public class HoofprintParticle extends TextureSheetParticle {
    private final float yaw;

    HoofprintParticle(ClientLevel level, double x, double y, double z, float yaw, SpriteSet sprites) {
        super(level, x, y, z);
        this.yaw = yaw;
        this.lifetime = 600;
        this.quadSize = 0.22f;
        this.gravity = 0;
        this.hasPhysics = false;
        setParticleSpeed(0, 0, 0);
        pickSprite(sprites);
    }

    /** Builds the quad flat in the world, so the camera never turns it. */
    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTick) {
        Vec3 cam = camera.getPosition();
        float px = (float) (x - cam.x), py = (float) (y - cam.y), pz = (float) (z - cam.z);
        float fx = Mth.sin(yaw) * quadSize, fz = Mth.cos(yaw) * quadSize;
        float fade = Mth.clamp((lifetime - age) / 100f, 0f, 1f); // fades over the last 5 seconds
        int light = getLightColor(partialTick);
        float[][] corners = {
                {-1, 1, getU0(), getV0()}, {-1, -1, getU0(), getV1()},
                {1, -1, getU1(), getV1()}, {1, 1, getU1(), getV0()}};
        for (float[] c : corners) {
            // c[0] is right, c[1] is forward
            buffer.addVertex(px - c[0] * fz + c[1] * fx, py, pz + c[0] * fx + c[1] * fz)
                    .setUv(c[2], c[3])
                    .setColor(rCol, gCol, bCol, alpha * fade)
                    .setLight(light);
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
