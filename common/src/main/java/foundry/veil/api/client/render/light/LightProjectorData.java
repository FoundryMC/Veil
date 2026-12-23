package foundry.veil.api.client.render.light;

import foundry.veil.Veil;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector4f;
import org.joml.Vector4fc;

/**
 * Allows a light to project a texture into the world.
 *
 * @author Neddslayer
 * @since 4.7.0
 */
public interface LightProjectorData {

    ResourceLocation PROJECTION_ATLAS = Veil.veilPath("textures/atlas/light_projection.png");

    @Nullable
    ResourceLocation getTextureLocation();

    Vector4fc getTextureUV();
}
