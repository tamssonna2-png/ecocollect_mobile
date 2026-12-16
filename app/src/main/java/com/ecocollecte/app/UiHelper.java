package com.ecocollecte.app;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;

public class UiHelper {

    // Dégradé vert → vert foncé pour les titres / bandeaux
    public static GradientDrawable greenBanner(Context ctx) {
        GradientDrawable gd = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[]{ Color.parseColor("#1B8A3A"), Color.parseColor("#0F5E27") });
        gd.setCornerRadii(new float[]{0,0,0,0,0,0,0,0});
        return gd;
    }

    public static GradientDrawable roundedBg(Context ctx, int color, float radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        float r = radiusDp * ctx.getResources().getDisplayMetrics().density;
        gd.setCornerRadius(r);
        return gd;
    }

    public static GradientDrawable outlinedField(Context ctx, int fillColor, int strokeColor) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fillColor);
        gd.setStroke(dp(ctx, 1), strokeColor);
        gd.setCornerRadius(dp(ctx, 12));
        return gd;
    }

    public static int dp(Context ctx, float dp) {
        return (int)(dp * ctx.getResources().getDisplayMetrics().density);
    }

    // --- Boutons ---

    public static Button primaryButton(Context ctx, String text) {
        Button b = new Button(ctx);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setTextSize(15);
        b.setBackground(roundedBg(ctx, Color.parseColor("#1B8A3A"), 14));
        b.setPadding(dp(ctx, 16), dp(ctx, 12), dp(ctx, 16), dp(ctx, 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(ctx, 8);
        lp.bottomMargin = dp(ctx, 8);
        b.setLayoutParams(lp);
        return b;
    }

    public static Button dangerButton(Context ctx, String text) {
        Button b = primaryButton(ctx, text);
        b.setBackground(roundedBg(ctx, Color.parseColor("#D32F2F"), 14));
        return b;
    }

    public static Button ghostButton(Context ctx, String text) {
        Button b = new Button(ctx);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(Color.parseColor("#1B8A3A"));
        b.setTextSize(15);
        b.setBackground(roundedBg(ctx, Color.parseColor("#E6F4EA"), 14));
        b.setPadding(dp(ctx, 16), dp(ctx, 12), dp(ctx, 16), dp(ctx, 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(ctx, 8);
        lp.bottomMargin = dp(ctx, 8);
        b.setLayoutParams(lp);
        return b;
    }

    // --- Champs ---

    public static EditText styledField(Context ctx, String hint) {
        EditText et = new EditText(ctx);
        et.setHint(hint);
        et.setTextSize(15);
        et.setTextColor(Color.parseColor("#1A1C1A"));
        et.setHintTextColor(Color.parseColor("#8A968A"));
        et.setBackground(outlinedField(ctx,
                Color.parseColor("#FFFFFF"),
                Color.parseColor("#D7E0D7")));
        et.setPadding(dp(ctx, 14), dp(ctx, 12), dp(ctx, 14), dp(ctx, 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(ctx, 6);
        lp.bottomMargin = dp(ctx, 6);
        et.setLayoutParams(lp);
        return et;
    }

    // --- Textes ---

    public static TextView sectionTitle(Context ctx, String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(18);
        tv.setTextColor(Color.parseColor("#0F5E27"));
        tv.setTypeface(null, android.graphics.Typeface.BOLD);
        tv.setPadding(0, dp(ctx, 18), 0, dp(ctx, 8));
        return tv;
    }

    public static TextView bodyText(Context ctx, String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(15);
        tv.setTextColor(Color.parseColor("#1A1C1A"));
        tv.setLineSpacing(dp(ctx, 2), 1f);
        tv.setPadding(0, dp(ctx, 4), 0, dp(ctx, 10));
        return tv;
    }

    public static TextView errorText(Context ctx, String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(14);
        tv.setTextColor(Color.parseColor("#D32F2F"));
        tv.setPadding(0, dp(ctx, 8), 0, 0);
        return tv;
    }

    // --- Carte ---

    public static LinearLayout card(Context ctx) {
        LinearLayout c = new LinearLayout(ctx);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(roundedBg(ctx, Color.WHITE, 16));
        c.setPadding(dp(ctx, 16), dp(ctx, 16), dp(ctx, 16), dp(ctx, 16));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(ctx, 12);
        c.setLayoutParams(lp);
        c.setElevation(dp(ctx, 2));
        return c;
    }
}