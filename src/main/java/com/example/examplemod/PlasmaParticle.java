package com.example.examplemod;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

public final class PlasmaParticle extends TextureSheetParticle {
    private final float initialSize;

    private PlasmaParticle(ClientLevel level, double x, double y, double z,
                           double vx, double vy, double vz, SpriteSet sprites) {
        super(level, x, y, z);

        this.xd = vx;
        this.yd = vy;
        this.zd = vz;
        this.gravity = 0.0F;
        this.friction = 0.88F;
        this.hasPhysics = false;
        this.lifetime = 6 + this.random.nextInt(5);
        this.initialSize = 0.09F + this.random.nextFloat() * 0.07F;
        this.quadSize = this.initialSize;
        this.pickSprite(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.isAlive()) return;
        float progress = Math.min(1.0F, (float) this.age / this.lifetime);
        this.quadSize = initialSize * (1.0F - 0.70F * progress);
        this.alpha = 1.0F - progress * progress;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public int getLightColor(float partialTick) {
        return 0xF000F0;
    }

    public static final class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z,
                                       double vx, double vy, double vz) {
            return new PlasmaParticle(level, x, y, z, vx, vy, vz, sprites);
        }
    }
}
