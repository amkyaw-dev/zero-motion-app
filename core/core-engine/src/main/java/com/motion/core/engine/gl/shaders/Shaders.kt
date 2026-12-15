package com.motion.core.engine.gl.shaders

/**
 * Embedded shader sources. The matching `.glsl` files under this package are
 * the canonical reference and can be shipped as Android assets if shaders ever
 * need to be hot-swapped; embedding keeps the renderer free of a Context.
 */
object Shaders {

    const val FULLSCREEN_VERTEX = """#version 300 es
layout(location = 0) in vec2 aPosition;
out vec2 v_texCoord;
void main() {
    v_texCoord = aPosition * 0.5 + 0.5;
    gl_Position = vec4(aPosition, 0.0, 1.0);
}
"""

    const val COMPOSITING_FRAGMENT = """#version 300 es
precision mediump float;
in vec2 v_texCoord;
uniform sampler2D u_texture;
uniform float u_opacity;
out vec4 fragColor;
void main() {
    vec4 color = texture(u_texture, v_texCoord);
    fragColor = vec4(color.rgb, color.a * u_opacity);
}
"""

    const val BLUR_FRAGMENT = """#version 300 es
precision mediump float;
in vec2 v_texCoord;
uniform sampler2D u_texture;
uniform vec2 u_direction;
uniform float u_radius;
uniform float u_texelWidth;
uniform float u_texelHeight;
out vec4 fragColor;
void main() {
    vec2 texelSize = vec2(u_texelWidth, u_texelHeight);
    float sigma = max(u_radius, 1.0);
    float twoSigma2 = 2.0 * sigma * sigma;
    float total = 0.0;
    vec4 sum = vec4(0.0);
    int kernel = int(ceil(sigma * 2.0));
    for (int i = -kernel; i <= kernel; i++) {
        float weight = exp(-(float(i) * float(i)) / twoSigma2);
        sum += texture(u_texture, v_texCoord + u_direction * texelSize * float(i)) * weight;
        total += weight;
    }
    fragColor = sum / total;
}
"""

    const val COLOR_ADJUST_FRAGMENT = """#version 300 es
precision mediump float;
in vec2 v_texCoord;
uniform sampler2D u_texture;
uniform float u_brightness;
uniform float u_contrast;
uniform float u_saturation;
uniform float u_hue;
out vec4 fragColor;
const vec3 kLuma = vec3(0.299, 0.587, 0.114);
vec3 hsv2rgb(vec3 c) {
    vec4 K = vec4(1.0, 2.0 / 3.0, 1.0 / 3.0, 3.0);
    vec3 p = abs(fract(c.xxx + K.xyz) * 6.0 - K.www);
    return c.z * mix(K.xxx, clamp(p - K.xxx, 0.0, 1.0), c.y);
}
vec3 rgb2hsv(vec3 c) {
    vec4 K = vec4(0.0, -1.0 / 3.0, 2.0 / 3.0, -1.0);
    vec4 p = mix(vec4(c.bg, K.wz), vec4(c.gb, K.xy), step(c.b, c.g));
    vec4 q = mix(vec4(p.xyw, c.r), vec4(c.r, p.yzx), step(p.x, c.r));
    float d = q.x - min(q.w, q.y);
    float e = 1.0e-10;
    return vec3(abs(q.z + (q.w - q.y) / (6.0 * d + e)), d / (q.x + e), q.x);
}
void main() {
    vec4 color = texture(u_texture, v_texCoord);
    vec3 rgb = color.rgb + u_brightness;
    rgb = (rgb - 0.5) * (1.0 + u_contrast) + 0.5;
    float luma = dot(rgb, kLuma);
    rgb = mix(vec3(luma), rgb, 1.0 + u_saturation);
    if (abs(u_hue) > 0.001) {
        vec3 hsv = rgb2hsv(rgb);
        hsv.x = mod(hsv.x + u_hue / 360.0, 1.0);
        rgb = hsv2rgb(hsv);
    }
    fragColor = vec4(clamp(rgb, 0.0, 1.0), color.a);
}
"""

    const val GLOW_FRAGMENT = """#version 300 es
precision mediump float;
in vec2 v_texCoord;
uniform sampler2D u_baseTexture;
uniform sampler2D u_bloomTexture;
uniform float u_intensity;
out vec4 fragColor;
void main() {
    vec4 base = texture(u_baseTexture, v_texCoord);
    vec4 bloom = texture(u_bloomTexture, v_texCoord);
    vec3 glow = bloom.rgb * u_intensity;
    vec3 result = base.rgb + glow * base.a;
    fragColor = vec4(result, base.a);
}
"""

    const val MASKED_FRAGMENT = """#version 300 es
precision mediump float;
in vec2 v_texCoord;
uniform sampler2D u_texture;
uniform sampler2D u_mask;
out vec4 fragColor;
void main() {
    vec4 c = texture(u_texture, v_texCoord);
    float alpha = texture(u_mask, v_texCoord).a;
    fragColor = vec4(c.rgb, c.a * alpha);
}
"""

    const val SUBTITLE_OUTLINE_FRAGMENT = """#version 300 es
precision mediump float;
in vec2 v_texCoord;
uniform sampler2D u_texture;
uniform vec4 u_outlineColor;
uniform vec4 u_shadowColor;
uniform vec2 u_outlineSize;
uniform vec2 u_shadowOffset;
uniform float u_hasShadow;
uniform float u_hasOutline;
out vec4 fragColor;
void main() {
    fragColor = vec4(0.0);
    vec2 texel = vec2(1.0) / vec2(textureSize(u_texture, 0));
    float centerAlpha = texture(u_texture, v_texCoord).a;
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
    if (u_hasOutline > 0.5 && length(u_outlineSize) > 0.0001) {
        float d = max(u_outlineSize.x, u_outlineSize.y);
        float outlineAlpha = 0.0;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i == 0 && j == 0) continue;
                vec2 off = vec2(float(i), float(j)) * d * texel;
                outlineAlpha = max(outlineAlpha, texture(u_texture, v_texCoord + off).a);
            }
        }
        float outlineMask = clamp(outlineAlpha - centerAlpha, 0.0, 1.0);
        fragColor = mix(fragColor, u_outlineColor, u_outlineColor.a * outlineMask);
    }
    fragColor = mix(fragColor, vec4(1.0, 1.0, 1.0, 1.0), centerAlpha);
}
"""
}