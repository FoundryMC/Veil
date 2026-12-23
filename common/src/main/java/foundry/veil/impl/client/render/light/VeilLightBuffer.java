package foundry.veil.impl.client.render.light;

import foundry.veil.api.client.render.VeilRenderSystem;
import foundry.veil.api.client.render.light.DDALightData;
import foundry.veil.api.client.render.light.data.AreaLightData;
import foundry.veil.api.client.render.light.data.DirectionalLightData;
import foundry.veil.api.client.render.light.data.LightData;
import foundry.veil.api.client.render.light.data.PointLightData;
import foundry.veil.api.client.render.light.data.SpotLightData;
import foundry.veil.api.client.render.light.renderer.LightRenderHandle;
import foundry.veil.api.client.render.light.renderer.LightRenderer;
import foundry.veil.api.client.render.light.renderer.LightTypeRenderer;
import foundry.veil.api.client.render.shader.block.ShaderBlock;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * @since 4.6.0
 */
@ApiStatus.Internal
public final class VeilLightBuffer {
    public static final int MAX_LIGHTS = 128;
    public static final int VECS_PER_LIGHT = 5;

    public static final int TYPE_POINT = 0;
    public static final int TYPE_SPOT = 1;
    public static final int TYPE_AREA = 2;
    public static final int TYPE_DIRECTIONAL = 3;

    public static final String BLOCK_NAME = "VeilLightsBlock";

    private static final int HEADER_SIZE = 16;
    private static final int LIGHT_SIZE = VECS_PER_LIGHT * 16;
    private static final int BUFFER_SIZE = HEADER_SIZE + MAX_LIGHTS * LIGHT_SIZE;

    private static final VeilLightBuffer INSTANCE = new VeilLightBuffer();

    private final List<Candidate> candidates = new ArrayList<>();

    private final Vector3f temp = new Vector3f();
    private final Vector3f forward = new Vector3f();
    private final Vector3f right = new Vector3f();

    private @Nullable ShaderBlock<VeilLightBuffer> block;

    private int count;
    private double cameraX;
    private double cameraY;
    private double cameraZ;

    private VeilLightBuffer() {}

    public static void update(LightRenderer lightRenderer, double cameraX, double cameraY, double cameraZ) {
        INSTANCE.updateInternal(lightRenderer, cameraX, cameraY, cameraZ);
    }

    public static void close() {
        INSTANCE.free();
    }

    private void updateInternal(LightRenderer lightRenderer, double cameraX, double cameraY, double cameraZ) {
        if (this.block == null) {
            this.block = ShaderBlock.withSize(ShaderBlock.BufferBinding.UNIFORM, BUFFER_SIZE, VeilLightBuffer::write);
        }

        this.cameraX = cameraX;
        this.cameraY = cameraY;
        this.cameraZ = cameraZ;

        this.candidates.clear();
        for (LightTypeRenderer<?> renderer : lightRenderer.getRenderers().values()) {
            for (LightRenderHandle<?> handle : renderer.getLights()) {
                LightData light = handle.getLightData();
                int type = getType(light);

                if (type == -1) {
                    continue;
                }

                double distance = 0.0;

                if (type != TYPE_DIRECTIONAL) {
                    double dx = getX(light) - cameraX;
                    double dy = getY(light) - cameraY;
                    double dz = getZ(light) - cameraZ;
                    
                    distance = dx * dx + dy * dy + dz * dz;
                }

                this.candidates.add(new Candidate(light, type, distance));
            }
        }

        this.candidates.sort(Comparator.comparingDouble(Candidate::distanceSq));
        this.count = Math.min(this.candidates.size(), MAX_LIGHTS);

        this.block.set(this);
        VeilRenderSystem.bind(BLOCK_NAME, this.block);
    }

    private void free() {
        if (this.block != null) {
            this.block.free();
            this.block = null;
        }

        this.candidates.clear();
    }

    private static int getType(LightData light) {
        if (light instanceof PointLightData) {
            return TYPE_POINT;
        }

        if (light instanceof SpotLightData) {
            return TYPE_SPOT;
        }

        if (light instanceof AreaLightData) {
            return TYPE_AREA;
        }

        if (light instanceof DirectionalLightData) {
            return TYPE_DIRECTIONAL;
        }

        return -1;
    }

    private static double getX(LightData light) {
        return switch (light) {
            case PointLightData point -> point.getPosition().x();
            case SpotLightData spot -> spot.getPosition().x();
            case AreaLightData area -> area.getPosition().x();

            default -> 0.0;
        };
    }

    private static double getY(LightData light) {
        return switch (light) {
            case PointLightData point -> point.getPosition().y();
            case SpotLightData spot -> spot.getPosition().y();
            case AreaLightData area -> area.getPosition().y();

            default -> 0.0;
        };
    }

