package hu.afi.qwirklescore.sync;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

import hu.afi.qwirklescore.data.GameRepository;

public class BggImporter {
    public interface Callback { void done(boolean success, int count, String message); }
    private final Context context;
    public BggImporter(Context context) { this.context = context.getApplicationContext(); }
    public void importPlays(String username, Callback callback) {
        Executors.newSingleThreadExecutor().execute(() -> { int count = 0; try {
            String token = new SecureTokenStore(context).get("access"); JSONObject response = ApiClient.request("GET", "/api/v1/bgg/plays?username=" + URLEncoder.encode(username, "UTF-8"), null, token);
            JSONArray plays = response.optJSONArray("plays"); GameRepository repository = new GameRepository(context); if (plays != null) for (int i = 0; i < plays.length(); i++) { long id = plays.getJSONObject(i).getLong("id"); if (!repository.hasBggPlay(id)) { repository.importBggPlay(plays.getJSONObject(i)); count++; } }
            int imported = count; new Handler(Looper.getMainLooper()).post(() -> callback.done(true, imported, "OK"));
        } catch (Exception ex) { new Handler(Looper.getMainLooper()).post(() -> callback.done(false, 0, ex.getMessage())); } });
    }
}
