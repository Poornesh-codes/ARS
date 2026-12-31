package com.ars.live;
import android.app.Activity;
import android.graphics.Color;
import android.hardware.*;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

public class MainActivity extends Activity implements SensorEventListener {
    static final String[] NAMES = {"Walking", "Walking Upstairs", "Walking Downstairs", "Sitting", "Standing", "Laying"};
    static final int[] COLORS = {0xFF38BDF8, 0xFF34D399, 0xFFFBBF24, 0xFFA78BFA, 0xFFF472B6, 0xFF60A5FA};
    static final long STEP = 20000000L; // 50 Hz in ns
    static final float G = 9.80665f;
    SensorManager sm; Sensor acc, grav, gyro; Model model;
    final float[] g = new float[3], w = new float[3]; boolean hasG, hasW, running;
    final double[][] ba = new double[128][3], bg = new double[128][3], bw = new double[128][3];
    int count; long next; float[] smooth; final double[] secs = new double[6];
    TextView big, info, totals; Button button; final ProgressBar[] bars = new ProgressBar[6];

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(48, 96, 48, 48);
        big = text(root, "Ready", 34); big.setTextColor(Color.rgb(77, 208, 225));
        info = text(root, "Press Start, then put the phone in your front trouser pocket.", 15);
        for (int i = 0; i < 6; i++) {
            text(root, NAMES[i], 14).setTextColor(COLORS[i]);
            bars[i] = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            bars[i].setProgressTintList(android.content.res.ColorStateList.valueOf(COLORS[i]));
            root.addView(bars[i], new LinearLayout.LayoutParams(-1, -2));
        }
        button = new Button(this); button.setText("Start"); root.addView(button);
        totals = text(root, "", 15);
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(Color.rgb(16, 20, 28)); sv.addView(root); setContentView(sv);
        sm = (SensorManager) getSystemService(SENSOR_SERVICE);
        acc = sm.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION);
        grav = sm.getDefaultSensor(Sensor.TYPE_GRAVITY);
        gyro = sm.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        try { model = new Model(getAssets().open("forest.bin")); } catch (Exception e) { info.setText("Model failed to load: " + e); button.setEnabled(false); }
        if (acc == null || grav == null || gyro == null) { info.setText("This phone lacks a gyroscope or motion sensors, so ARS cannot run."); button.setEnabled(false); }
        button.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { if (running) stop(); else start(); } });
    }
    TextView text(LinearLayout p, String s, int size) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(Color.WHITE); t.setPadding(0, 12, 0, 4); p.addView(t); return t;
    }
    void start() {
        running = true; hasG = hasW = false; count = 0; next = 0; smooth = null; java.util.Arrays.fill(secs, 0);
        sm.registerListener(this, acc, 20000); sm.registerListener(this, grav, 20000); sm.registerListener(this, gyro, 20000);
        // screen stays on so sensors keep running
        WindowManager.LayoutParams lp = getWindow().getAttributes(); lp.screenBrightness = 0.05f; getWindow().setAttributes(lp);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        button.setText("Stop"); big.setText("Collecting…"); totals.setText("");
    }
    void stop() {
        WindowManager.LayoutParams lp = getWindow().getAttributes(); lp.screenBrightness = -1f; getWindow().setAttributes(lp);
        running = false; sm.unregisterListener(this); getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        button.setText("Start"); big.setText("Stopped");
    }
    @Override protected void onPause() { super.onPause(); if (running) stop(); }
    public void onAccuracyChanged(Sensor s, int a) {}
    public void onSensorChanged(SensorEvent e) {
        int type = e.sensor.getType();
        // Android's signs are the reverse of the iOS data the model learned from
        if (type == Sensor.TYPE_GRAVITY) { for (int i = 0; i < 3; i++) g[i] = -e.values[i] / G; hasG = true; return; }
        if (type == Sensor.TYPE_GYROSCOPE) { System.arraycopy(e.values, 0, w, 0, 3); hasW = true; return; }
        if (!hasG || !hasW) return;
        if (next == 0 || e.timestamp - next > 500000000L) { next = e.timestamp; count = 0; }
        while (e.timestamp >= next) { push(e.values); next += STEP; }
    }
    static double norm(double[] v) { return Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]); }
    void push(float[] a) {
        int k = count % 128;
        for (int i = 0; i < 3; i++) { ba[k][i] = -a[i] / G; bg[k][i] = g[i]; bw[k][i] = w[i]; }
        count++;
        if (count < 128 || count % 25 != 0) return;
        double[][] oa = new double[128][], og = new double[128][], ow = new double[128][];
        for (int i = 0; i < 128; i++) { int j = (count + i) % 128; oa[i] = ba[j]; og[i] = bg[j]; ow[i] = bw[j]; }
        float[] q = model.predict(oa, og, ow);
        float[] p = {q[2], q[1], q[0], q[3], q[4], 0};
        double am = 0, wm = 0, side = 0;
        for (int i = 0; i < 128; i++) {
            am += norm(oa[i]) / 128; wm += norm(ow[i]) / 128; side += Math.abs(og[i][0]) / (norm(og[i]) + 1e-9) / 128;
        }
        if (am < 0.08 && wm < 0.3 && side > 0.7) p = new float[]{0, 0, 0, 0, 0, 1};
        if (smooth == null) smooth = p.clone(); else for (int c = 0; c < 6; c++) smooth[c] = 0.5f * smooth[c] + 0.5f * p[c];
        int best = 0; for (int c = 1; c < 6; c++) if (smooth[c] > smooth[best]) best = c;
        boolean sure = smooth[best] >= 0.45f;
        if (sure) secs[best] += 0.5;
        big.setText(sure ? NAMES[best] : "Not sure"); big.setTextColor(sure ? COLORS[best] : Color.WHITE);
        info.setText("Confidence " + Math.round(smooth[best] * 100) + "%");
        for (int c = 0; c < 6; c++) bars[c].setProgress(Math.round(smooth[c] * 100));
        StringBuilder sb = new StringBuilder("This session\n");
        for (int c = 0; c < 6; c++) if (secs[c] > 0) sb.append(NAMES[c]).append(": ").append((int) secs[c]).append(" s\n");
        totals.setText(sb.toString());
    }
}
