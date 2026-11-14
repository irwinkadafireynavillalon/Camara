precision mediump float;
varying vec2 vTextureCoord;
uniform sampler2D uTexture;
uniform float uBoost; // 0.0 to 1.0

void main() {
    vec4 color = texture2D(uTexture, vTextureCoord);
    
    // Zero-DCE recursive quadratic light curve approximation
    // LE(I) = I + alpha * I * (1.0 - I)
    vec3 le1 = color.rgb + (uBoost * 0.8) * color.rgb * (vec3(1.0) - color.rgb);
    vec3 le2 = le1 + (uBoost * 0.6) * le1 * (vec3(1.0) - le1);
    
    gl_FragColor = vec4(clamp(le2, 0.0, 1.0), color.a);
}
