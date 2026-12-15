package foundry.veil.api.quasar.data.module.render;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import foundry.veil.api.client.editor.EditorAttributeProvider;
import foundry.veil.api.quasar.data.ParticleModuleTypeRegistry;
import foundry.veil.api.quasar.data.module.ModuleType;
import foundry.veil.api.quasar.data.module.ParticleModuleData;
import foundry.veil.api.quasar.emitters.module.InitParticleModule;
import foundry.veil.api.quasar.particle.ParticleModuleSet;
import imgui.ImGui;

/**
 * @since 4.6.0
 */
public final class BloomParticleModuleData implements ParticleModuleData, EditorAttributeProvider {

    public static final float DEFAULT_STRENGTH = 1.0F;
    public static final MapCodec<BloomParticleModuleData> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.FLOAT.optionalFieldOf("strength", DEFAULT_STRENGTH).forGetter(BloomParticleModuleData::strength)
    ).apply(instance, BloomParticleModuleData::new));

    private float strength;

    public BloomParticleModuleData(float strength) {
        this.strength = strength;
    }

    @Override
    public void addModules(ParticleModuleSet.Builder builder) {
        float strength = Math.max(0.0F, this.strength);
        builder.addModule((InitParticleModule) particle -> particle.getRenderData().setBloomStrength(strength));
    }

    @Override
    public ModuleType<?> getType() {
        return ParticleModuleTypeRegistry.BLOOM;
    }

    @Override
    public void renderImGuiAttributes() {
        float[] editStrength = new float[]{this.strength};
        if (ImGui.dragFloat("strength", editStrength, 0.01F, 0.0F)) {
            this.strength = Math.max(0.0F, editStrength[0]);
        }
    }

    public float strength() {
        return this.strength;
    }
}
