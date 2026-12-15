// Additive glow: takes a blurred bloom texture and adds it to the base, then
// applies threshold + intensity.

#version 300 es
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