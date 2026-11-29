package com.craftplay777.renacer;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private static final String[] MONTHS = {"Diciembre", "Enero", "Febrero", "Marzo"};
    private static final String[] KEYS = {"diciembre", "enero", "febrero", "marzo"};
    private static final String[] THEMES = {"El refugio", "El explorador", "Nuevos horizontes", "Libertad"};
    private static final int[] RANK_XP = {0, 200, 500, 900, 1400};
    private static final String[] RANKS = {"Noob", "Medio", "Pro", "Hacker", "GOD"};

    private android.content.SharedPreferences prefs;
    private LinearLayout root;
    private int xp;
    private int selectedMonth = 0;
    private int currentTab = 0;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("renacer", MODE_PRIVATE);
        xp = prefs.getInt("xp", 0);
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 8);
        }
        ReminderScheduler.scheduleBoth(this);
        ensureMonthFiles();
        showHome();
    }

    private int campaignMonth() {
        Calendar now = Calendar.getInstance();
        Calendar start = new GregorianCalendar(2026, Calendar.DECEMBER, 1);
        Calendar end = new GregorianCalendar(2027, Calendar.APRIL, 1);
        if (now.before(start)) return -1;
        if (!now.before(end)) return 4;
        if (now.get(Calendar.YEAR) == 2026 && now.get(Calendar.MONTH) == Calendar.DECEMBER) return 0;
        if (now.get(Calendar.YEAR) == 2027 && now.get(Calendar.MONTH) == Calendar.JANUARY) return 1;
        if (now.get(Calendar.YEAR) == 2027 && now.get(Calendar.MONTH) == Calendar.FEBRUARY) return 2;
        return 3;
    }

    private int rankIndex() {
        int result = 0;
        for (int i = 0; i < RANK_XP.length; i++) if (xp >= RANK_XP[i]) result = i;
        return result;
    }

    private void showHome() {
        currentTab = 0;
        pageStart("RENACER  •  TU CAMPAÑA", "Tu aventura continúa.");
        addVideo();
        LinearLayout rank = card(Color.rgb(23,43,33));
        addText(rank, "RANGO ACTUAL", 11, Color.rgb(183,220,193), true);
        addText(rank, RANKS[rankIndex()], 27, Color.WHITE, true);
        addText(rank, xp + " XP  •  " + nextRankText(), 15, Color.rgb(223,236,226), false);
        addText(rank, "La experiencia se gana cuidándote, no castigándote.", 12, Color.rgb(216,230,219), false);
        root.addView(rank);

        addSection("CAMPAÑA · DICIEMBRE 2026 — MARZO 2027");
        int active = campaignMonth();
        if (active < 0) addText(root, "La campaña comienza el 1 de diciembre de 2026. Podés preparar tu espacio y conocer las misiones.", 14, DARK, false);
        if (active >= 4) addText(root, "¡Campaña completada! Revisá tus logros y celebrá todo lo que aprendiste.", 14, DARK, false);

        for (int i = 0; i < 4; i++) {
            final int m = i;
            boolean unlocked = active >= 0 && active < 4 && i <= active;
            if (active >= 4) unlocked = true;
            LinearLayout month = card(Color.WHITE);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.bottomMargin = dp(9);
            root.addView(month, lp);
            LinearLayout line = new LinearLayout(this);
            line.setGravity(Gravity.CENTER_VERTICAL);
            month.addView(line);
            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);
            info.addView(text(MONTHS[i] + (unlocked ? "" : "   🔒"), 19, DARK, true));
            info.addView(text(THEMES[i] + "  •  " + (unlocked ? "Entrar a la región" : "Se desbloquea en su mes"), 12, MUTED, false));
            line.addView(info, new LinearLayout.LayoutParams(0, -2, 1));
            TextView xpMonth = text(monthXp(i) + " XP", 14, GREEN_DARK, true);
            line.addView(xpMonth);
            month.setAlpha(unlocked ? 1f : 0.62f);
            final boolean monthUnlocked = unlocked;
            month.setOnClickListener(v -> {
                if (monthUnlocked) showMonth(m);
                else Toast.makeText(this, "Esta región todavía está bloqueada. Avanzá mes a mes.", Toast.LENGTH_SHORT).show();
            });
        }

        addSection("EXTRA");
        addMenuButton("🍎   Comida y bebidas", "Registrar consumos y consultar orientación", () -> showFood());
        addMenuButton("📅   Calendario", "Consultar tus registros por fecha", () -> showCalendar());
        addMenuButton("🔔   Recordatorios", "Configurar mañana y tarde", () -> settings());
        addBottomNav();
    }

    private String nextRankText() {
        int r = rankIndex();
        return r == 4 ? "Rango máximo alcanzado" : "Próximo rango: " + RANKS[r+1] + " · " + (RANK_XP[r+1]-xp) + " XP";
    }

    private void addVideo() {
        FrameLayout frame = new FrameLayout(this);
        frame.setBackground(bg(Color.rgb(29,54,40), 17));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(185));
        lp.bottomMargin = dp(14);
        VideoView video = new VideoView(this);
        frame.addView(video, new FrameLayout.LayoutParams(-1, -1));
        TextView fallback = text("RENACER\nTu aventura empieza acá", 19, Color.WHITE, true);
        fallback.setGravity(Gravity.CENTER);
        frame.addView(fallback, new FrameLayout.LayoutParams(-1, -1));
        root.addView(frame, lp);
        try {
            File out = new File(getCacheDir(), "remember_dic.mp4");
            if (!out.exists()) {
                InputStream in = getAssets().open("remember_dic.mp4");
                FileOutputStream fos = new FileOutputStream(out);
                byte[] buf = new byte[8192]; int n;
                while ((n = in.read(buf)) > 0) fos.write(buf, 0, n);
                fos.close(); in.close();
            }
            video.setVideoURI(Uri.fromFile(out));
            video.setOnPreparedListener(mp -> {
                mp.setLooping(true);
                fallback.setVisibility(View.GONE);
                video.start();
            });
            video.setOnErrorListener((mp, what, extra) -> {
                video.setVisibility(View.GONE);
                fallback.setVisibility(View.VISIBLE);
                return true;
            });
        } catch (Exception e) {
            video.setVisibility(View.GONE);
            fallback.setVisibility(View.VISIBLE);
        }
    }

    private void showMonth(int month) {
        selectedMonth = month;
        pageStart("REGIÓN " + (month + 1) + " / 4", MONTHS[month] + " · " + THEMES[month]);
        addText(root, "Experiencia del mes: " + monthXp(month) + " XP", 15, GREEN_DARK, true);
        String[] weeks = monthWeeks(month);
        for (int w = 0; w < weeks.length; w++) {
            addSection(weeks[w]);
            Calendar monthCalendar = new GregorianCalendar(month == 0 ? 2026 : 2027,
                    month == 0 ? Calendar.DECEMBER : Calendar.JANUARY + month - 1, 1);
            int totalDays = monthCalendar.getActualMaximum(Calendar.DAY_OF_MONTH);
            int days = Math.min(7, totalDays - w * 7);
            for (int d = 0; d < days; d++) {
                final int week = w, day = d;
                LinearLayout item = card(Color.WHITE);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                lp.bottomMargin = dp(7);
                root.addView(item, lp);
                String[] routines = routineFor(month, w, d);
                addText(item, "Día " + (w*7+d+1), 16, DARK, true);
                for (String r : routines) addText(item, "• " + r, 13, MUTED, false);
                String taskKey = "m" + month + "_w" + week + "_d" + day;
                CheckBox done = new CheckBox(this);
                done.setText("Completar misión  ·  +10 XP");
                done.setTextColor(GREEN_DARK);
                done.setButtonTintList(android.content.res.ColorStateList.valueOf(GREEN));
                done.setChecked(prefs.getBoolean(taskKey, false));
                item.addView(done);
                done.setOnCheckedChangeListener((button, checked) -> {
                    boolean old = prefs.getBoolean(taskKey, false);
                    if (checked && !old) xp += 10;
                    if (!checked && old) xp = Math.max(0, xp - 10);
                    int monthTotal = Math.max(0, prefs.getInt("month_xp_" + month, 0) + (checked && !old ? 10 : (!checked && old ? -10 : 0)));
                    prefs.edit().putBoolean(taskKey, checked).putInt("xp", xp)
                            .putInt("month_xp_" + month, monthTotal).apply();
                    Toast.makeText(this, checked ? "+10 XP. ¡Buen trabajo!" : "Misión desmarcada", Toast.LENGTH_SHORT).show();
                });
            }
        }
        addButton("Volver al inicio", () -> showHome());
        addBottomNav();
    }

    private String[] monthWeeks(int m) {
        if (m == 0) return new String[]{"Semana 1 · Adaptación", "Semana 2 · Crear hábito", "Semana 3 · Ganar confianza", "Semana 4 · Consolidar", "Semana 5 · Cierre del mes"};
        if (m == 1) return new String[]{"Semana 1 · Primeras salidas", "Semana 2 · Explorar cerca", "Semana 3 · Resistencia", "Semana 4 · Nuevos recorridos", "Semana 5 · Cierre del mes"};
        if (m == 2) return new String[]{"Semana 1 · Nuevos horizontes", "Semana 2 · Confianza", "Semana 3 · Autonomía", "Semana 4 · Cierre del mes"};
        return new String[]{"Semana 1 · Libertad", "Semana 2 · Constancia", "Semana 3 · Independencia", "Semana 4 · Consolidar", "Semana 5 · Cierre de campaña"};
    }

    private String[] routineFor(int m, int w, int d) {
        if (d == 6) return new String[]{"Descanso o actividad suave a elección", "Registrar cómo te sentiste"};
        if (m == 0) {
            if (d == 0 || d == 3) return new String[]{"Sentadillas a silla: 1–2 × 8", "Flexiones contra pared: 1–2 × 8", "Puente de glúteos: 1–2 × 10"};
            if (d == 1 || d == 4) return new String[]{"Caminata cómoda de 10–20 minutos", "Movilidad suave"};
            return new String[]{"Elegí una actividad agradable", "Misión de confianza en casa"};
        }
        if (m == 1) return (d == 0 || d == 3) ?
                new String[]{"Fuerza básica: sentadillas, pared, puente y dead bug", "Ajustá repeticiones a tu comodidad"} :
                new String[]{"Caminata o paseo tranquilo en bicicleta", "Casco y recorrido conocido si salís"};
        if (m == 2) return (d == 0 || d == 3) ?
                new String[]{"Rutina de fuerza completa", "Progresá solo si te sentís bien"} :
                new String[]{"Bicicleta o caminata a ritmo cómodo", "Una pequeña misión de confianza"};
        return (d == 0 || d == 3) ?
                new String[]{"Fuerza de cuerpo completo", "Mantené una intensidad sostenible"} :
                new String[]{"Movimiento que disfrutes", "Elegí ropa por comodidad y gusto"};
    }

    private void showFood() {
        currentTab = 1;
        pageStart("EXTRA  •  REGISTRO PERSONAL", "Comida y bebidas");
        addText(root, "Anotá lo que comiste o tomaste. El registro sirve para conocer tus hábitos, no para juzgarte ni prohibirte alimentos.", 14, MUTED, false);
        addSection("NUEVO REGISTRO");
        EditText item = edit("¿Qué comiste o tomaste?");
        root.addView(item);
        EditText amount = edit("Cantidad (ej. 1 vaso, 1 plato, 2 unidades)");
        root.addView(amount);
        Spinner type = new Spinner(this);
        String[] types = {"Comida", "Bebida", "Colación", "Otro"};
        type.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, types));
        root.addView(type);
        addButton("Guardar en mi calendario", () -> {
            String name = item.getText().toString().trim();
            String qty = amount.getText().toString().trim();
            if (name.isEmpty() || qty.isEmpty()) {
                Toast.makeText(this, "Completá el alimento y la cantidad.", Toast.LENGTH_SHORT).show(); return;
            }
            saveFood(name, qty, type.getSelectedItem().toString());
            item.setText(""); amount.setText("");
            Toast.makeText(this, "Registro guardado en el mes correspondiente.", Toast.LENGTH_SHORT).show();
            showFood();
        });
        addSection("ORIENTACIÓN");
        addText(root, "No hay alimentos prohibidos ni un límite universal de vasos o platos. Si tenés sed, el agua es una buena opción. Si tenés hambre, podés comer; no necesitás compensar una comida anterior. Prestá atención a tu comodidad, hambre y saciedad.", 14, DARK, false);
        addButton("Ver calendario de comidas", () -> showCalendar());
        addBottomNav();
    }

    private void showCalendar() {
        currentTab = 2;
        pageStart("EXTRA  •  HISTORIAL", "Calendario de registros");
        addText(root, "Elegí un mes y un día para consultar lo que registraste.", 14, MUTED, false);

        Calendar now = Calendar.getInstance();
        int defaultMonth = monthIndexForDate(now.get(Calendar.YEAR), now.get(Calendar.MONTH));
        if (defaultMonth < 0) defaultMonth = 0;
        final int[] selectedMonth = {defaultMonth};
        final String[] selectedDay = {null};

        Spinner spinner = new Spinner(this);
        spinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, MONTHS));
        spinner.setSelection(defaultMonth);
        root.addView(spinner);

        LinearLayout calendarHolder = new LinearLayout(this);
        calendarHolder.setOrientation(LinearLayout.VERTICAL);
        root.addView(calendarHolder);
        LinearLayout entries = new LinearLayout(this);
        entries.setOrientation(LinearLayout.VERTICAL);
        root.addView(entries);

        Runnable render = () -> {
            calendarHolder.removeAllViews();
            entries.removeAllViews();
            int mi = selectedMonth[0];
            int year = mi == 0 ? 2026 : 2027;
            int calMonth = mi == 0 ? Calendar.DECEMBER : mi - 1;
            Calendar first = new GregorianCalendar(year, calMonth, 1);
            int max = first.getActualMaximum(Calendar.DAY_OF_MONTH);
            int offset = (first.get(Calendar.DAY_OF_WEEK) + 5) % 7; // Monday first
            JSONArray arr = readMonth(KEYS[mi]);
            HashSet<String> daysWithEntries = new HashSet<>();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o != null) daysWithEntries.add(o.optString("date"));
            }

            String[] weekdays = {"L", "M", "X", "J", "V", "S", "D"};
            LinearLayout head = new LinearLayout(this);
            for (String wd : weekdays) {
                TextView t = text(wd, 12, GREEN_DARK, true);
                t.setGravity(Gravity.CENTER);
                head.addView(t, new LinearLayout.LayoutParams(0, dp(34), 1));
            }
            calendarHolder.addView(head);

            LinearLayout week = new LinearLayout(this);
            for (int blank = 0; blank < offset; blank++)
                week.addView(new View(this), new LinearLayout.LayoutParams(0, dp(43), 1));
            for (int day = 1; day <= max; day++) {
                final int dayNumber = day;
                String dateKey = String.format(Locale.US, "%04d-%02d-%02d", year, calMonth + 1, day);
                TextView cell = text(String.valueOf(day), 14, DARK, true);
                cell.setGravity(Gravity.CENTER);
                cell.setBackground(bg(daysWithEntries.contains(dateKey) ? Color.rgb(211,232,215) : Color.WHITE, 9));
                LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0, dp(43), 1);
                cp.setMargins(dp(2), dp(2), dp(2), dp(2));
                week.addView(cell, cp);
                cell.setOnClickListener(v -> {
                    selectedDay[0] = dateKey;
                    showEntriesForDate(entries, arr, dateKey);
                });
                if ((offset + day) % 7 == 0 || day == max) {
                    calendarHolder.addView(week);
                    week = new LinearLayout(this);
                }
            }
            if (selectedDay[0] == null) {
                addText(entries, "Los días con registros aparecen resaltados. Tocá una fecha para ver sus entradas.", 13, MUTED, false);
            } else {
                showEntriesForDate(entries, arr, selectedDay[0]);
            }
        };

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                selectedMonth[0] = pos;
                selectedDay[0] = null;
                render.run();
            }
            public void onNothingSelected(AdapterView<?> p) {}
        });
        render.run();
        addButton("Agregar comida o bebida", () -> showFood());
        addBottomNav();
    }

    private void showEntriesForDate(LinearLayout holder, JSONArray arr, String date) {
        holder.removeAllViews();
        addSectionTo(holder, date);
        int count = 0;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null || !date.equals(o.optString("date"))) continue;
            count++;
            LinearLayout c = card(Color.WHITE);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.bottomMargin = dp(7);
            holder.addView(c, lp);
            addText(c, o.optString("name") + " — " + o.optString("quantity"), 15, DARK, true);
            addText(c, o.optString("type") + " · " + o.optString("time"), 12, MUTED, false);
        }
        if (count == 0) addText(holder, "No hay registros para este día.", 13, MUTED, false);
    }

    private void addSectionTo(LinearLayout parent, String label) {
        TextView t = text("REGISTROS · " + label, 13, GREEN_DARK, true);
        t.setPadding(0, dp(12), 0, dp(7));
        parent.addView(t);
    }

    private int monthIndexForDate(int year, int month) {
        if (year == 2026 && month == Calendar.DECEMBER) return 0;
        if (year == 2027 && month >= Calendar.JANUARY && month <= Calendar.MARCH) return month + 1;
        return -1;
    }

    private void saveFood(String name, String quantity, String type) {
        Calendar c = Calendar.getInstance();
        int mi = monthIndexForDate(c.get(Calendar.YEAR), c.get(Calendar.MONTH));
        if (mi < 0) mi = 0;
        String key = KEYS[mi];
        JSONArray arr = readMonth(key);
        JSONObject o = new JSONObject();
        try {
            o.put("name", name); o.put("quantity", quantity); o.put("type", type);
            o.put("date", new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()));
            o.put("time", new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date()));
            arr.put(o);
            writeMonth(key, arr);
        } catch (Exception ignored) {}
    }

    private void ensureMonthFiles() {
        for (String key : KEYS) {
            File f = new File(getFilesDir(), key + ".json");
            if (!f.exists()) writeMonth(key, new JSONArray());
        }
    }
    private JSONArray readMonth(String key) {
        try {
            File f = new File(getFilesDir(), key.toLowerCase(Locale.ROOT) + ".json");
            if (!f.exists()) return new JSONArray();
            BufferedReader r = new BufferedReader(new FileReader(f));
            StringBuilder s = new StringBuilder(); String line;
            while ((line = r.readLine()) != null) s.append(line);
            r.close(); return new JSONArray(s.toString());
        } catch (Exception e) { return new JSONArray(); }
    }
    private void writeMonth(String key, JSONArray arr) {
        try {
            File f = new File(getFilesDir(), key.toLowerCase(Locale.ROOT) + ".json");
            FileWriter w = new FileWriter(f, false); w.write(arr.toString(2)); w.close();
        } catch (Exception ignored) {}
    }
    private int monthXp(int m) { return prefs.getInt("month_xp_" + m, 0); }

    private void settings() {
        String[] choices = {"Mañana (" + time("morning") + ")", "Tarde (" + time("afternoon") + ")"};
        new AlertDialog.Builder(this).setTitle("Recordatorios RENACER").setItems(choices, (d, which) -> {
            String key = which == 0 ? "morning" : "afternoon";
            new TimePickerDialog(this, (view, h, m) -> {
                ReminderScheduler.setTime(this, key, h, m);
                Toast.makeText(this, "Horario actualizado.", Toast.LENGTH_SHORT).show();
            }, ReminderScheduler.getHour(this, key), ReminderScheduler.getMinute(this, key), true).show();
        }).setNegativeButton("Cerrar", null).show();
    }
    private String time(String key) {
        return String.format(Locale.getDefault(), "%02d:%02d", ReminderScheduler.getHour(this,key), ReminderScheduler.getMinute(this,key));
    }

    private void pageStart(String eyebrow, String title) {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(17), dp(16), dp(17), dp(28)); root.setBackgroundColor(BG);
        scroll.addView(root); setContentView(scroll);
        addText(root, eyebrow, 11, GREEN_DARK, true);
        TextView h = text(title, 27, DARK, true); h.setPadding(0, dp(5), 0, dp(13)); root.addView(h);
    }
    private void pageStart(String eyebrow, String title, boolean unused) { pageStart(eyebrow,title); }
    private void addSection(String s) {
        TextView t = text(s, 14, GREEN_DARK, true);
        t.setPadding(0, dp(17), 0, dp(9)); root.addView(t);
    }
    private void addMenuButton(String title, String subtitle, Runnable action) {
        LinearLayout c = card(Color.WHITE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=dp(8); root.addView(c,lp);
        addText(c,title,16,DARK,true); addText(c,subtitle,12,MUTED,false);
        c.setOnClickListener(v -> action.run());
    }
    private void addButton(String label, Runnable action) {
        Button b = new Button(this); b.setText(label); b.setAllCaps(false); b.setTextColor(DARK);
        b.setBackground(bg(Color.rgb(222,235,224), 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,-2); lp.topMargin=dp(10); root.addView(b,lp);
        b.setOnClickListener(v -> action.run());
    }
    private void addBottomNav() {
        LinearLayout nav = new LinearLayout(this); nav.setGravity(Gravity.CENTER);
        nav.setPadding(0,dp(14),0,0);
        String[] labels = {"⌂  Inicio", "＋  Comida", "▦  Calendario"};
        Runnable[] actions = {() -> showHome(), () -> showFood(), () -> showCalendar()};
        for (int i=0;i<labels.length;i++) {
            final int n=i; Button b = new Button(this); b.setText(labels[i]); b.setAllCaps(false); b.setTextSize(11);
            nav.addView(b,new LinearLayout.LayoutParams(0,dp(48),1));
            b.setOnClickListener(v -> actions[n].run());
        }
        root.addView(nav);
    }
    private EditText edit(String hint) {
        EditText e = new EditText(this); e.setSingleLine(true); e.setHint(hint); e.setTextSize(14);
        e.setPadding(dp(12),dp(9),dp(12),dp(9)); e.setBackground(bg(Color.WHITE,12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=dp(9); e.setLayoutParams(lp); return e;
    }
    private LinearLayout card(int color) {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(14),dp(13),dp(14),dp(13)); l.setBackground(bg(color,16)); return l;
    }
    private void addText(LinearLayout parent, String s, int size, int color, boolean bold) {
        TextView t = text(s,size,color,bold); t.setPadding(0,dp(2),0,dp(3)); parent.addView(t);
    }
    private TextView text(String s,int size,int color,boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT,Typeface.BOLD); return t;
    }
    private GradientDrawable bg(int color,int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private int dp(int x) { return (int)(x*getResources().getDisplayMetrics().density+0.5f); }
    private static final int BG=Color.rgb(243,246,242), DARK=Color.rgb(25,48,37),
            MUTED=Color.rgb(91,105,94), GREEN=Color.rgb(66,126,83), GREEN_DARK=Color.rgb(44,91,57);
}