    private static double getZ(LightData light) {
        return switch (light) {
            case PointLightData point -> point.getPosition().z();
            case SpotLightData spot -> spot.getPosition().z();
            case AreaLightData area -> area.getPosition().z();

            default -> 0.0;
        };
    }

    private static void write(VeilLightBuffer value, ByteBuffer buffer) {
        buffer.putInt(0, value.count);

        for (int i = 0; i < value.count; i++) {
            value.writeLight(value.candidates.get(i), buffer, HEADER_SIZE + i * LIGHT_SIZE);
        }
    }

    private void writeLight(Candidate candidate, ByteBuffer buffer, int offset) {
        LightData light = candidate.light;
        int type = candidate.type;

        float posX = 0.0F;
        float posY = 0.0F;
        float posZ = 0.0F;
        float range = 0.0F;
        float dirX = 0.0F;
        float dirY = 0.0F;
        float dirZ = 1.0F;
        float rightX = 1.0F;
        float rightY = 0.0F;
        float rightZ = 0.0F;
        float sizeX = 0.0F;
        float sizeY = 0.0F;
        float angle = 0.0F;
        float inscattering = 0.0F;
        boolean occluded = light instanceof DDALightData dda && dda.isOcclusionEnabled();

        switch (light) {
            case PointLightData point -> {
                posX = (float) (point.getPosition().x() - this.cameraX);
                posY = (float) (point.getPosition().y() - this.cameraY);
                posZ = (float) (point.getPosition().z() - this.cameraZ);

                range = point.getRadius();

                inscattering = point.getInscatteringStrength();
            }

            case SpotLightData spot -> {
                posX = (float) (spot.getPosition().x() - this.cameraX);
                posY = (float) (spot.getPosition().y() - this.cameraY);
                posZ = (float) (spot.getPosition().z() - this.cameraZ);

                range = spot.getDistance();

                sizeX = sizeY = spot.getSize();

                angle = spot.getAngle();

                inscattering = spot.getInscatteringStrength();

                this.axes(spot.getOrientation());

                dirX = this.forward.x;
                dirY = this.forward.y;
                dirZ = this.forward.z;

                rightX = this.right.x;
                rightY = this.right.y;
                rightZ = this.right.z;
            }

            case AreaLightData area -> {
                posX = (float) (area.getPosition().x() - this.cameraX);
                posY = (float) (area.getPosition().y() - this.cameraY);
                posZ = (float) (area.getPosition().z() - this.cameraZ);

                range = area.getDistance();

                sizeX = area.getSize().x();
                sizeY = area.getSize().y();

                angle = area.getAngle();

                inscattering = area.getInscatteringStrength();

                this.axes(area.getOrientation());

                dirX = this.forward.x;
                dirY = this.forward.y;
                dirZ = this.forward.z;

                rightX = this.right.x;
                rightY = this.right.y;
                rightZ = this.right.z;
            }

            case DirectionalLightData directional -> {
                Vector3f direction = directional.getDirection().normalize(this.temp);

                dirX = direction.x;
                dirY = direction.y;
                dirZ = direction.z;
            }

            default -> {}
        }

        float brightness = light.getBrightness();

        buffer.putFloat(offset, posX);
        buffer.putFloat(offset + 4, posY);
        buffer.putFloat(offset + 8, posZ);
        buffer.putFloat(offset + 12, type);

        buffer.putFloat(offset + 16, light.getColor().red() * brightness);
        buffer.putFloat(offset + 20, light.getColor().green() * brightness);
        buffer.putFloat(offset + 24, light.getColor().blue() * brightness);
        buffer.putFloat(offset + 28, range);

        buffer.putFloat(offset + 32, dirX);
        buffer.putFloat(offset + 36, dirY);
        buffer.putFloat(offset + 40, dirZ);
        buffer.putFloat(offset + 44, occluded ? 1.0F : 0.0F);

        buffer.putFloat(offset + 48, sizeX);
        buffer.putFloat(offset + 52, sizeY);
        buffer.putFloat(offset + 56, angle);
        buffer.putFloat(offset + 60, inscattering);

        buffer.putFloat(offset + 64, rightX);
        buffer.putFloat(offset + 68, rightY);
        buffer.putFloat(offset + 72, rightZ);
        buffer.putFloat(offset + 76, 0.0F);
    }

    private void axes(Quaternionfc orientation) {
        orientation.transformInverse(0.0F, 0.0F, 1.0F, this.forward);
        orientation.transformInverse(1.0F, 0.0F, 0.0F, this.right);
    }

    private record Candidate(LightData light, int type, double distanceSq) {}
}
