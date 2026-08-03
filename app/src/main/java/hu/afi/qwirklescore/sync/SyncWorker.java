package hu.afi.qwirklescore.sync;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import org.json.JSONArray;
import org.json.JSONObject;

import hu.afi.qwirklescore.data.GameDetails;
import hu.afi.qwirklescore.data.GameRepository;

public class SyncWorker extends Worker {
    public SyncWorker(@NonNull Context context, @NonNull WorkerParameters params) { super(context, params); }
    @NonNull @Override public Result doWork() {
        SecureTokenStore tokens = new SecureTokenStore(getApplicationContext()); String access = tokens.get("access"); if (access == null) return Result.success();
        try { return sync(access); }
        catch (ApiClient.ApiException ex) {
            if (ex.status == 401) try { String refreshed = AuthService.refreshBlocking(getApplicationContext()); return refreshed == null ? Result.failure() : sync(refreshed); }
            catch (Exception refreshFailure) { tokens.clear(); return Result.failure(); }
            return ex.status >= 500 || ex.status == 429 ? Result.retry() : Result.failure();
        } catch (Exception ex) { return Result.retry(); }
    }
    private Result sync(String access) throws Exception {
        GameRepository repository = new GameRepository(getApplicationContext());
            JSONArray games = new JSONArray(); for (GameDetails game : repository.dirtyGames()) games.put(repository.toJson(game));
            if (games.length() > 0) {
                JSONObject response = ApiClient.request("POST", "/api/v1/sync/push", new JSONObject().put("games", games), access);
                JSONArray accepted = response.optJSONArray("accepted"); if (accepted != null) for (int i = 0; i < accepted.length(); i++) { JSONObject a = accepted.getJSONObject(i); repository.markSynced(a.getString("id"), a.getLong("serverVersion")); }
                JSONArray conflicts = response.optJSONArray("conflicts"); if (conflicts != null) for (int i = 0; i < conflicts.length(); i++) {
                    JSONObject conflict = conflicts.getJSONObject(i); String id = conflict.getString("id"); GameDetails local = repository.get(id);
                    if (local != null) repository.importServerGame(repository.toJson(local), true); repository.importServerGame(conflict.getJSONObject("serverGame"), false);
                }
            }
            SharedPreferences p = getApplicationContext().getSharedPreferences("sync", Context.MODE_PRIVATE); long cursor = p.getLong("cursor", 0);
            JSONObject pull = ApiClient.request("GET", "/api/v1/sync/pull?cursor=" + cursor, null, access); JSONArray remote = pull.optJSONArray("games");
            if (remote != null) for (int i = 0; i < remote.length(); i++) { JSONObject item = remote.getJSONObject(i); GameDetails local = repository.get(item.getString("id")); if (local == null || !local.game.dirty) repository.importServerGame(item, false); }
            p.edit().putLong("cursor", pull.optLong("nextCursor", cursor)).apply(); return Result.success();
    }
}
