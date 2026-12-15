#veil:buffer veil:camera VeilCamera

#define VEIL_MAX_LIGHTS 128

#define VEIL_LIGHT_TYPE_POINT 0
#define VEIL_LIGHT_TYPE_SPOT 1
#define VEIL_LIGHT_TYPE_AREA 2
#define VEIL_LIGHT_TYPE_DIRECTIONAL 3

layout(std140) uniform VeilLightsBlock {
    ivec4 Header;
    vec4 Data[640];
} VeilLightBuffer;

struct VeilLight {
    int type;
    vec3 position;
    vec3 localPosition;
    vec3 color;
    float range;
    vec3 direction;
    vec3 right;
    vec3 up;
    float coneAngle;
    vec2 areaSize;
    float angle;
    float inscattering;
    bool occluded;
};

int veil_light_count() {
    return min(VeilLightBuffer.Header.x, VEIL_MAX_LIGHTS);
}

VeilLight veil_get_light(int index) {
    int base = index * 5;

    vec4 dataBase0 = VeilLightBuffer.Data[base];
    vec4 dataBase1 = VeilLightBuffer.Data[base + 1];
    vec4 dataBase2 = VeilLightBuffer.Data[base + 2];
    vec4 dataBase3 = VeilLightBuffer.Data[base + 3];
    vec4 dataBase4 = VeilLightBuffer.Data[base + 4];

    VeilLight light;

    light.type = int(dataBase0.w + 0.5);
    light.localPosition = dataBase0.xyz;
    light.position = dataBase0.xyz + VeilCamera.CameraPosition;
    light.color = dataBase1.xyz;
    light.range = dataBase1.w;
    light.direction = dataBase2.xyz;
    light.occluded = dataBase2.w > 0.5;
    light.coneAngle = dataBase3.x;
    light.areaSize = dataBase3.xy;
    light.angle = dataBase3.z;
    light.inscattering = dataBase3.w;
    light.right = dataBase4.xyz;
    light.up = cross(dataBase2.xyz, dataBase4.xyz);

    return light;
}

vec3 veil_light_closest_point(VeilLight light, vec3 worldPos) {
    if (light.type == VEIL_LIGHT_TYPE_AREA) {
        vec3 offset = worldPos - light.position;

        float x = clamp(dot(offset, light.right), -light.areaSize.x, light.areaSize.x);
        float y = clamp(dot(offset, light.up), -light.areaSize.y, light.areaSize.y);

        return light.position + light.right * x + light.up * y;
    }

    return light.position;
}

vec3 veil_light_direction_to(VeilLight light, vec3 worldPos) {
    if (light.type == VEIL_LIGHT_TYPE_DIRECTIONAL) {
        return -light.direction;
    }

    return normalize(veil_light_closest_point(light, worldPos) - worldPos);
}

float veil_light_distance(VeilLight light, vec3 worldPos) {
    if (light.type == VEIL_LIGHT_TYPE_DIRECTIONAL) {
        return 0.0;
    }

    return distance(veil_light_closest_point(light, worldPos), worldPos);
}

float veil_light_attenuation(VeilLight light, vec3 worldPos) {
    if (light.type == VEIL_LIGHT_TYPE_DIRECTIONAL) {
        return 1.0;
    }

    float s = veil_light_distance(light, worldPos) / max(light.range, 0.0001);

    if (s >= 1.0) {
        return 0.0;
    }

    float inv = 1.0 - s;

    return inv * inv * inv;
}

float veil_light_cone(VeilLight light, vec3 worldPos) {
    if (light.type == VEIL_LIGHT_TYPE_SPOT) {
        vec3 toPoint = worldPos - light.position;
        float len = length(toPoint);

        if (len < 0.0001) {
            return 1.0;
        }

        float a = acos(clamp(dot(toPoint / len, light.direction), -1.0, 1.0));
        float soft = max(light.angle, 0.0001);

        return 1.0 - smoothstep(light.coneAngle - soft, light.coneAngle, a);
    }

    if (light.type == VEIL_LIGHT_TYPE_AREA) {
        vec3 toPoint = worldPos - veil_light_closest_point(light, worldPos);
        float len = length(toPoint);

        if (len < 0.0001) {
            return 1.0;
        }

        float a = acos(clamp(dot(toPoint / len, light.direction), -1.0, 1.0));
        float t = clamp(a, 0.0, light.angle) / max(light.angle, 0.0001);

        return 1.0 - smoothstep(0.0, 1.0, t);
    }

    return 1.0;
}

float veil_light_intensity(VeilLight light, vec3 worldPos) {
    return veil_light_attenuation(light, worldPos) * veil_light_cone(light, worldPos);
}

vec3 veil_light_diffuse(VeilLight light, vec3 worldPos, vec3 worldNormal) {
    float intensity = veil_light_intensity(light, worldPos);

    if (intensity <= 0.0) {
        return vec3(0.0);
    }

    float ndotl = max(dot(worldNormal, veil_light_direction_to(light, worldPos)), 0.0);

    return light.color * (intensity * ndotl);
}

vec3 veil_lights_diffuse(vec3 worldPos, vec3 worldNormal) {
    vec3 total = vec3(0.0);
    int count = veil_light_count();

    for (int i = 0; i < count; i++) {
        total += veil_light_diffuse(veil_get_light(i), worldPos, worldNormal);
    }

    return total;
}
