#version 150

uniform sampler2D DiffuseSampler;
uniform float Time;
uniform float GlitchIntensity;
uniform float SepiaIntensity;
uniform float CyberBloom;
uniform float ThunderFlash;
uniform vec3 TintColor;

in vec2 texCoord;
out vec4 fragColor;

float rand(vec2 co) {
    return fract(sin(dot(co.xy, vec2(12.9898, 78.233))) * 43758.5453);
}

void main() {
    vec2 uv = texCoord;

    // Shanghai 2099 VHS Glitch horizontal displacement
    if (GlitchIntensity > 0.01) {
        float lineNoise = rand(vec2(floor(uv.y * 90.0), floor(Time * 18.0)));
        if (lineNoise > (1.0 - GlitchIntensity * 0.25)) {
            uv.x += (rand(vec2(Time, uv.y)) - 0.5) * 0.04 * GlitchIntensity;
        }
    }

    // Chromatic aberration for Cyber/Time Jump
    float ca = GlitchIntensity * 0.006 + CyberBloom * 0.002;
    float r = texture(DiffuseSampler, uv + vec2(ca, 0.0)).r;
    float g = texture(DiffuseSampler, uv).g;
    float b = texture(DiffuseSampler, uv - vec2(ca, 0.0)).b;
    vec3 col = vec3(r, g, b);

    // Sepia / vintage film grade for Scythian & 1914 eras
    if (SepiaIntensity > 0.01) {
        vec3 sepia = vec3(
            dot(col, vec3(0.393, 0.769, 0.189)),
            dot(col, vec3(0.349, 0.686, 0.168)),
            dot(col, vec3(0.272, 0.534, 0.131))
        );
        col = mix(col, sepia, SepiaIntensity);
    }

    // Cyberpunk neon bloom & subtle scanlines
    if (CyberBloom > 0.01) {
        float scan = sin(uv.y * 650.0 + Time * 10.0) * 0.025 * CyberBloom;
        float luma = dot(col, vec3(0.299, 0.587, 0.114));
        vec3 neon = mix(vec3(0.0, 0.9, 1.0), vec3(0.95, 0.15, 0.85), uv.x);
        col += neon * smoothstep(0.65, 1.0, luma) * 0.35 * CyberBloom;
        col -= scan;
    }

    // Era tint & vignette
    col *= mix(vec3(1.0), TintColor, 0.28);
    float dist = distance(uv, vec2(0.5));
    col *= smoothstep(0.98, 0.35, dist * 0.85);

    // Thunder Rift lightning flash
    col = mix(col, vec3(1.0, 0.94, 1.0), clamp(ThunderFlash, 0.0, 0.85));

    fragColor = vec4(col, 1.0);
}
