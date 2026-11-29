package com.craftplay777.renacer;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private final String[] ids = {"move", "strength", "food", "confidence"};
    private final String[] titles = {"Movimiento", "Fuerza", "Alimentación", "Confianza"};
    private final String[] descriptions = {
            "Caminá o movete unos minutos a tu ritmo.",
            "Hacé la rutina de fuerza que corresponda a tu etapa.",
            "Comé con atención y sin prohibiciones.",
            "Elegí una pequeña acción que te haga sentir más libre."
    };
    private android.content.SharedPreferences prefs;
    private LinearLayout root, missions;
    private TextView xpText, stageText, dateText;
    private int xp;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("renacer", MODE_PRIVATE);
        resetDailyIfNeeded();
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 8);
        ReminderScheduler.scheduleBoth(this);
        buildUi();
    }

    private void resetDailyIfNeeded() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        String saved = prefs.getString("day", "");
        if (!today.equals(saved)) {
            prefs.edit().putString("day", today).putBoolean("move", false).putBoolean("strength", false)
                    .putBoolean("food", false).putBoolean("confidence", false).apply();
        }
        xp = prefs.getInt("xp", 0);
    }

    private int phase() {
        Calendar now = Calendar.getInstance();
        Calendar start = new GregorianCalendar(2026, Calendar.DECEMBER, 1);
        Calendar end = new GregorianCalendar(2027, Calendar.APRIL, 1);
        if (now.before(start)) return -1;
        if (!now.before(end)) return 4;
        int m = now.get(Calendar.MONTH);
        if (now.get(Calendar.YEAR) == 2026 && m == Calendar.DECEMBER) return 0;
        if (now.get(Calendar.YEAR) == 2027 && m == Calendar.JANUARY) return 1;
        if (now.get(Calendar.YEAR) == 2027 && m == Calendar.FEBRUARY) return 2;
        return 3;
    }

    private String phaseName(int p) {
        String[] a = {"El refugio", "El explorador", "Nuevos horizontes", "Libertad", "Campaña completada"};
        return p < 0 ? "La aventura comienza pronto" : a[Math.min(p, 4)];
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(18), dp(18), dp(28));
        root.setBackgroundColor(Color.rgb(243,246,242));
        scroll.addView(root);
        setContentView(scroll);

        TextView brand = text("RENACER  •  TU CAMPAÑA", 12, Color.rgb(92,126,104), true);
        root.addView(brand);
        TextView title = text("¡Un paso a la vez!", 29, Color.rgb(25,48,37), true);
        title.setPadding(0, dp(5), 0, dp(2)); root.addView(title);
        dateText = text("", 13, Color.DKGRAY, false); root.addView(dateText);

        LinearLayout hero = card();
        hero.setBackground(bg(Color.rgb(23,43,33), 20));
        TextView region = text("REGIÓN ACTUAL", 11, Color.rgb(183,220,193), true);
        hero.addView(region);
        stageText = text("", 21, Color.WHITE, true); stageText.setPadding(0, dp(5), 0, dp(7)); hero.addView(stageText);
        xpText = text("", 27, Color.WHITE, true); hero.addView(xpText);
        TextView subtitle = text("La experiencia se gana cuidándote, no castigándote.", 12, Color.rgb(216,230,219), false);
        subtitle.setPadding(0, dp(4), 0, 0); hero.addView(subtitle);
        root.addView(hero);

        TextView heading = text("MISIÓN DE HOY", 15, Color.rgb(35,61,45), true);
        heading.setPadding(0, dp(20), 0, dp(8)); root.addView(heading);
        missions = new LinearLayout(this); missions.setOrientation(LinearLayout.VERTICAL); root.addView(missions);
        for (int i=0; i<ids.length; i++) addMission(i);

        TextView tipTitle = text("CONSEJO DE CAMPAÑA", 15, Color.rgb(35,61,45), true);
        tipTitle.setPadding(0, dp(18), 0, dp(7)); root.addView(tipTitle);
        TextView tip = text("No necesitás compensar una comida ni entrenar con dolor. Descansar, comer suficiente y avanzar a tu ritmo también forman parte del progreso.", 14, Color.rgb(65,82,70), false);
        tip.setPadding(dp(14), dp(14), dp(14), dp(14)); tip.setBackground(bg(Color.WHITE, 14)); root.addView(tip);

        Button schedule = button("Configurar recordatorios");
        schedule.setOnClickListener(v -> settings()); root.addView(schedule);
        Button progress = button("Ver mi progreso");
        progress.setOnClickListener(v -> showProgress()); root.addView(progress);

        int p = phase();
        dateText.setText("1 DIC 2026  —  1 ABR 2027");
        stageText.setText(phaseName(p));
        xpText.setText(xp + " XP");
        if (p == -1) {
            TextView countdown = text("Tu campaña empieza el 1 de diciembre. Por ahora, prepará tu espacio y elegí ropa cómoda.", 14, Color.DKGRAY, false);
            countdown.setPadding(0, dp(12), 0, 0); root.addView(countdown);
        }
    }

    private void addMission(int index) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(8), dp(10), dp(8));
        row.setBackground(bg(Color.WHITE, 14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(8); missions.addView(row, lp);

        CheckBox cb = new CheckBox(this);
        cb.setButtonTintList(android.content.res.ColorStateList.valueOf(Color.rgb(66,126,83)));
        cb.setChecked(prefs.getBoolean(ids[index], false));
        row.addView(cb);
        LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(6), 0, 0, 0);
        TextView name = text(titles[index] + "  ·  +10 XP", 15, Color.rgb(35,61,45), true);
        TextView desc = text(descriptions[index], 12, Color.DKGRAY, false);
        col.addView(name); col.addView(desc);
        row.addView(col, new LinearLayout.LayoutParams(0, -2, 1));
        cb.setOnCheckedChangeListener((button, checked) -> {
            boolean old = prefs.getBoolean(ids[index], false);
            if (checked && !old) xp += 10;
            if (!checked && old) xp = Math.max(0, xp - 10);
            prefs.edit().putBoolean(ids[index], checked).putInt("xp", xp).apply();
            xpText.setText(xp + " XP");
        });
    }

    private void settings() {
        String[] choices = {"Recordatorio de mañana (actual " + time("morning") + ")", "Recordatorio de tarde (actual " + time("afternoon") + ")"};
        new AlertDialog.Builder(this).setTitle("Tus recordatorios")
                .setItems(choices, (d, which) -> {
                    String key = which == 0 ? "morning" : "afternoon";
                    new TimePickerDialog(this, (view, h, m) -> {
                        ReminderScheduler.setTime(this, key, h, m);
                        Toast.makeText(this, "Horario actualizado", Toast.LENGTH_SHORT).show();
                    }, ReminderScheduler.getHour(this, key), ReminderScheduler.getMinute(this, key), true).show();
                }).setNegativeButton("Cerrar", null).show();
    }
    private String time(String key) {
        return String.format(Locale.getDefault(), "%02d:%02d", ReminderScheduler.getHour(this,key), ReminderScheduler.getMinute(this,key));
    }
    private void showProgress() {
        int done = 0;
        for (String id : ids) if (prefs.getBoolean(id, false)) done++;
        new AlertDialog.Builder(this).setTitle("Tu progreso")
                .setMessage("Experiencia acumulada: " + xp + " XP\\nMisiones de hoy: " + done + " de 4\\n\\nNo hay penalizaciones por descansar. La constancia se construye con flexibilidad.")
                .setPositiveButton("Seguir", null).show();
    }

    private LinearLayout card() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(17), dp(17), dp(17), dp(17)); return l;
    }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD); return t;
    }
    private Button button(String s) {
        Button b = new Button(this); b.setText(s); b.setAllCaps(false); b.setTextColor(Color.rgb(35,61,45));
        b.setBackground(bg(Color.rgb(222,235,224), 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.topMargin = dp(10);
        b.setLayoutParams(lp); return b;
    }
    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private int dp(int x) { return (int)(x * getResources().getDisplayMetrics().density + 0.5f); }
}
