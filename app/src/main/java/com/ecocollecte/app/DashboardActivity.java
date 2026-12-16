package com.ecocollecte.app;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import org.json.JSONArray;
import org.json.JSONObject;

public class DashboardActivity extends AppCompatActivity {
    private LinearLayout container;
    private String token, role;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        token = ApiClient.getToken(this);
        role = ApiClient.prefs(this).getString("role", "CLIENT");

        // Layout racine : conteneur vertical
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFF7F9F7);

        // En-tête vert
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setBackground(UiHelper.roundedBg(this, 0xFF1B8A3A, 0));
        header.setPadding(UiHelper.dp(this, 20), UiHelper.dp(this, 40),
                          UiHelper.dp(this, 20), UiHelper.dp(this, 20));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        header.setLayoutParams(hlp);

        TextView headerTitle = new TextView(this);
        headerTitle.setText("EcoCollecte");
        headerTitle.setTextSize(22);
        headerTitle.setTextColor(Color.WHITE);
        headerTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        header.addView(headerTitle);

        TextView headerSub = new TextView(this);
        headerSub.setText("Tableau de bord — " + role);
        headerSub.setTextSize(13);
        headerSub.setTextColor(0xFFDDEFE0);
        headerSub.setPadding(0, UiHelper.dp(this, 4), 0, 0);
        header.addView(headerSub);

        root.addView(header);

        // Zone scrollable centrale
        ScrollView scroll = new ScrollView(this);
        container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(UiHelper.dp(this, 16), UiHelper.dp(this, 16),
                              UiHelper.dp(this, 16), UiHelper.dp(this, 16));
        scroll.addView(container);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        root.addView(scroll, slp);

        // Bottom navigation
        bottomNav = new BottomNavigationView(this);
        bottomNav.getMenu().add(0, 1, 0, "Accueil")
                .setIcon(android.R.drawable.ic_menu_view);
        bottomNav.getMenu().add(0, 2, 1, "Chatbot")
                .setIcon(android.R.drawable.ic_menu_send);
        bottomNav.getMenu().add(0, 3, 2, "Déconnexion")
                .setIcon(android.R.drawable.ic_menu_close_clear_cancel);
        bottomNav.setBackgroundColor(Color.WHITE);
        bottomNav.setElevation(UiHelper.dp(this, 8));
        bottomNav.setSelectedItemId(1);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == 1) { loadDashboard(); return true; }
            if (id == 2) { startActivity(new Intent(this, ChatbotActivity.class)); return true; }
            if (id == 3) {
                ApiClient.clearSession(this);
                startActivity(new Intent(this, MainActivity.class));
                finish();
                return true;
            }
            return false;
        });

        root.addView(bottomNav);
        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboard();
        if (bottomNav != null) bottomNav.setSelectedItemId(1);
    }

    // >>> LOGIQUE INCHANGÉE : loadDashboard / renderDashboard / etc.
    private void loadDashboard() {
        container.removeAllViews();
        TextView loading = UiHelper.bodyText(this, "Chargement du tableau de bord...");
        loading.setTextColor(0xFF5F6B5F);
        container.addView(loading);

        new Thread(() -> {
            ApiClient.ApiResult res = ApiClient.request("GET", "/dashboard/", null, token);
            String jsonStr;
            boolean offline = false;
            if (res.ok()) {
                jsonStr = res.body;
                ApiClient.prefs(this).edit().putString("cached_dashboard", jsonStr).apply();
            } else {
                jsonStr = ApiClient.prefs(this).getString("cached_dashboard", "");
                offline = true;
            }
            final String finalJson = jsonStr;
            final boolean isOffline = offline;
            runOnUiThread(() -> renderDashboard(finalJson, isOffline));
        }).start();
    }

    private void renderDashboard(String jsonStr, boolean isOffline) {
        container.removeAllViews();
        addTitle("Tableau de bord — " + role + (isOffline ? " (Hors-ligne)" : ""));

        if (jsonStr == null || jsonStr.isEmpty()) {
            addText("Impossible de joindre le serveur.");
        } else {
            try {
                JSONObject data = new JSONObject(jsonStr);
                String r = data.optString("role", role);
                if (r.equals("CLIENT")) renderClient(data);
                else if (r.equals("AGENT")) renderAgent(data);
                else renderAdmin(data);
            } catch (Exception e) {
                addText("Erreur d'affichage : " + e.getMessage());
            }
        }

        Button btnRefresh = UiHelper.ghostButton(this, "Actualiser");
        btnRefresh.setOnClickListener(v -> loadDashboard());
        container.addView(btnRefresh);
    }

    private void renderClient(JSONObject data) throws Exception {
        JSONObject sub = data.optJSONObject("abonnement");
        LinearLayout c1 = UiHelper.card(this);
        if (sub != null) {
            JSONObject plan = sub.getJSONObject("plan_detail");
            addTextTo(c1, "Abonnement actif",
                     plan.getString("nom") + " — " + plan.getInt("tarif_mensuel") + " FCFA/mois");
        } else {
            addTextTo(c1, "Abonnement", "Aucun abonnement actif.");
        }
        container.addView(c1);

        JSONObject quota = data.getJSONObject("quota");
        LinearLayout c2 = UiHelper.card(this);
        addTextTo(c2, "Quota de la semaine",
                quota.getDouble("total_semaine_kg") + " / " + quota.getDouble("quota_kg") + " kg");
        addTextTo(c2, "Excédent",
                quota.getDouble("excedent_kg") + " kg — Frais : " + quota.getInt("frais_supp") + " FCFA");
        container.addView(c2);

        Button btnSub = UiHelper.primaryButton(this, "Souscrire / Choisir mes jours");
        btnSub.setOnClickListener(v -> startActivity(new Intent(this, SubscriptionActivity.class)));
        container.addView(btnSub);

        Button btnOnDemand = UiHelper.ghostButton(this, "Demander une collecte à la demande");
        btnOnDemand.setOnClickListener(v -> showOnDemandDialog());
        container.addView(btnOnDemand);

        JSONArray collectes = data.optJSONArray("prochaines_collectes");
        if (collectes != null && collectes.length() > 0) {
            addTitle("Prochaines collectes");
            for (int i = 0; i < collectes.length(); i++) {
                JSONObject c = collectes.getJSONObject(i);
                LinearLayout card = UiHelper.card(this);
                addTextTo(card, c.getString("date_prevue"),
                        c.getString("type") + " — " + c.getString("statut"));
                container.addView(card);
            }
        }

        JSONArray pays = data.optJSONArray("paiements_en_attente");
        if (pays != null && pays.length() > 0) {
            addTitle("Paiements en attente");
            for (int i = 0; i < pays.length(); i++) {
                JSONObject p = pays.getJSONObject(i);
                int payId = p.getInt("id");
                Button b = UiHelper.ghostButton(this,
                        "Payer " + p.getInt("montant") + " FCFA (" + p.getString("type") + ")");
                b.setOnClickListener(v -> payerEnLigne(payId));
                container.addView(b);
            }
        }
    }

    private void renderAgent(JSONObject data) throws Exception {
        LinearLayout c = UiHelper.card(this);
        addTextTo(c, "Activité",
                "À faire : " + data.getInt("collectes_a_faire")
                + "\nFaites : " + data.getInt("collectes_faites")
                + "\nTotal : " + data.getDouble("total_kg") + " kg");
        container.addView(c);

        addTitle("Mes tournées");
        JSONArray tournees = data.getJSONArray("tournees");
        for (int i = 0; i < tournees.length(); i++) {
            JSONObject t = tournees.getJSONObject(i);
            int colId = t.getInt("id");
            Button b = UiHelper.primaryButton(this,
                    "#" + colId + " " + t.optString("client_nom")
                    + " — " + t.getString("statut"));
            b.setOnClickListener(v -> showAgentCollectDialog(colId));
            container.addView(b);
        }
    }

    private void renderAdmin(JSONObject data) throws Exception {
        LinearLayout c = UiHelper.card(this);
        addTextTo(c, "Statistiques",
                "Clients : " + data.getInt("nb_clients")
                + "\nAgents : " + data.getInt("nb_agents")
                + "\nAbonnements actifs : " + data.getInt("abonnements_actifs")
                + "\nRevenus : " + data.getInt("revenus_fcfa") + " FCFA"
                + "\nCollectes faites : " + data.getInt("collectes_faites")
                + "\nDemandes en attente : " + data.getInt("demandes_en_attente"));
        container.addView(c);

        Button btnEval = UiHelper.primaryButton(this, "Évaluer le Chatbot");
        btnEval.setOnClickListener(v -> evaluateChatbot());
        container.addView(btnEval);

        Button btnAddAgent = UiHelper.ghostButton(this, "Créer un compte Agent");
        btnAddAgent.setOnClickListener(v -> showCreateAgentDialog());
        container.addView(btnAddAgent);
    }

    // ---- Dialogues : logique inchangée, juste des champs stylés ----

    private void showOnDemandDialog() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(UiHelper.dp(this, 20), UiHelper.dp(this, 8),
                       UiHelper.dp(this, 20), UiHelper.dp(this, 8));

        EditText etPoids = UiHelper.styledField(this, "Poids estimé (kg)");
        etPoids.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        EditText etAdr = UiHelper.styledField(this, "Adresse complète");
        box.addView(etPoids);
        box.addView(etAdr);

        new AlertDialog.Builder(this)
            .setTitle("Collecte à la demande")
            .setView(box)
            .setPositiveButton("Envoyer", (d, w) -> new Thread(() -> {
                try {
                    JSONObject body = new JSONObject();
                    body.put("poids_estime_kg", Double.parseDouble(etPoids.getText().toString()));
                    body.put("date_souhaitee", "2026-12-20T10:00:00Z");
                    body.put("adresse", etAdr.getText().toString());
                    ApiClient.ApiResult res = ApiClient.request("POST", "/ondemand/", body, token);
                    runOnUiThread(() -> {
                        Toast.makeText(this, res.ok() ? "Demande envoyée !" : "Erreur",
                                Toast.LENGTH_SHORT).show();
                        loadDashboard();
                    });
                } catch (Exception ignored) {}
            }).start())
            .setNegativeButton("Annuler", null)
            .show();
    }

    private void showAgentCollectDialog(int colId) {
        EditText etPoids = UiHelper.styledField(this, "Poids collecté (kg)");
        etPoids.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);

        new AlertDialog.Builder(this)
            .setTitle("Valider la collecte #" + colId)
            .setView(etPoids)
            .setPositiveButton("Valider FAITE", (d, w) -> new Thread(() -> {
                try {
                    JSONObject body = new JSONObject();
                    body.put("poids_kg", Double.parseDouble(etPoids.getText().toString()));
                    body.put("statut", "FAITE");
                    ApiClient.ApiResult res = ApiClient.request(
                            "PATCH", "/collections/" + colId + "/", body, token);
                    runOnUiThread(() -> {
                        Toast.makeText(this, res.ok() ? "Collecte validée !" : "Erreur",
                                Toast.LENGTH_SHORT).show();
                        loadDashboard();
                    });
                } catch (Exception ignored) {}
            }).start())
            .setNegativeButton("Annuler", null)
            .show();
    }

    private void payerEnLigne(int payId) {
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("payment_id", payId);
                body.put("methode", "MOBILE_MONEY");
                ApiClient.ApiResult res = ApiClient.request("POST", "/payments/", body, token);
                runOnUiThread(() -> {
                    Toast.makeText(this,
                            res.ok() ? "Paiement réussi ! Reçu généré." : "Échec paiement",
                            Toast.LENGTH_LONG).show();
                    loadDashboard();
                });
            } catch (Exception ignored) {}
        }).start();
    }

    private void evaluateChatbot() {
        new Thread(() -> {
            ApiClient.ApiResult res = ApiClient.request(
                    "POST", "/chatbot/evaluate/", new JSONObject(), token);
            runOnUiThread(() -> new AlertDialog.Builder(this)
                .setTitle("Benchmark Chatbot")
                .setMessage(res.body)
                .setPositiveButton("OK", null)
                .show());
        }).start();
    }

    private void showCreateAgentDialog() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(UiHelper.dp(this, 20), UiHelper.dp(this, 8),
                       UiHelper.dp(this, 20), UiHelper.dp(this, 8));
        EditText etMail = UiHelper.styledField(this, "E-mail de l'agent");
        EditText etNom = UiHelper.styledField(this, "Nom complet");
        EditText etPass = UiHelper.styledField(this, "Mot de passe (min. 8 caractères)");
        box.addView(etMail);
        box.addView(etNom);
        box.addView(etPass);

        new AlertDialog.Builder(this)
            .setTitle("Nouvel Agent de collecte")
            .setView(box)
            .setPositiveButton("Créer", (d, w) -> new Thread(() -> {
                try {
                    JSONObject body = new JSONObject();
                    body.put("email", etMail.getText().toString().trim());
                    body.put("first_name", etNom.getText().toString().trim());
                    body.put("password", etPass.getText().toString().trim());
                    ApiClient.ApiResult res = ApiClient.request("POST", "/collectors/", body, token);
                    runOnUiThread(() -> {
                        Toast.makeText(this,
                                res.ok() ? "Agent créé !" : "Erreur : " + res.body,
                                Toast.LENGTH_LONG).show();
                        loadDashboard();
                    });
                } catch (Exception ignored) {}
            }).start())
            .setNegativeButton("Annuler", null)
            .show();
    }

    // ---- Helpers d'affichage ----

    private void addTitle(String txt) {
        container.addView(UiHelper.sectionTitle(this, txt));
    }

    private void addText(String txt) {
        container.addView(UiHelper.bodyText(this, txt));
    }

    private void addTextTo(LinearLayout parent, String label, String value) {
        TextView l = new TextView(this);
        l.setText(label);
        l.setTextSize(13);
        l.setTextColor(0xFF5F6B5F);
        l.setPadding(0, UiHelper.dp(this, 2), 0, UiHelper.dp(this, 2));
        parent.addView(l);

        TextView v = new TextView(this);
        v.setText(value);
        v.setTextSize(16);
        v.setTextColor(0xFF1A1C1A);
        v.setTypeface(null, android.graphics.Typeface.BOLD);
        v.setPadding(0, 0, 0, UiHelper.dp(this, 8));
        parent.addView(v);
    }
}