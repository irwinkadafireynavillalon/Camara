precision mediump float;
varying vec2 vTextureCoord;
uniform sampler2D uTexture;
uniform vec2 uTexelSize;
uniform float uSmoothingLevel;

void main() {
    vec4 center = texture2D(uTexture, vTextureCoord);
    
    // Fast 5-tap bilateral approximation for skin smoothing
    vec4 sum = center * 4.0;
    sum += texture2D(uTexture, vTextureCoord + vec2(-uTexelSize.x, 0.0));
    sum += texture2D(uTexture, vTextureCoord + vec2(uTexelSize.x, 0.0));
    sum += texture2D(uTexture, vTextureCoord + vec2(0.0, -uTexelSize.y));
    sum += texture2D(uTexture, vTextureCoord + vec2(0.0, uTexelSize.y));
    vec4 blurred = sum / 8.0;
    
    // Protect high-contrast edges (eyes, lips)
    float diff = length(center.rgb - blurred.rgb);
    float weight = clamp(1.0 - (diff * 4.0), 0.0, 1.0);
    
    vec3 result = mix(center.rgb, blurred.rgb, weight * uSmoothingLevel);
    gl_FragColor = vec4(result, center.a);
}
