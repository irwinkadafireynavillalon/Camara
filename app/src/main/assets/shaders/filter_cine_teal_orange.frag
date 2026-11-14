precision mediump float;
varying vec2 vTextureCoord;
uniform sampler2D uTexture;
uniform float uIntensity;

void main() {
    vec4 color = texture2D(uTexture, vTextureCoord);
    float luma = dot(color.rgb, vec3(0.299, 0.587, 0.114));
    
    // Shadows into Teal, Highlights into Warm Orange
    vec3 teal = vec3(0.05, 0.45, 0.55);
    vec3 orange = vec3(1.0, 0.65, 0.35);
    vec3 graded = mix(teal * luma * 1.5, orange, smoothstep(0.3, 0.85, luma));
    
    gl_FragColor = vec4(mix(color.rgb, graded, uIntensity), color.a);
}
