package hu.afi.qwirklescore.sync;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import hu.afi.qwirklescore.BuildConfig;

public final class ApiClient {
    private ApiClient() {}
    public static JSONObject request(String method, String path, JSONObject body, String token) throws Exception {
        URL url = new URL(BuildConfig.SYNC_BASE_URL + path); HttpURLConnection c = (HttpURLConnection) url.openConnection();
        c.setRequestMethod(method); c.setConnectTimeout(10000); c.setReadTimeout(15000); c.setRequestProperty("Accept", "application/json");
        if (token != null) c.setRequestProperty("Authorization", "Bearer " + token);
        if (body != null) { c.setDoOutput(true); c.setRequestProperty("Content-Type", "application/json"); try (OutputStream out = c.getOutputStream()) { out.write(body.toString().getBytes(StandardCharsets.UTF_8)); } }
        int status = c.getResponseCode(); InputStream stream = status >= 200 && status < 300 ? c.getInputStream() : c.getErrorStream();
        StringBuilder text = new StringBuilder(); if (stream != null) try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) { String line; while ((line = reader.readLine()) != null) text.append(line); }
        if (status < 200 || status >= 300) throw new ApiException(status, text.toString());
        return text.length() == 0 ? new JSONObject() : new JSONObject(text.toString());
    }
    public static final class ApiException extends Exception {
        public final int status; public ApiException(int status, String message) { super(message); this.status = status; }
    }
}
