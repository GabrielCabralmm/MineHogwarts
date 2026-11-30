package com.gabriel.hogwartsmod.client.trace;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class TracePatterns {
    public static final int SAMPLES = 100;
    private static final Map<String, float[][]> PATTERNS = new HashMap<>();

    static {
        PATTERNS.put("lumos", new Path(0.5f, 0.92f).line(0.5f, 0.44f).arc(0.5f, 0.29f, 0.15f, 90, -360).build());
        PATTERNS.put("protego", new Path(0.14f, 0.62f).arc(0.5f, 0.62f, 0.36f, 180, 180).line(0.5f, 0.94f).build());
        PATTERNS.put("expelliarmus", new Path(0.16f, 0.2f).line(0.82f, 0.36f).line(0.2f, 0.62f).line(0.86f, 0.84f).build());
        PATTERNS.put("stupefy", new Path(0.64f, 0.07f).line(0.3f, 0.52f).line(0.64f, 0.47f).line(0.34f, 0.94f).build());
        PATTERNS.put("accio", spiral());
        PATTERNS.put("incendio", flame());
        PATTERNS.put("arresto_momentum", wave());
        PATTERNS.put("aparatacao", vortex());
        PATTERNS.put("wingardium_leviosa", new Path(0.1f, 0.6f).arc(0.3f, 0.6f, 0.2f, 180, 180).arc(0.66f, 0.6f, 0.16f, 180, -180).line(0.9f, 0.14f).build());
        PATTERNS.put("alohomora", new Path(0.5f, 0.9f).line(0.5f, 0.46f).arc(0.5f, 0.3f, 0.16f, 90, 360).line(0.62f, 0.62f).line(0.72f, 0.56f).build());
        PATTERNS.put("reparo", new Path(0.5f, 0.12f).arc(0.5f, 0.5f, 0.38f, 270, -300).line(0.5f, 0.5f).build());
        PATTERNS.put("depulso", outSpiral());
        PATTERNS.put("confringo", new Path(0.5f, 0.9f).line(0.5f, 0.5f).line(0.18f, 0.22f).line(0.5f, 0.38f).line(0.5f, 0.1f).line(0.66f, 0.36f).line(0.86f, 0.24f).build());
        PATTERNS.put("petrificus_totalus", new Path(0.28f, 0.12f).line(0.28f, 0.86f).line(0.84f, 0.86f).line(0.84f, 0.5f).build());
        PATTERNS.put("episkey", heart());
        PATTERNS.put("protego_maxima", new Path(0.08f, 0.82f).arc(0.5f, 0.82f, 0.42f, 180, 180).line(0.08f, 0.82f).build());
        PATTERNS.put("crucio", new Path(0.08f, 0.5f).line(0.22f, 0.2f).line(0.36f, 0.8f).line(0.5f, 0.2f).line(0.64f, 0.8f).line(0.78f, 0.2f).line(0.92f, 0.5f).build());
        PATTERNS.put("imperio", infinity());
        PATTERNS.put("avada_kedavra", new Path(0.18f, 0.9f).line(0.18f, 0.12f).line(0.82f, 0.88f).line(0.82f, 0.1f).build());
        PATTERNS.put("esquiva", new Path(0.12f, 0.78f).line(0.42f, 0.62f).arc(0.56f, 0.44f, 0.14f, 135, 300).line(0.9f, 0.3f).build());
    }

    private TracePatterns() {
    }

    public static float[][] get(String spell) {
        float[][] pattern = PATTERNS.get(spell);
        return pattern != null ? pattern : new Path(0.5f, 0.15f).arc(0.5f, 0.5f, 0.35f, 270, 360).build();
    }

    private static float[][] spiral() {
        Path path = new Path(0.88f, 0.5f);
        for (int i = 1; i <= 180; i++) {
            double t = i / 180.0;
            double angle = -t * Math.PI * 3;
            double r = 0.38 - 0.32 * t;
            path.line((float) (0.5 + Math.cos(angle) * r), (float) (0.5 + Math.sin(angle) * r));
        }
        return path.build();
    }

    private static float[][] outSpiral() {
        Path path = new Path(0.5f, 0.5f);
        for (int i = 1; i <= 180; i++) {
            double t = i / 180.0;
            double angle = t * Math.PI * 3;
            double r = 0.04 + 0.34 * t;
            path.line((float) (0.5 + Math.cos(angle) * r), (float) (0.5 + Math.sin(angle) * r));
        }
        return path.build();
    }

    private static float[][] heart() {
        Path path = new Path(0.5f, 0.355f);
        for (int i = 1; i <= 160; i++) {
            double t = Math.PI * i / 80.0;
            double x = 16 * Math.pow(Math.sin(t), 3);
            double y = 13 * Math.cos(t) - 5 * Math.cos(2 * t) - 2 * Math.cos(3 * t) - Math.cos(4 * t);
            path.line((float) (0.5 - x / 40.0), (float) (0.48 - y / 40.0));
        }
        return path.build();
    }

    private static float[][] infinity() {
        Path path = new Path(0.88f, 0.5f);
        for (int i = 1; i <= 160; i++) {
            double t = Math.PI * 2 * i / 160.0;
            double d = 1 + Math.sin(t) * Math.sin(t);
            path.line((float) (0.5 + 0.38 * Math.cos(t) / d), (float) (0.5 + 0.38 * Math.sin(t) * Math.cos(t) / d));
        }
        return path.build();
    }

    private static float[][] flame() {
        Path path = new Path(0.5f, 0.94f);
        for (int i = 1; i <= 120; i++) {
            double t = i / 120.0;
            double x = 0.5 + 0.22 * Math.sin(t * Math.PI * 3) * (1 - 0.35 * t);
            path.line((float) x, (float) (0.94 - 0.86 * t));
        }
        return path.build();
    }

    private static float[][] vortex() {
        Path path = new Path(0.5f, 0.42f);
        for (int i = 1; i <= 160; i++) {
            double t = i / 160.0;
            double angle = -Math.PI / 2 + t * Math.PI * 3;
            double r = 0.04 + 0.28 * t;
            path.line((float) (0.5 + Math.cos(angle) * r), (float) (0.42 + Math.sin(angle) * r));
        }
        return path.line(0.5f, 0.94f).build();
    }

    private static float[][] wave() {
        Path path = new Path(0.1f, 0.4f);
        for (int i = 1; i <= 120; i++) {
            double t = i / 120.0;
            double y = 0.4 + 0.16 * Math.sin(t * Math.PI * 2.5) * (1 - 0.6 * t);
            path.line((float) (0.1 + 0.8 * t), (float) y);
        }
        return path.line(0.9f, 0.88f).line(0.1f, 0.88f).build();
    }

    private static final class Path {
        private final List<float[]> points = new ArrayList<>();

        Path(float x, float y) {
            points.add(new float[]{x, y});
        }

        Path line(float x, float y) {
            float[] last = points.get(points.size() - 1);
            int steps = Math.max(1, (int) Math.ceil(Math.hypot(x - last[0], y - last[1]) / 0.01));
            for (int i = 1; i <= steps; i++) {
                float t = i / (float) steps;
                points.add(new float[]{last[0] + (x - last[0]) * t, last[1] + (y - last[1]) * t});
            }
            return this;
        }

        Path arc(float cx, float cy, float r, float startDeg, float sweepDeg) {
            int steps = Math.max(8, (int) Math.abs(sweepDeg / 3));
            for (int i = 0; i <= steps; i++) {
                double a = Math.toRadians(startDeg + sweepDeg * i / steps);
                line((float) (cx + Math.cos(a) * r), (float) (cy + Math.sin(a) * r));
            }
            return this;
        }

        float[][] build() {
            double total = 0;
            double[] acc = new double[points.size()];
            for (int i = 1; i < points.size(); i++) {
                float[] a = points.get(i - 1);
                float[] b = points.get(i);
                total += Math.hypot(b[0] - a[0], b[1] - a[1]);
                acc[i] = total;
            }
            float[][] out = new float[SAMPLES][2];
            int seg = 1;
            for (int s = 0; s < SAMPLES; s++) {
                double target = total * s / (SAMPLES - 1);
                while (seg < points.size() - 1 && acc[seg] < target) {
                    seg++;
                }
                float[] a = points.get(seg - 1);
                float[] b = points.get(seg);
                double len = acc[seg] - acc[seg - 1];
                float t = len <= 0 ? 0 : (float) ((target - acc[seg - 1]) / len);
                out[s][0] = a[0] + (b[0] - a[0]) * t;
                out[s][1] = a[1] + (b[1] - a[1]) * t;
            }
            return out;
        }
    }
}
