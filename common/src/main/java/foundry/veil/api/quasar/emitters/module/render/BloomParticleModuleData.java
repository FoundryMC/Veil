package foundry.veil.api.quasar.emitters.module.render;

import com.mojang.serialization.MapCodec;
import foundry.veil.api.quasar.data.ParticleModuleTypeRegistry;
import foundry.veil.api.quasar.data.module.ModuleType;
import foundry.veil.api.quasar.data.module.ParticleModuleData;
import foundry.veil.api.quasar.emitters.module.InitParticleModule;
import foundry.veil.api.quasar.particle.ParticleModuleSet;

public final class BloomParticleModuleData implements ParticleModuleData {
    public static final MapCodec<BloomParticleModuleData> CODEC = MapCodec.unit(new BloomParticleModuleData());

    @Override
    public void addModules(ParticleModuleSet.Builder builder) {
        builder.addModule((InitParticleModule) particle -> particle.getRenderData().setBloom(true));
    }

    @Override
    public ModuleType<?> getType() {
        return ParticleModuleTypeRegistry.BLOOM;
    }
}
