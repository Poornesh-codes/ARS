package com.ars.live;
import java.io.*;
public class Model {
    public static final int N = 128;
    private final int[][] feat, left, right; private final float[][] thr; private final float[][][] leaf;
    public Model(InputStream in) throws IOException {
        DataInputStream d = new DataInputStream(new BufferedInputStream(in));
        int t = d.readInt();
        feat = new int[t][]; left = new int[t][]; right = new int[t][]; thr = new float[t][]; leaf = new float[t][][];
        for (int k = 0; k < t; k++) {
            int n = d.readInt();
            feat[k] = new int[n]; left[k] = new int[n]; right[k] = new int[n]; thr[k] = new float[n]; leaf[k] = new float[n][];
            for (int i = 0; i < n; i++) {
                feat[k][i] = d.readInt(); thr[k][i] = d.readFloat(); left[k][i] = d.readInt(); right[k][i] = d.readInt();
                if (left[k][i] < 0) { leaf[k][i] = new float[5]; for (int c = 0; c < 5; c++) leaf[k][i][c] = d.readFloat(); }
            }
        }
        d.close();
    }
    /** a = user acceleration (g), g = gravity (g), w = rotation (rad/s); each N x 3, iOS sign convention. */
    public float[] predict(double[][] a, double[][] g, double[][] w) {
        double[][] s = new double[6][N]; double[] grav = new double[3];
        for (int i = 0; i < N; i++) {
            double gn = Math.sqrt(dot(g[i], g[i])) + 1e-9;
            double[] u = {g[i][0] / gn, g[i][1] / gn, g[i][2] / gn};
            double av = dot(a[i], u), wv = dot(w[i], u), am = Math.sqrt(dot(a[i], a[i])), wm = Math.sqrt(dot(w[i], w[i]));
            s[0][i] = am; s[1][i] = av; s[2][i] = Math.sqrt(Math.max(am * am - av * av, 0));
            s[3][i] = wm; s[4][i] = Math.abs(wv); s[5][i] = Math.sqrt(Math.max(wm * wm - wv * wv, 0));
            for (int j = 0; j < 3; j++) grav[j] += Math.abs(u[j]) / N;
        }
        float[] x = new float[69]; int o = 0;
        for (double[] v : s) {
            double m = 0, var = 0, mn = v[0], mx = v[0], diff = 0; int cross = 0;
            for (double q : v) { m += q / N; mn = Math.min(mn, q); mx = Math.max(mx, q); }
            for (int i = 0; i < N; i++) {
                var += (v[i] - m) * (v[i] - m) / N;
                if (i > 0) { diff += Math.abs(v[i] - v[i - 1]) / (N - 1); if ((v[i] - m > 0) != (v[i - 1] - m > 0)) cross++; }
            }
            double[] p = new double[N / 2 + 1];
            for (int f = 1; f <= N / 2; f++) {
                double re = 0, im = 0;
                for (int i = 0; i < N; i++) { double ang = 2 * Math.PI * f * i / N; re += (v[i] - m) * Math.cos(ang); im -= (v[i] - m) * Math.sin(ang); }
                p[f] = (re * re + im * im) / N;
            }
            int best = 1; for (int f = 2; f <= N / 2; f++) if (p[f] > p[best]) best = f;
            x[o++] = (float) m; x[o++] = (float) Math.sqrt(var); x[o++] = (float) mn; x[o++] = (float) mx;
            x[o++] = (float) diff; x[o++] = (float) (cross / (double) (N - 1)); x[o++] = best;
            int[][] bands = {{1, 6}, {6, 9}, {9, 16}, {16, 32}};
            for (int[] b : bands) { double e = 0; for (int f = b[0]; f < b[1]; f++) e += p[f]; x[o++] = (float) (e / N); }
        }
        for (double q : grav) x[o++] = (float) q;
        float[] out = new float[5];
        for (int k = 0; k < feat.length; k++) {
            int i = 0;
            while (left[k][i] >= 0) i = x[feat[k][i]] <= thr[k][i] ? left[k][i] : right[k][i];
            for (int c = 0; c < 5; c++) out[c] += leaf[k][i][c] / feat.length;
        }
        return out;
    }
    private static double dot(double[] p, double[] q) { return p[0] * q[0] + p[1] * q[1] + p[2] * q[2]; }
}
