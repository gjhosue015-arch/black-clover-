package com.example.blackclover.client.render;

import com.example.blackclover.grimoire.GrimoireTier;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import java.util.Random;

/** Client-only aura emitter. Per-tier motion/particle family keeps the five identities distinct. */
public final class AuraParticles {
    public static void emit(LivingEntity entity, GrimoireTier tier, float partialTick) {
        Level level = entity.level();
        if (!level.isClientSide || entity.tickCount % 2 != 0) return;
        Random random = entity.getRandom();
        double x = entity.getX() + (random.nextDouble() - .5) * .8;
        double y = entity.getY() + 1.35 + random.nextDouble() * .35;
        double z = entity.getZ() + (random.nextDouble() - .5) * .8;
        switch (tier) {
            case ONE -> level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 0, .045 + random.nextDouble()*.04, 0);
            case TWO -> level.addParticle(ParticleTypes.END_ROD, x, y, z, (random.nextDouble()-.5)*.025, .025, (random.nextDouble()-.5)*.025);
            case THREE -> level.addParticle(ParticleTypes.HAPPY_VILLAGER, x, y, z, 0, .025, 0);
            case FOUR -> level.addParticle(ParticleTypes.WAX_ON, x, y, z, 0, .035, 0);
            case FIVE -> level.addParticle(ParticleTypes.CRIMSON_SPORE, x, y, z, (random.nextDouble()-.5)*.04, .015, (random.nextDouble()-.5)*.04);
        }
    }
    private AuraParticles() {}
}
