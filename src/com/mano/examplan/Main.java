package com.mano.examplan;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#0F0A1C"), CARD = Color.parseColor("#1E1535"), ACC = Color.parseColor("#A78BFA"),
            TXT = Color.parseColor("#F3EEFF"), SUB = Color.parseColor("#A99CC9"), GRN = Color.parseColor("#4ADE80"), RED = Color.parseColor("#F87171"), YEL = Color.parseColor("#FACC15"), BAR = Color.parseColor("#33264F");
    SharedPreferences sp; LinearLayout body; JSONArray arr = new JSONArray(); long picked = 0; TextView pickBtn;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    long dayOf(long ms) { Calendar c = Calendar.getInstance(); c.setTimeInMillis(ms); c.set(Calendar.HOUR_OF_DAY, 12); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0); return c.getTimeInMillis(); }
    String dstr(long ms) { Calendar c = Calendar.getInstance(); c.setTimeInMillis(ms); return c.get(Calendar.DAY_OF_MONTH) + "/" + (c.get(Calendar.MONTH) + 1) + "/" + c.get(Calendar.YEAR); }
    String fmt(double d) { return d == Math.rint(d) ? String.valueOf((long) d) : String.format(Locale.US, "%.1f", d); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        try { arr = new JSONArray(sp.getString("c", "[]")); } catch (Exception e) { arr = new JSONArray(); }
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("⏳ عداد الامتحان", 28, ACC, true));
        c.addView(tv("الأيام المتبقية وكام درس تذاكر كل يوم", 14, SUB, false));
        TextView add = tv("＋ امتحان جديد", 16, Color.BLACK, true); add.setGravity(Gravity.CENTER); add.setPadding(dp(14), dp(14), dp(14), dp(14)); add.setBackground(bg(ACC, 16)); add.setOnClickListener(v -> edit()); c.addView(add, lp(14));
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); c.addView(body, lp(6));
        setContentView(sv); render();
    }

    void save() { sp.edit().putString("c", arr.toString()).apply(); render(); }

    void render() {
        body.removeAllViews();
        if (arr.length() == 0) { body.addView(tv("أضف الامتحان وموعده وعدد الدروس (أو الصفحات) اللي عليك. وكل ما تخلّص درس اضغط +١ وهيتحدث المطلوب يومياً.", 14, SUB, false), lp(10)); return; }
        List<JSONObject> l = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) { JSONObject o = arr.optJSONObject(i); if (o != null) l.add(o); }
        Collections.sort(l, (x, y) -> Long.compare(x.optLong("d"), y.optLong("d")));
        long today = dayOf(System.currentTimeMillis());
        for (final JSONObject o : l) {
            long days = Math.round((o.optLong("d") - today) / 86400000.0);
            int total = Math.max(1, o.optInt("t")), done = Math.min(total, o.optInt("k")), left = total - done;
            String head; int col;
            if (days < 0) { head = "عدّى من " + (-days) + " يوم"; col = SUB; }
            else if (days == 0) { head = "الامتحان النهاردة! بالتوفيق 🍀"; col = RED; }
            else { head = "باقي " + days + " يوم"; col = days <= 3 ? RED : days <= 7 ? YEL : GRN; }
            String plan;
            if (left == 0) plan = "خلّصت المنهج كله 🎉";
            else if (days <= 0) plan = "فاضل " + left + " من " + total;
            else plan = "فاضل " + left + " من " + total + " | المطلوب يومياً: " + fmt(Math.ceil(left * 10.0 / days) / 10.0);
            LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(14), dp(12), dp(14), dp(12)); c.setBackground(bg(CARD, 14));
            c.addView(tv(o.optString("n"), 18, TXT, true));
            c.addView(tv(dstr(o.optLong("d")), 12, SUB, false));
            c.addView(tv(head, 20, col, true), lp(6));
            LinearLayout bar = new LinearLayout(this); bar.setBackground(bg(BAR, 6));
            bar.addView(new View(this) {{ setBackground(bg(ACC, 6)); }}, new LinearLayout.LayoutParams(0, dp(10), done));
            bar.addView(new View(this), new LinearLayout.LayoutParams(0, dp(10), left));
            c.addView(bar, lp(8));
            c.addView(tv(plan, 14, TXT, false), lp(6));
            LinearLayout r = new LinearLayout(this); r.setGravity(Gravity.CENTER_VERTICAL);
            TextView p = tv("＋١ خلّصت", 14, Color.BLACK, true); p.setPadding(dp(16), dp(9), dp(16), dp(9)); p.setBackground(bg(ACC, 10)); p.setOnClickListener(v -> { try { o.put("k", Math.min(total, o.optInt("k") + 1)); } catch (Exception e) {} save(); });
            TextView m = tv("−١", 14, TXT, true); m.setPadding(dp(16), dp(9), dp(16), dp(9)); m.setBackground(bg(BAR, 10)); m.setOnClickListener(v -> { try { o.put("k", Math.max(0, o.optInt("k") - 1)); } catch (Exception e) {} save(); });
            r.addView(p); LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(-2, -2); mp.setMarginStart(dp(8)); r.addView(m, mp);
            r.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1));
            TextView del = tv("حذف", 13, RED, true); del.setOnClickListener(v -> new AlertDialog.Builder(this).setMessage("حذف الامتحان؟").setPositiveButton("حذف", (x, y) -> { for (int i = 0; i < arr.length(); i++) if (arr.optJSONObject(i) == o) { arr.remove(i); break; } save(); }).setNegativeButton("إلغاء", null).show());
            r.addView(del); c.addView(r, lp(10));
            body.addView(c, lp(10));
        }
    }

    void edit() {
        picked = 0;
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL); f.setPadding(dp(20), dp(10), dp(20), 0); f.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        final EditText n = new EditText(this); n.setHint("المادة"); f.addView(n);
        final EditText t = new EditText(this); t.setHint("عدد الدروس أو الصفحات كلها"); t.setInputType(InputType.TYPE_CLASS_NUMBER); f.addView(t);
        final EditText k = new EditText(this); k.setHint("اللي خلّصته لحد دلوقتي (اختياري)"); k.setInputType(InputType.TYPE_CLASS_NUMBER); f.addView(k);
        pickBtn = tv("📅 اختر يوم الامتحان", 15, Color.BLACK, true); pickBtn.setGravity(Gravity.CENTER); pickBtn.setPadding(dp(12), dp(12), dp(12), dp(12)); pickBtn.setBackground(bg(ACC, 12));
        pickBtn.setOnClickListener(v -> { Calendar c = Calendar.getInstance(); new DatePickerDialog(this, (d0, y, mo, d) -> { Calendar q = Calendar.getInstance(); q.set(y, mo, d); picked = dayOf(q.getTimeInMillis()); pickBtn.setText("📅 " + dstr(picked)); }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show(); });
        f.addView(pickBtn, lp(12));
        new AlertDialog.Builder(this).setTitle("امتحان جديد").setView(f).setPositiveButton("حفظ", (x, y) -> {
            try {
                int tv0 = Integer.parseInt(t.getText().toString().trim()); String ks = k.getText().toString().trim(); int kv = ks.isEmpty() ? 0 : Integer.parseInt(ks);
                String nm = n.getText().toString().trim(); if (nm.isEmpty()) nm = "امتحان";
                if (picked == 0 || tv0 <= 0) throw new Exception();
                JSONObject j = new JSONObject(); j.put("n", nm); j.put("t", tv0); j.put("k", Math.min(kv, tv0)); j.put("d", picked); arr.put(j); save();
            } catch (Exception e) { Toast.makeText(this, "اكتب عدد الدروس واختر الموعد", Toast.LENGTH_SHORT).show(); }
        }).setNegativeButton("إلغاء", null).show();
    }
}
