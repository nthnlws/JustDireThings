package com.direwolf20.justdirethings.client.particles;

import com.direwolf20.justdirethings.client.particles.alwaysvisibleparticle.AlwaysVisibleParticle;
import com.direwolf20.justdirethings.client.particles.glitterparticle.GlitterParticleType;
import com.direwolf20.justdirethings.client.particles.gooexplodeparticle.GooExplodeParticle;
import com.direwolf20.justdirethings.client.particles.itemparticle.ItemFlowParticle;
import com.direwolf20.justdirethings.client.particles.paradoxparticle.ParadoxParticle;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;

public class ParticleRenderDispatcher {
    public static void registerProviders() {
        ParticleProviderRegistry registry = ParticleProviderRegistry.getInstance();
        registry.register(ModParticles.GOOEXPLODEPARTICLE.get(), GooExplodeParticle.FACTORY);
        registry.register(ModParticles.ITEMFLOWPARTICLE.get(), ItemFlowParticle.FACTORY);
        registry.register(ModParticles.ALWAYSVISIBLEPARTICLE.get(), AlwaysVisibleParticle.FACTORY);
        registry.register(ModParticles.GLITTERPARTICLE.get(), GlitterParticleType.FACTORY::new);
        registry.register(ModParticles.PARADOXPARTICLE.get(), ParadoxParticle.FACTORY);
    }
}
