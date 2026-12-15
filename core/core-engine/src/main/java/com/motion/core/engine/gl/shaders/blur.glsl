// Two-pass separable Gaussian blur (fragment stage). The vertex stage only
// passes UVs; the blur direction/size arrive as uniforms.

#version 300 es
precision mediump float;

in vec2 v_texCoord;
uniform sampler2D u_texture;
uniform vec2 u_direction; // e.g. (1,0) horizontal pass / (0,1) vertical
uniform float u_radius;   // in texels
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