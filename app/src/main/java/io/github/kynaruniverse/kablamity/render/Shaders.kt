package io.github.kynaruniverse.kablamity.render

/** 9.2 contract uniforms. AGSL rule D-032: no half-literal suffixes, ever. */
object Shaders {
    const val SUNSET_HOLO = """
        uniform float2 iResolution;
        uniform float2 iTilt;
        uniform float iTime;
        uniform float iIntensity;
        uniform float iAngle;
        uniform float iScale;
        uniform float iSparkle;
        uniform float iSeed;

        float hash21(float2 p) {
            p = fract(p * float2(123.34, 456.21));
            p += dot(p, p + 45.32);
            return fract(p.x * p.y);
        }

        float3 ramp(float t) {
            float3 c = float3(0.078, 0.071, 0.227);
            c = mix(c, float3(0.169, 0.165, 0.478), clamp(t, 0.0, 0.0 + 1.0));
            c = mix(c, float3(0.416, 0.247, 0.710), clamp(t - 1.0, 0.0, 1.0));
            c = mix(c, float3(0.761, 0.212, 0.561), clamp(t - 2.0, 0.0, 1.0));
            c = mix(c, float3(1.000, 0.239, 0.545), clamp(t - 3.0, 0.0, 1.0));
            c = mix(c, float3(1.000, 0.435, 0.369), clamp(t - 4.0, 0.0, 1.0));
            c = mix(c, float3(1.000, 0.604, 0.235), clamp(t - 5.0, 0.0, 1.0));
            c = mix(c, float3(1.000, 0.784, 0.341), clamp(t - 6.0, 0.0, 1.0));
            return c;
        }

        half4 main(float2 coord) {
            float2 uv = coord / iResolution;
            float a = iAngle * 0.0174533;
            float2 dir = float2(cos(a), sin(a));
            float band = dot(uv - 0.5, dir) * iScale;
            band += iTilt.x * 0.6 + iTilt.y * 0.35;
            band += 0.05 * sin(iTime * 0.9 + uv.y * 6.28318);
            float t = fract(band * 0.5 + 0.5) * 7.0;
            float3 col = ramp(t);
            float2 gp = floor(coord / 3.0);
            float h = hash21(gp + iSeed);
            float spark = step(1.0 - iSparkle * 0.2, h) * (0.5 + 0.5 * sin(iTime * 3.0 + h * 40.0));
            col += spark * iSparkle * 0.6;
            return half4(col, 1.0);
        }
    """
}