// Subtitle outline + shadow shader.
//
// Renders a glyph texture with an offset dark "ink" pass behind the bright
// fill. The ink is drawn by sampling the alpha channel offset by the outline
// radius; this keeps everything in one draw call.

#version 300 es
precision mediump float;

in vec2 v_texCoord;
uniform sampler2D u_texture;
uniform vec4 u_outlineColor;
uniform vec4 u_shadowColor;
uniform vec2 u_outlineSize;   // in texel space
uniform vec2 u_shadowOffset;  // in texel space
uniform float u_hasShadow;    // 0 or 1
uniform float u_hasOutline;   // 0 or 1

out vec4 fragColor;

void main() {
    fragColor = vec4(0.0);
    vec2 texel = vec2(1.0) / vec2(textureSize(u_texture, 0));
    float centerAlpha = texture(u_texture, v_texCoord).a;

    // Shadow pass: 4-tap offset sample, drawn first (behind).
    if (u_hasShadow > 0.5) {
        float shadowAlpha = 0.0;
        shadowAlpha += texture(u_texture, v_texCoord + u_shadowOffset * texel).a;
        shadowAlpha += texture(u_texture, v_texCoord - u_shadowOffset * texel).a;
        shadowAlpha += texture(u_texture, v_texCoord + vec2(u_shadowOffset.x, -u_shadowOffset.y) * texel).a;
        shadowAlpha += texture(u_texture, v_texCoord + vec2(-u_shadowOffset.x, u_shadowOffset.y) * texel).a;
        shadowAlpha = clamp(shadowAlpha * 0.5, 0.0, 1.0);

        float shadowMask = clamp(shadowAlpha - centerAlpha, 0.0, 1.0);
        fragColor = mix(fragColor, u_shadowColor, u_shadowColor.a * shadowMask);
    }

    // Outline pass: alpha dilated by u_outlineSize.
    if (u_hasOutline > 0.5 && length(u_outlineSize) > 0.0001) {
        float d = max(u_outlineSize.x, u_outlineSize.y);
        float outlineAlpha = 0.0;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i == 0 && j == 0) continue;
                vec2 off = vec2(float(i), float(j)) * d * texel;
                // bias toward the dominant axis for a chunky, readable outline
                vec2 dir = u_outlineSize;
                off *= normalize(max(vec2(0.0001), dir));
                outlineAlpha = max(outlineAlpha, texture(u_texture, v_texCoord + off).a);
            }
        }
        float outlineMask = clamp(outlineAlpha - centerAlpha, 0.0, 1.0);
        fragColor = mix(fragColor, u_outlineColor, u_outlineColor.a * outlineMask);
    }

    // Fill pass: crisp foreground text.
    fragColor = mix(fragColor, vec4(1.0, 1.0, 1.0, 1.0), centerAlpha);
}