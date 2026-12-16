package com.ecocollecte.app;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONObject;

public class ChatbotActivity extends AppCompatActivity {
    private LinearLayout chatContainer;
    private ScrollView scroll;
    private EditText etQuestion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFF7F9F7);

        // En-tête vert
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setBackground(UiHelper.roundedBg(this, 0xFF1B8A3A, 0));
        header.setPadding(UiHelper.dp(this, 20), UiHelper.dp(this, 40),
                          UiHelper.dp(this, 20), UiHelper.dp(this, 16));
        TextView title = new TextView(this);
        title.setText("Assistant EcoCollecte");
        title.setTextSize(20);
        title.setTextColor(Color.WHITE);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        header.addView(title);
        TextView sub = new TextView(this);
        sub.setText("Posez votre question sur nos services");
        sub.setTextSize(13);
        sub.setTextColor(0xFFDDEFE0);
        sub.setPadding(0, UiHelper.dp(this, 4), 0, 0);
        header.addView(sub);
        root.addView(header);

        // Zone messages
        scroll = new ScrollView(this);
        chatContainer = new LinearLayout(this);
        chatContainer.setOrientation(LinearLayout.VERTICAL);
        chatContainer.setPadding(UiHelper.dp(this, 12), UiHelper.dp(this, 12),
                                  UiHelper.dp(this, 12), UiHelper.dp(this, 12));
        scroll.addView(chatContainer);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        root.addView(scroll, slp);

        addBubble("Assistant EcoCollecte prêt. Posez votre question !", false);

        // Barre de saisie
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setBackgroundColor(Color.WHITE);
        row.setPadding(UiHelper.dp(this, 12), UiHelper.dp(this, 8),
                        UiHelper.dp(this, 12), UiHelper.dp(this, 12));
        row.setElevation(UiHelper.dp(this, 4));

        etQuestion = UiHelper.styledField(this, "Votre question...");
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        elp.rightMargin = UiHelper.dp(this, 8);
        etQuestion.setLayoutParams(elp);
        row.addView(etQuestion);

        Button btnSend = UiHelper.primaryButton(this, "Envoyer");
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        btnSend.setLayoutParams(blp);
        row.addView(btnSend);

        root.addView(row);
        setContentView(root);

        // >>> LOGIQUE INCHANGÉE
        btnSend.setOnClickListener(v -> {
            String q = etQuestion.getText().toString().trim();
            if (q.isEmpty()) return;
            addBubble(q, true);
            etQuestion.setText("");
            new Thread(() -> {
                try {
                    JSONObject body = new JSONObject();
                    body.put("question", q);
                    ApiClient.ApiResult res = ApiClient.request("POST", "/chatbot/ask/", body, null);
                    String rep = new JSONObject(res.body).optString("reponse", "Erreur");
                    runOnUiThread(() -> addBubble(rep, false));
                } catch (Exception e) {
                    runOnUiThread(() -> addBubble("Erreur réseau.", false));
                }
            }).start();
        });
    }

    private void addBubble(String text, boolean fromUser) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(15);
        tv.setPadding(UiHelper.dp(this, 12), UiHelper.dp(this, 10),
                       UiHelper.dp(this, 12), UiHelper.dp(this, 10));
        if (fromUser) {
            tv.setBackground(UiHelper.roundedBg(this, 0xFF1B8A3A, 16));
            tv.setTextColor(Color.WHITE);
        } else {
            tv.setBackground(UiHelper.roundedBg(this, 0xFFFFFFFF, 16));
            tv.setTextColor(0xFF1A1C1A);
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = UiHelper.dp(this, 6);
        lp.bottomMargin = UiHelper.dp(this, 6);
        lp.gravity = fromUser ? Gravity.END : Gravity.START;
        lp.leftMargin = fromUser ? UiHelper.dp(this, 40) : 0;
        lp.rightMargin = fromUser ? 0 : UiHelper.dp(this, 40);
        chatContainer.addView(tv, lp);
        scroll.post(() -> scroll.fullScroll(ScrollView.FOCUS_DOWN));
    }
}