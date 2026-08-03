package hu.afi.qwirklescore.sync;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AuthService {
    public interface Callback { void done(boolean success, String message); }
    private final SecureTokenStore tokens; private final ExecutorService executor = Executors.newSingleThreadExecutor(); private final Handler main = new Handler(Looper.getMainLooper());
    public AuthService(Context context) { tokens = new SecureTokenStore(context); }
    public void authenticate(boolean register, String email, String password, Callback callback) {
        executor.execute(() -> { try { JSONObject body = new JSONObject().put("email", email).put("password", password);
            JSONObject result = ApiClient.request("POST", "/api/v1/auth/" + (register ? "register" : "login"), body, null);
            tokens.saveTokens(result.getString("accessToken"), result.getString("refreshToken")); main.post(() -> callback.done(true, "OK"));
        } catch (Exception ex) { main.post(() -> callback.done(false, ex.getMessage())); } });
    }
    public void logout(Callback callback) {
        executor.execute(() -> { try { ApiClient.request("POST", "/api/v1/auth/logout", new JSONObject().put("refreshToken", tokens.get("refresh")), tokens.get("access")); } catch (Exception ignored) {}
            tokens.clear(); main.post(() -> callback.done(true, "OK")); });
    }
    public static String refreshBlocking(Context context) throws Exception {
        SecureTokenStore tokens = new SecureTokenStore(context); String refresh = tokens.get("refresh");
        if (refresh == null) return null;
        JSONObject result = ApiClient.request("POST", "/api/v1/auth/refresh", new JSONObject().put("refreshToken", refresh), null);
        String access = result.getString("accessToken"); tokens.saveTokens(access, result.getString("refreshToken")); return access;
    }
}
