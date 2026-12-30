#version 300 es
precision highp float;
in vec2 TexCoord;
in vec3 FragPos;
in vec3 Normal;
in vec3 Tangent;
in vec3 Bitangent;
uniform sampler2D u_TextureUnit;
uniform sampler2D normalMap;
uniform sampler2D metallicMap;
uniform sampler2D roughnessMap;
uniform sampler2D aoMap;
uniform int baseColorMapEnable;
uniform int normalMapEnable;
uniform int metallicMapEnable;
uniform int roughnessMapEnable;
uniform int aoMapEnable;
uniform vec3 baseColor;
uniform float metallic;
uniform float roughness;
uniform float ambientOcclusion;
uniform vec3 viewPos;
uniform int dLightNum;
uniform int pLightNum;
uniform int sLightNum;
struct DirectionalLight { vec3 color; vec3 direction; float diffuse; float specular; };
struct AmbientLight { vec3 color; };
struct PointLight {
    vec3 position; vec3 color; float constant; float linear; float quadratic;
    float diffuse; float specular;
};
struct SpotLight {
    vec3 position; vec3 direction; vec3 color;
    float cutOff; float outerCutOff; float constant; float linear; float quadratic;
    float diffuse; float specular;
};
uniform DirectionalLight dLights[4];
uniform PointLight pLights[8];
uniform SpotLight sLights[8];
uniform AmbientLight aLight;
out vec4 FragColor;

float highlight(vec3 normal, vec3 lightDirection, vec3 viewDirection,
                float normalLight, float exponent, float strength) {
    if (normalLight > 0.0) {
        vec3 halfDirection = normalize(lightDirection + viewDirection);
        return pow(max(dot(normal, halfDirection), 0.0), exponent) * strength;
    }
    return 0.0;
}

void main() {
    vec4 baseColorSample = baseColorMapEnable == 1 ? texture(u_TextureUnit, TexCoord) : vec4(1.0);
    vec3 albedo = baseColor * baseColorSample.rgb;
    vec3 normal = normalize(Normal);
    if (normalMapEnable == 1) {
        vec3 tangent = normalize(Tangent - normal * dot(normal, Tangent));
        float handedness = dot(cross(normal, tangent), Bitangent) < 0.0 ? -1.0 : 1.0;
        vec3 bitangent = normalize(cross(normal, tangent)) * handedness;
        normal = normalize(mat3(tangent, bitangent, normal) * (texture(normalMap, TexCoord).rgb * 2.0 - 1.0));
    }
    float metal = clamp(metallicMapEnable == 1 ? texture(metallicMap, TexCoord).r : metallic, 0.0, 1.0);
    float rough = clamp(roughnessMapEnable == 1 ? texture(roughnessMap, TexCoord).r : roughness, 0.04, 1.0);
    float ao = clamp(aoMapEnable == 1 ? texture(aoMap, TexCoord).r : ambientOcclusion, 0.0, 1.0);
    vec3 viewDirection = normalize(viewPos - FragPos);
    vec3 diffuseColor = albedo * (1.0 - metal);
    vec3 specularColor = mix(vec3(0.04), albedo, metal);
    // Higher roughness widens the Blinn-Phong highlight.
    float exponent = mix(128.0, 4.0, rough * rough);
    vec3 lighting = aLight.color * albedo * ao;
    for (int i = 0; i < dLightNum && i < 4; i++) {
        vec3 lightDirection = normalize(-dLights[i].direction);
        float normalLight = max(dot(normal, lightDirection), 0.0);
        float diffuse = normalLight * dLights[i].diffuse;
        float specular = highlight(normal, lightDirection, viewDirection, normalLight, exponent, dLights[i].specular);
        lighting += dLights[i].color * (diffuseColor * diffuse + specularColor * specular);
    }
    // The same attenuation and cone convention as the Phong light carriers.
    // direction points from the spotlight toward the scene; cutoffs are cosines.
    for (int i = 0; i < pLightNum && i < 8; i++) {
        vec3 offset = pLights[i].position - FragPos;
        float distanceToLight = length(offset);
        vec3 lightDirection = offset / max(distanceToLight, 0.0001);
        float normalLight = max(dot(normal, lightDirection), 0.0);
        float specular = highlight(normal, lightDirection, viewDirection, normalLight, exponent, pLights[i].specular);
        float attenuation = 1.0 / max(pLights[i].constant + pLights[i].linear * distanceToLight
            + pLights[i].quadratic * distanceToLight * distanceToLight, 0.0001);
        lighting += pLights[i].color * (diffuseColor * normalLight * pLights[i].diffuse
            + specularColor * specular) * attenuation;
    }
    for (int i = 0; i < sLightNum && i < 8; i++) {
        vec3 offset = sLights[i].position - FragPos;
        float distanceToLight = length(offset);
        vec3 lightDirection = offset / max(distanceToLight, 0.0001);
        float normalLight = max(dot(normal, lightDirection), 0.0);
        float specular = highlight(normal, lightDirection, viewDirection, normalLight, exponent, sLights[i].specular);
        float attenuation = 1.0 / max(sLights[i].constant + sLights[i].linear * distanceToLight
            + sLights[i].quadratic * distanceToLight * distanceToLight, 0.0001);
        float theta = dot(-lightDirection, normalize(sLights[i].direction));
        float cone = clamp((theta - sLights[i].outerCutOff)
            / max(sLights[i].cutOff - sLights[i].outerCutOff, 0.0001), 0.0, 1.0);
        lighting += sLights[i].color * (diffuseColor * normalLight * sLights[i].diffuse
            + specularColor * specular) * attenuation * cone;
    }
    FragColor = vec4(lighting, baseColorSample.a);
}
