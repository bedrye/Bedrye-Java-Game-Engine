#section vertex
#version 330 core
layout (location=0) in vec3 ShPos;
layout (location=1) in vec4 ShColor;
layout (location=2) in vec2 ShTextureCoords;
layout (location=3) in vec3 ShVertexNormal;

uniform mat4 projectionMatrix;
uniform mat4 modelMatrix;
uniform mat4 viewMatrix;
uniform mat4 lightSpaceMatrix;

out vec4 fColor;
out vec2 fTextureCoords;
out vec3 fVertexNormal;
out vec3 fVertexPos;
out vec4 fFragPosLightSpace;

void main()
{
        fColor = ShColor;
        fTextureCoords = ShTextureCoords;

        vec4 worldPos = modelMatrix * vec4(ShPos, 1.0);
        fVertexPos = worldPos.xyz;
        fVertexNormal = normalize(mat3(transpose(inverse(modelMatrix))) * ShVertexNormal);
        fFragPosLightSpace = lightSpaceMatrix * worldPos;

        gl_Position = projectionMatrix * viewMatrix * worldPos;
}

#section fragment
#version 330 core

struct DirectionalLight
{
        vec3 colour;
        vec3 position;
        float intensity;
};

struct Material
{
        vec4 ambient;
        vec4 diffuse;
        vec4 specular;
        int hasTexture;
        float reflectance;
};

uniform sampler2D texttr;
uniform sampler2D shadowMap;
uniform vec3 ambientLight;
uniform float specularPower;
uniform Material material;
uniform DirectionalLight directionalLight;
uniform vec3 camera_pos;

vec4 ambientC;
vec4 diffuseC;
vec4 speculrC;

in vec4 fColor;
in vec2 fTextureCoords;
in vec3 fVertexNormal;
in vec3 fVertexPos;
in vec4 fFragPosLightSpace;

out vec4 color;

void setupColours(Material material, vec2 textCoord)
{
        if (material.hasTexture == 1) {
                ambientC = texture(texttr, textCoord);
                diffuseC = ambientC;
                speculrC = ambientC;
        }
        else {
                ambientC = material.ambient;
                diffuseC = material.diffuse;
                speculrC = material.specular;
        }
}

float calcShadow(vec4 fragPosLightSpace, vec3 normal, vec3 toLightDir)
{
        // Perspective divide to get NDC in [-1, 1]
        vec3 projCoords = fragPosLightSpace.xyz / fragPosLightSpace.w;

        // Transform from [-1, 1] to [0, 1] for depth texture lookup
        projCoords = projCoords * 0.5 + 0.5;

        // Outside the light's far plane or frustum -> no shadow
        if (projCoords.z > 1.0 || projCoords.x < 0.0 || projCoords.x > 1.0 || projCoords.y < 0.0 || projCoords.y > 1.0) {
                return 0.0;
        }

        float currentDepth = projCoords.z;

        // Slope-scaled bias helps prevent shadow acne on angled surfaces
        float bias = max(0.005 * (1.0 - dot(normal, toLightDir)), 0.0005);

        // 3x3 PCF for smoother shadow borders
        float shadow = 0.0;
        vec2 texelSize = 1.0 / vec2(textureSize(shadowMap, 0));
        for (int x = -1; x <= 1; ++x) {
                for (int y = -1; y <= 1; ++y) {
                        float pcfDepth = texture(shadowMap, projCoords.xy + vec2(x, y) * texelSize).r;
                        shadow += (currentDepth - bias > pcfDepth) ? 1.0 : 0.0;
                }
        }
        shadow /= 9.0;

        return shadow;
}

vec4 calcDirLight(vec3 light_colour, float light_intensity, vec3 position, vec3 to_light_dir, vec3 normal, float shadow)
{
        vec4 diffuseColour = vec4(0.0);
        vec4 specColour = vec4(0.0);

        float diffuseFactor = max(dot(normal, to_light_dir), 0.0);
        diffuseColour = diffuseC * vec4(light_colour, 1.0) * light_intensity * diffuseFactor;

        vec3 camera_direction = normalize(camera_pos - position);
        vec3 from_light_dir = -to_light_dir;
        vec3 reflected_light = normalize(reflect(from_light_dir, normal));
        float specularFactor = max(dot(camera_direction, reflected_light), 0.0);
        specularFactor = pow(specularFactor, specularPower);
        specColour = speculrC * light_intensity * specularFactor * material.reflectance * vec4(light_colour, 1.0);

        // Ambient stays lit; diffuse and specular are attenuated in shadow
        return (1.0 - shadow) * (diffuseColour + specColour);
}

vec4 calcDirectionalLight(DirectionalLight light, vec3 position, vec3 normal, float shadow)
{
        return calcDirLight(light.colour, light.intensity, position, normalize(light.position), normal, shadow);
}

void main()
{
        setupColours(material, fTextureCoords);

        vec3 normal = normalize(fVertexNormal);
        vec3 toLightDir = normalize(directionalLight.position);
        float shadow = calcShadow(fFragPosLightSpace, normal, toLightDir);

        vec4 diffuseSpecularComp = calcDirectionalLight(directionalLight, fVertexPos, normal, shadow);

        color = ambientC * vec4(ambientLight, 1.0) + diffuseSpecularComp;
}