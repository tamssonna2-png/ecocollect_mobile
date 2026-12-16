package com.ecocollecte.app;

import android.graphics.Color;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class SubscriptionActivity extends AppCompatActivity {
    private LinearLayout container;
    private String token;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        token = ApiClient.getToken(this);

        // Racine : en-tête vert + zone scrollable
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFF7F9F7);

        // En-tête
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setBackground(UiHelper.roundedBg(this, 0xFF1B8A3A, 0));
        header.setPadding(UiHelper.dp(this, 20), UiHelper.dp(this, 40),
                          UiHelper.dp(this, 20), UiHelper.dp(this, 16));

        TextView headerTitle = new TextView(this);
        headerTitle.setText("Abonnement");
        headerTitle.setTextSize(22);
        headerTitle.setTextColor(Color.WHITE);
        headerTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        header.addView(headerTitle);

        TextView headerSub = new TextView(this);
        headerSub.setText("Choisissez le forfait adapté à vos besoins");
        headerSub.setTextSize(13);
        headerSub.setTextColor(0xFFDDEFE0);
        headerSub.setPadding(0, UiHelper.dp(this, 4), 0, 0);
        header.addView(headerSub);
        root.addView(header);

        // Zone scrollable
        ScrollView scroll = new ScrollView(this);
        container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(UiHelper.dp(this, 16), UiHelper.dp(this, 16),
                              UiHelper.dp(this, 16), UiHelper.dp(this, 24));
        scroll.addView(container);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        root.addView(scroll, slp);

        setContentView(root);
        loadPlans();
    }

    // >>> LOGIQUE INCHANGÉE
    private void loadPlans() {
        // Petit indicateur de chargement
        container.removeAllViews();
        TextView loading = UiHelper.bodyText(this, "Chargement des forfaits...");
        loading.setTextColor(0xFF5F6B5F);
        container.addView(loading);

        new Thread(() -> {
            ApiClient.ApiResult res = ApiClient.request("GET", "/plans/", null, token);
            runOnUiThread(() -> {
                container.removeAllViews();
                try {
                    JSONArray arr = new JSONArray(res.body);

                    TextView intro = UiHelper.bodyText(this,
                            "Souscrivez à un forfait puis choisissez vos créneaux de collecte.");
                    container.addView(intro);

                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject p = arr.getJSONObject(i);
                        int planId = p.getInt("id");

                        // Carte forfait
                        LinearLayout card = UiHelper.card(this);

                        TextView nom = new TextView(this);
                        nom.setText(p.getString("nom"));
                        nom.setTextSize(18);
                        nom.setTextColor(0xFF0F5E27);
                        nom.setTypeface(null, android.graphics.Typeface.BOLD);
                        card.addView(nom);

                        TextView tarif = new TextView(this);
                        tarif.setText(p.getInt("tarif_mensuel") + " FCFA / mois");
                        tarif.setTextSize(16);
                        tarif.setTextColor(0xFF1A1C1A);
                        tarif.setPadding(0, UiHelper.dp(this, 4), 0, UiHelper.dp(this, 8));
                        card.addView(tarif);

                        // Description éventuelle si présente dans le JSON
                        String desc = p.optString("description", "");
                        if (!desc.isEmpty()) {
                            TextView tvDesc = new TextView(this);
                            tvDesc.setText(desc);
                            tvDesc.setTextSize(13);
                            tvDesc.setTextColor(0xFF5F6B5F);
                            tvDesc.setPadding(0, 0, 0, UiHelper.dp(this, 8));
                            card.addView(tvDesc);
                        }

                        Button b = UiHelper.primaryButton(this, "Souscrire");
                        b.setOnClickListener(v -> subscribeAndPay(planId));
                        card.addView(b);

                        container.addView(card);
                    }
                } catch (Exception e) {
                    Toast.makeText(this, "Erreur chargement plans", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }

    // >>> LOGIQUE INCHANGÉE
    private void subscribeAndPay(int planId) {
        new Thread(() -> {
            try {
                JSONObject subBody = new JSONObject();
                subBody.put("plan", planId);
                subBody.put("methode", "MOBILE_MONEY");
                ApiClient.ApiResult subRes = ApiClient.request("POST", "/subscriptions/", subBody, token);
                if (!subRes.ok()) return;

                JSONObject subJson = new JSONObject(subRes.body);
                int subId = subJson.getJSONObject("subscription").getInt("id");
                int payId = subJson.getJSONObject("payment").getInt("id");

                JSONObject payBody = new JSONObject();
                payBody.put("payment_id", payId);
                payBody.put("methode", "MOBILE_MONEY");
                ApiClient.request("POST", "/payments/", payBody, token);

                ApiClient.ApiResult slotsRes = ApiClient.request("GET", "/slots/", null, token);
                JSONArray slots = new JSONArray(slotsRes.body);

                runOnUiThread(() -> showSlotPicker(subId, slots));
            } catch (Exception ignored) {}
        }).start();
    }

    // >>> LOGIQUE INCHANGÉE, mise en page modernisée
    private void showSlotPicker(int subId, JSONArray slots) {
        container.removeAllViews();

        // Bandeau de succès (vert)
        LinearLayout success = new LinearLayout(this);
        success.setOrientation(LinearLayout.VERTICAL);
        success.setBackground(UiHelper.roundedBg(this, 0xFFE6F4EA, 12));
        success.setPadding(UiHelper.dp(this, 14), UiHelper.dp(this, 12),
                            UiHelper.dp(this, 14), UiHelper.dp(this, 12));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        slp.bottomMargin = UiHelper.dp(this, 16);
        success.setLayoutParams(slp);

        TextView tvOk = new TextView(this);
        tvOk.setText("Abonnement activé !");
        tvOk.setTextSize(16);
        tvOk.setTextColor(0xFF0F5E27);
        tvOk.setTypeface(null, android.graphics.Typeface.BOLD);
        success.addView(tvOk);

        TextView tvOkSub = new TextView(this);
        tvOkSub.setText("Choisissez vos créneaux ci-dessous ou ajoutez votre propre horaire.");
        tvOkSub.setTextSize(13);
        tvOkSub.setTextColor(0xFF5F6B5F);
        tvOkSub.setPadding(0, UiHelper.dp(this, 4), 0, 0);
        success.addView(tvOkSub);
        container.addView(success);

        // Section créneaux existants
        container.addView(UiHelper.sectionTitle(this, "Créneaux disponibles"));

        List<CheckBox> boxes = new ArrayList<>();
        for (int i = 0; i < slots.length(); i++) {
            try {
                JSONObject s = slots.getJSONObject(i);
                CheckBox cb = new CheckBox(this);
                cb.setText(s.getString("zone_nom") + " — " + s.getString("jour_semaine")
                        + " (" + s.getString("heure_debut") + ")");
                cb.setTextSize(15);
                cb.setTextColor(0xFF1A1C1A);
                cb.setPadding(UiHelper.dp(this, 4), UiHelper.dp(this, 8),
                              UiHelper.dp(this, 4), UiHelper.dp(this, 8));
                cb.setTag(s.getInt("id"));
                boxes.add(cb);
                container.addView(cb);
            } catch (Exception ignored) {}
        }

        // Section créneau personnalisé
        container.addView(UiHelper.sectionTitle(this, "Ou ajouter votre propre horaire (optionnel)"));

        LinearLayout customCard = UiHelper.card(this);

        EditText etJour = UiHelper.styledField(this, "Jour (ex: Samedi)");
        customCard.addView(etJour);

        EditText etDebut = UiHelper.styledField(this, "Heure début (ex: 09:00)");
        customCard.addView(etDebut);

        EditText etFin = UiHelper.styledField(this, "Heure fin (ex: 12:00)");
        customCard.addView(etFin);

        container.addView(customCard);

        // Bouton enregistrer
        Button btnSave = UiHelper.primaryButton(this, "Enregistrer mes créneaux");
        btnSave.setOnClickListener(v -> new Thread(() -> {
            try {
                JSONArray ids = new JSONArray();
                for (CheckBox cb : boxes) {
                    if (cb.isChecked()) ids.put(cb.getTag());
                }
                JSONArray custom = new JSONArray();
                String j = etJour.getText().toString().trim();
                if (!j.isEmpty()) {
                    JSONObject cs = new JSONObject();
                    cs.put("jour_semaine", j);
                    cs.put("heure_debut", etDebut.getText().toString().trim().isEmpty()
                            ? "08:00" : etDebut.getText().toString().trim());
                    cs.put("heure_fin", etFin.getText().toString().trim().isEmpty()
                            ? "11:00" : etFin.getText().toString().trim());
                    custom.put(cs);
                }
                JSONObject body = new JSONObject();
                body.put("slot_ids", ids);
                body.put("custom_slots", custom);
                ApiClient.ApiResult r = ApiClient.request(
                        "POST", "/subscriptions/" + subId + "/slots/", body, token);
                runOnUiThread(() -> {
                    Toast.makeText(this,
                            r.ok() ? "Planning enregistré !" : r.body,
                            Toast.LENGTH_LONG).show();
                    if (r.ok()) finish();
                });
            } catch (Exception ignored) {}
        }).start());
        container.addView(btnSave);
    }
}