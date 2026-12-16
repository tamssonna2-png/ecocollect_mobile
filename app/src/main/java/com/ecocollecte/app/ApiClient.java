package com.ecocollecte.app;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class ApiClient {
    public static final String BASE_URL = "https://ecocollecte-backend.vercel.app/api/v1";

    public static class ApiResult {
        public int code;
        public String body;
        public boolean ok() { return code >= 200 && code < 300; }
    }

    public static ApiResult request(String method, String endpoint, JSONObject jsonBody, String token) {
        ApiResult res = new ApiResult();
        HttpURLConnection conn = null;
        try {
            URL url = new URL(BASE_URL + endpoint);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod(method);
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(15000);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            if (token != null && !token.isEmpty()) {
                conn.setRequestProperty("Authorization", "Bearer " + token);
            }
            if (jsonBody != null && (method.equals("POST") || method.equals("PATCH") || method.equals("PUT"))) {
                conn.setDoOutput(true);
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(jsonBody.toString().getBytes(StandardCharsets.UTF_8));
                }
            }
            res.code = conn.getResponseCode();
            InputStream is = res.ok() ? conn.getInputStream() : conn.getErrorStream();
            if (is != null) {
                BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                res.body = sb.toString();
            } else {
                res.body = "{}";
            }
        } catch (Exception e) {
            res.code = 0;
            res.body = "{\"detail\": \"" + e.getMessage() + "\"}";
        } finally {
            if (conn != null) conn.disconnect();
        }
        return res;
    }

    public static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences("ecocollecte_prefs", Context.MODE_PRIVATE);
    }

    public static String getToken(Context ctx) {
        return prefs(ctx).getString("access_token", "");
    }

    public static void saveSession(Context ctx, String token, String role, String email) {
        prefs(ctx).edit()
            .putString("access_token", token)
            .putString("role", role)
            .putString("email", email)
            .apply();
    }

    public static void clearSession(Context ctx) {
        prefs(ctx).edit().clear().apply();
    }
}