package ir.baam.demo;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.IBinder;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public final class PortalActivity extends Activity {
    private LinearLayout panel;
    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }
    private void line(String text, int size, int color, View.OnClickListener action) {
        TextView v = action == null ? new TextView(this) : new Button(this);
        v.setText(text);
        v.setGravity(Gravity.CENTER);
        v.setTextColor(color);
        v.setTextSize(size);
        v.setPadding(dp(12),dp(14),dp(12),dp(14));
        if (action != null) {
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xff5144ca);
            bg.setCornerRadius(dp(16));
            v.setBackground(bg);
            v.setOnClickListener(action);
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,-2);
        lp.bottomMargin = dp(12);
        panel.addView(v,lp);
    }
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(0xfff2f5fc);
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        panel.setGravity(Gravity.CENTER);
        int pad = dp(24);
        panel.setPadding(pad,pad,pad,pad);
        scroll.addView(panel);
        setContentView(scroll);
        line("بام",38,0xff302789,null);
        line("مدیریت ساختمان  •  نسخه آزمایشی",18,0xff192644,null);
        line("باز کردن پنل آنلاین",18,Color.WHITE,v -> openPortal());
        line("baam.donitoo.ir/app/",15,0xff394867,null);
        line("ورود به نسخه محلی قبلی",16,Color.WHITE,v -> startActivity(new Intent(this,MainActivity.class)));
        line("اطلاعات نسخه محلی جداست و به حساب آنلاین منتقل نمی‌شود.",15,0xff394867,null);
    }
    private void openPortal() {
        Intent i = new Intent(Intent.ACTION_VIEW,Uri.parse("https://baam.donitoo.ir/app/"));
        Bundle options = new Bundle();
        options.putBinder("android.support.customtabs.extra.SESSION", (IBinder)null);
        i.putExtras(options);
        i.putExtra("android.support.customtabs.extra.TOOLBAR_COLOR",0xff302789);
        try { startActivity(i); }
        catch (ActivityNotFoundException e) {
            Toast.makeText(this,"لطفاً یک مرورگر نصب یا فعال کنید.",Toast.LENGTH_LONG).show();
        }
    }
}
