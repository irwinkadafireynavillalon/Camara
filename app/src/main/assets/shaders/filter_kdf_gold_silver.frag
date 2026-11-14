precision mediump float;
varying vec2 vTextureCoord;
uniform sampler2D uTexture;
uniform float uIntensity;

void main() {
    vec4 color = texture2D(uTexture, vTextureCoord);
    float luma = dot(color.rgb, vec3(0.299, 0.587, 0.114));
    
    // KDF Bimetallic: Gold in mid-highlights, Platinum Silver in specular reflections
    vec3 gold = vec3(0.92, 0.76, 0.38);
    vec3 silver = vec3(0.85, 0.88, 0.92);
    
    vec3 bimetal = mix(gold * (luma + 0.1), silver * 1.05, smoothstep(0.6, 0.95, luma));
    vec3 result = mix(color.rgb, bimetal, uIntensity * 0.75);
    
    gl_FragColor = vec4(result, color.a);
}
