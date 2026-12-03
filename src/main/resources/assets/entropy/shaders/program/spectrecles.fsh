#version 150

uniform sampler2D DiffuseSampler;

in vec2 texCoord;
in vec2 oneTexel;

uniform vec2 InSize;
uniform vec2 OutSize;

uniform float UTime;
uniform float Lens;
uniform vec3 LensColor;

out vec4 fragColor;


void main() {

    if(Lens > 0.) {
        vec2 distFromCenter = texCoord - 0.5;
        vec2 aberrated = 0.25 * pow(distFromCenter, vec2(3.));

        fragColor = vec4(0., 0., 0., 1.);

        for (int i = 1; i <= 8; i++) {
            float weight = 1. / pow(2., float(i));
            fragColor.r += texture(DiffuseSampler, texCoord - float(i) * aberrated).r * weight;
            fragColor.b += texture(DiffuseSampler, texCoord + float(i) * aberrated).b * weight;
        }
        fragColor.g = texture(DiffuseSampler, texCoord).g * 0.9961;
        fragColor.rgb = mix(LensColor.rgb, fragColor.rgb, 0.95);

    }else {
        fragColor = vec4(texture(DiffuseSampler, texCoord).rgb, 1.);
    }

    float dist1 = 1. - distance(texCoord, vec2(0.25, 0.5));
    float dist2 = 1. - distance(texCoord, vec2(0.75, 0.5));
    float dist = max(dist1, dist2);
    float factor = -15. / (UTime * 1. + 1.) + 16.;
    fragColor.rgb *= clamp(factor * (dist - 0.5), 0., 1.);
}
