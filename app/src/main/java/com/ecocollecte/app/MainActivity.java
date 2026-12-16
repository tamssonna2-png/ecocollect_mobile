package com.ecocollecte.app;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {
    private boolean isRegisterMode = false;
    private EditText etEmail, etPassword, etPasswordConfirm, etNom, etTel, etAdresse, etQuartier;
    private Button btnSubmit, btnToggle;
    private TextView tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!ApiClient.getToken(this).isEmpty()) {
            startActivity(new Intent(this, DashboardActivity.class));
            finish();
            return;
        }

        ScrollView scroll = new ScrollView(this);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(UiHelper.dp(this, 20), UiHelper.dp(this, 32),
                          UiHelper.dp(this, 20), UiHelper.dp(this, 24));
        layout.setBackgroundColor(0xFFF7F9F7);

        // Bandeau vert
        LinearLayout banner = new LinearLayout(this);
        banner.setOrientation(LinearLayout.VERTICAL);
        banner.setBackground(UiHelper.roundedBg(this, 0xFF1B8A3A, 20));
        banner.setPadding(UiHelper.dp(this, 20), UiHelper.dp(this, 24),
                          UiHelper.dp(this, 20), UiHelper.dp(this, 24));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        blp.bottomMargin = UiHelper.dp(this, 24);
        banner.setLayoutParams(blp);

        TextView title = new TextView(this);
        title.setText("EcoCollecte");
        title.setTextSize(28);
        title.setTextColor(Color.WHITE);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        banner.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Votre service de collecte de déchets ménagers");
        subtitle.setTextSize(14);
        subtitle.setTextColor(0xFFDDEFE0);
        subtitle.setPadding(0, UiHelper.dp(this, 6), 0, 0);
        banner.addView(subtitle);

        layout.addView(banner);

        // Champs
        etEmail = UiHelper.styledField(this, "E-mail");
        layout.addView(etEmail);

        etPassword = UiHelper.styledField(this, "Mot de passe (min. 8 caractères)");
        etPassword.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etPassword);

        etPasswordConfirm = UiHelper.styledField(this, "Confirmer le mot de passe");
        etPasswordConfirm.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        etPasswordConfirm.setVisibility(View.GONE);
        layout.addView(etPasswordConfirm);

        etNom = UiHelper.styledField(this, "Prénom et Nom");
        etNom.setVisibility(View.GONE);
        layout.addView(etNom);

        etTel = UiHelper.styledField(this, "Téléphone (ex: 699001122)");
        etTel.setVisibility(View.GONE);
        layout.addView(etTel);

        etQuartier = UiHelper.styledField(this, "Votre quartier (ex: Bastos, Etoudi...)");
        etQuartier.setVisibility(View.GONE);
        layout.addView(etQuartier);

        etAdresse = UiHelper.styledField(this, "Adresse précise (ex: Rue 1234)");
        etAdresse.setVisibility(View.GONE);
        layout.addView(etAdresse);

        btnSubmit = UiHelper.primaryButton(this, "Se connecter");
        layout.addView(btnSubmit);

        btnToggle = UiHelper.ghostButton(this, "Pas de compte ? S'inscrire");
        layout.addView(btnToggle);

        tvStatus = UiHelper.errorText(this, "");
        tvStatus.setPadding(0, UiHelper.dp(this, 8), 0, 0);
        layout.addView(tvStatus);

        scroll.addView(layout);
        setContentView(scroll);

        btnToggle.setOnClickListener(v -> {
            isRegisterMode = !isRegisterMode;
            int vis = isRegisterMode ? View.VISIBLE : View.GONE;
            etPasswordConfirm.setVisibility(vis);
            etNom.setVisibility(vis);
            etTel.setVisibility(vis);
            etQuartier.setVisibility(vis);
            etAdresse.setVisibility(vis);
            btnSubmit.setText(isRegisterMode ? "Créer un compte Client" : "Se connecter");
            btnToggle.setText(isRegisterMode ? "Déjà inscrit ? Se connecter"
                                             : "Pas de compte ? S'inscrire");
        });

        btnSubmit.setOnClickListener(v -> submitAuth());
    }

    private void submitAuth() {
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();
        if (email.isEmpty() || pass.isEmpty()) {
            tvStatus.setText("Veuillez remplir e-mail et mot de passe.");
            return;
        }
        if (isRegisterMode) {
            if (pass.length() < 8) {
                tvStatus.setText("Le mot de passe doit contenir au moins 8 caractères.");
                return;
            }
            String passConfirm = etPasswordConfirm.getText().toString().trim();
            if (!pass.equals(passConfirm)) {
                tvStatus.setText("Les deux mots de passe ne correspondent pas.");
                return;
            }
        }

        tvStatus.setText("Connexion en cours...");
        btnSubmit.setEnabled(false);

        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("email", email);
                body.put("password", pass);
                String endpoint = "/auth/login/";
                if (isRegisterMode) {
                    endpoint = "/auth/register/";
                    String q = etQuartier.getText().toString().trim();
                    body.put("password_confirm", etPasswordConfirm.getText().toString().trim());
                    body.put("first_name", etNom.getText().toString().trim());
                    body.put("telephone", etTel.getText().toString().trim());
                    body.put("quartier", q);
                    body.put("zone_nom", q);
                    body.put("adresse", etAdresse.getText().toString().trim());
                }

                ApiClient.ApiResult res = ApiClient.request("POST", endpoint, body, null);
                if (res.ok()) {
                    JSONObject json = new JSONObject(res.body);
                    String token = json.getString("access");
                    ApiClient.ApiResult meRes = ApiClient.request("GET", "/users/me/", null, token);
                    String role = "CLIENT";
                    if (meRes.ok()) {
                        role = new JSONObject(meRes.body).optString("role", "CLIENT");
                    }
                    final String finalRole = role;
                    runOnUiThread(() -> {
                        if (isRegisterMode) {
                            showOtpDialog(email, token, finalRole);
                        } else {
                            ApiClient.saveSession(this, token, finalRole, email);
                            startActivity(new Intent(this, DashboardActivity.class));
                            finish();
                        }
                    });
                } else {
                    runOnUiThread(() -> {
                        btnSubmit.setEnabled(true);
                        tvStatus.setText("Erreur (" + res.code + ") : " + res.body);
                    });
                }
            } catch (Exception e) {
                runOnUiThread(() -> {
                    btnSubmit.setEnabled(true);
                    tvStatus.setText("Erreur : " + e.getMessage());
                });
            }
        }).start();
    }

    // Fenêtre OTP stylée (logique identique à ton fichier)
    private void showOtpDialog(String email, String token, String role) {
        // Conteneur global du dialog
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(UiHelper.dp(this, 20), UiHelper.dp(this, 8),
                        UiHelper.dp(this, 20), UiHelper.dp(this, 8));
        root.setBackgroundColor(Color.WHITE);

        // Bandeau de titre dans le dialog
        TextView title = new TextView(this);
        title.setText("Vérification e-mail");
        title.setTextSize(18);
        title.setTextColor(0xFF0F5E27);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setPadding(0, 0, 0, UiHelper.dp(this, 6));
        root.addView(title);

        TextView message = new TextView(this);
        message.setText("Un code à 6 chiffres a été envoyé à " + email);
        message.setTextSize(14);
        message.setTextColor(0xFF5F6B5F);
        message.setPadding(0, 0, 0, UiHelper.dp(this, 12));
        root.addView(message);

        // Champ OTP stylé
        EditText etOtp = UiHelper.styledField(this, "Code OTP (6 chiffres)");
        etOtp.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        etOtp.setTextSize(18);
        etOtp.setGravity(android.view.Gravity.CENTER);
        etOtp.setLetterSpacing(0.3f);
        root.addView(etOtp);

        new AlertDialog.Builder(this)
            .setView(root)
            .setCancelable(false)
            .setPositiveButton("Vérifier", (d, w) -> {
                String code = etOtp.getText().toString().trim();
                new Thread(() -> {
                    try {
                        JSONObject body = new JSONObject();
                        body.put("email", email);
                        body.put("otp_code", code);
                        ApiClient.ApiResult vRes = ApiClient.request("POST", "/auth/verify-otp/", body, null);
                        runOnUiThread(() -> {
                            if (vRes.ok()) {
                                ApiClient.saveSession(this, token, role, email);
                                Toast.makeText(this, "E-mail vérifié !", Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(this, DashboardActivity.class));
                                finish();
                            } else {
                                btnSubmit.setEnabled(true);
                                tvStatus.setText("Code OTP invalide.");
                                showOtpDialog(email, token, role);
                            }
                        });
                    } catch (Exception ignored) {}
                }).start();
            })
            .setNeutralButton("Renvoyer", (d, w) -> new Thread(() -> {
                try {
                    JSONObject body = new JSONObject();
                    body.put("email", email);
                    ApiClient.request("POST", "/auth/send-otp/", body, null);
                } catch (Exception ignored) {}
                runOnUiThread(() -> showOtpDialog(email, token, role));
            }).start())
            .setNegativeButton("Annuler", (d, w) -> {
                btnSubmit.setEnabled(true);
                tvStatus.setText("Vérification annulée.");
            })
            .show();
    }
}