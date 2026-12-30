package hu.afi.qwirklescore.data;

import android.content.Context;

import androidx.room.Transaction;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class GameRepository {
    public static final String ACTIVE = "ACTIVE";
    public static final String COMPLETED = "COMPLETED";
    private final AppDatabase db;
    private final GameDao dao;

    public GameRepository(Context context) {
        db = AppDatabase.get(context);
        dao = db.gameDao();
    }

    public List<GameDetails> listGames() {
        List<GameDetails> games = dao.listGames();
        for (GameDetails game : games) game.sort();
        return games;
    }

    public List<GameDetails> listActiveGames() {
        List<GameDetails> games = dao.listActiveGames();
        for (GameDetails game : games) game.sort();
        return games;
    }

    public List<GameDetails> listCompletedGames() {
        List<GameDetails> games = dao.listCompletedGames();
        for (GameDetails game : games) game.sort();
        return games;
    }

    public GameDetails get(String id) {
        GameDetails details = dao.getGame(id);
        if (details != null) details.sort();
        return details;
    }

    @Transaction
    public String createGame(List<String> names) {
        long now = System.currentTimeMillis();
        String gameId = UUID.randomUUID().toString();
        GameEntity game = new GameEntity(gameId, "Qwirkle", ACTIVE, "LOCAL", now, now, 0, 1, 0, true, false);
        dao.putGame(game);
        List<PlayerEntity> players = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) {
            players.add(new PlayerEntity(UUID.randomUUID().toString(), gameId, names.get(i), i));
        }
        dao.putPlayers(players);
        queue(gameId, "UPSERT");
        return gameId;
    }

    @Transaction
    public void addTurn(String gameId, List<Integer> values, boolean finish) {
        GameDetails details = get(gameId);
        if (details == null || !ACTIVE.equals(details.game.status) || details.players.isEmpty()) return;
        PlayerEntity player = details.players.get(details.game.currentPlayerIndex);
        String turnId = UUID.randomUUID().toString();
        long now = System.currentTimeMillis();
        dao.putTurn(new TurnEntity(turnId, gameId, player.id, details.game.roundNumber, now));
        List<ScoreComponentEntity> components = new ArrayList<>();
        if (values.isEmpty()) values.add(0);
        int pos = 0;
        for (int value : values) {
            components.add(new ScoreComponentEntity(UUID.randomUUID().toString(), turnId, value, pos++, "LINE"));
        }
        if (finish) {
            components.add(new ScoreComponentEntity(UUID.randomUUID().toString(), turnId, 6, pos, "END_BONUS"));
            details.game.status = COMPLETED;
            details.game.endBonusPlayerId = player.id;
        } else {
            details.game.currentPlayerIndex++;
            if (details.game.currentPlayerIndex >= details.players.size()) {
                details.game.currentPlayerIndex = 0;
                details.game.roundNumber++;
            }
        }
        details.game.updatedAt = now;
        details.game.dirty = true;
        dao.putComponents(components);
        dao.putGame(details.game);
        queue(gameId, "UPSERT");
    }

    @Transaction
    public void replaceTurn(String gameId, String turnId, List<Integer> values) {
        GameDetails details = get(gameId);
        boolean keepEndBonus = false;
        if (details != null) {
            for (TurnWithComponents turn : details.turns) {
                if (!turn.turn.id.equals(turnId)) continue;
                for (ScoreComponentEntity component : turn.components) {
                    if ("END_BONUS".equals(component.kind)) keepEndBonus = true;
                }
                break;
            }
        }
        dao.deleteComponents(turnId);
        List<ScoreComponentEntity> components = new ArrayList<>();
        if (values.isEmpty()) values.add(0);
        for (int i = 0; i < values.size(); i++) {
            components.add(new ScoreComponentEntity(UUID.randomUUID().toString(), turnId, values.get(i), i, "LINE"));
        }
        if (keepEndBonus) {
            components.add(new ScoreComponentEntity(UUID.randomUUID().toString(), turnId, 6, values.size(), "END_BONUS"));
        }
        dao.putComponents(components);
        touch(gameId);
    }

    /**
     * Visszaveszi az utolsó kört, és a játékost újra soron következővé teszi.
     * A visszaadott értékek a törölt kör pontkomponensei; null, ha nincs mit visszavenni.
     */
    public List<Integer> undoLastTurn(String gameId) {
        return db.runInTransaction(() -> {
            GameDetails details = get(gameId);
            if (details == null || !ACTIVE.equals(details.game.status) || details.turns.isEmpty()) return null;
            TurnWithComponents last = details.turns.get(details.turns.size() - 1);
            List<Integer> values = new ArrayList<>();
            for (ScoreComponentEntity component : last.components) {
                if ("LINE".equals(component.kind) && component.value != 0) values.add(component.value);
            }
            for (int i = 0; i < details.players.size(); i++) {
                if (details.players.get(i).id.equals(last.turn.playerId)) details.game.currentPlayerIndex = i;
            }
            details.game.roundNumber = last.turn.roundNumber;
            details.game.updatedAt = System.currentTimeMillis();
            details.game.dirty = true;
            dao.deleteComponents(last.turn.id);
            dao.deleteTurn(last.turn.id);
            dao.putGame(details.game);
            queue(gameId, "UPSERT");
            return values;
        });
    }

    public void deleteGame(String gameId) {
        GameDetails details = get(gameId);
        if (details == null) return;
        details.game.deleted = true;
        details.game.dirty = true;
        details.game.updatedAt = System.currentTimeMillis();
        dao.putGame(details.game);
        queue(gameId, "DELETE");
    }

    private void touch(String gameId) {
        GameDetails details = get(gameId);
        if (details == null) return;
        details.game.updatedAt = System.currentTimeMillis();
        details.game.dirty = true;
        dao.putGame(details.game);
        queue(gameId, "UPSERT");
    }

    private void queue(String gameId, String type) {
        dao.putOperation(new SyncOperationEntity(UUID.randomUUID().toString(), gameId, type, System.currentTimeMillis(), 0));
    }

    public List<GameDetails> dirtyGames() {
        List<GameDetails> games = dao.dirtyGames();
        for (GameDetails game : games) game.sort();
        return games;
    }

    public void markSynced(String id, long version) {
        dao.markSynced(id, version);
        dao.clearOperations(id);
    }

    public void markAttempt(String id) { dao.incrementAttempts(id); }

    public JSONObject toJson(GameDetails details) throws JSONException {
        JSONObject json = new JSONObject();
        json.put("id", details.game.id);
        json.put("baseVersion", details.game.serverVersion);
        json.put("deleted", details.game.deleted);
        json.put("title", details.game.title);
        json.put("status", details.game.status);
        json.put("source", details.game.source);
        json.put("createdAt", details.game.createdAt);
        json.put("updatedAt", details.game.updatedAt);
        json.put("currentPlayerIndex", details.game.currentPlayerIndex);
        json.put("roundNumber", details.game.roundNumber);
        json.put("endBonusPlayerId", details.game.endBonusPlayerId == null ? JSONObject.NULL : details.game.endBonusPlayerId);
        if (details.game.bggPlayId != null) json.put("bggPlayId", details.game.bggPlayId);
        JSONArray players = new JSONArray();
        for (PlayerEntity player : details.players) players.put(new JSONObject()
                .put("id", player.id).put("name", player.name).put("position", player.position));
        json.put("players", players);
        JSONArray turns = new JSONArray();
        for (TurnWithComponents turn : details.turns) {
            JSONObject t = new JSONObject().put("id", turn.turn.id).put("playerId", turn.turn.playerId)
                    .put("roundNumber", turn.turn.roundNumber).put("createdAt", turn.turn.createdAt);
            JSONArray components = new JSONArray();
            for (ScoreComponentEntity c : turn.components) components.put(new JSONObject()
                    .put("id", c.id).put("value", c.value).put("position", c.position).put("kind", c.kind));
            t.put("components", components);
            turns.put(t);
        }
        json.put("turns", turns);
        return json;
    }

    @Transaction
    public void importServerGame(JSONObject json, boolean conflictCopy) throws JSONException {
        String originalId = json.getString("id");
        String id = conflictCopy ? UUID.randomUUID().toString() : originalId;
        GameEntity game = new GameEntity(id,
                json.optString("title", "Qwirkle") + (conflictCopy ? " (conflict copy)" : ""),
                json.optString("status", COMPLETED), json.optString("source", "SERVER"),
                json.optLong("createdAt", System.currentTimeMillis()), json.optLong("updatedAt", System.currentTimeMillis()),
                json.optInt("currentPlayerIndex", 0), json.optInt("roundNumber", 1),
                conflictCopy ? 0 : json.optLong("serverVersion", 0), conflictCopy, json.optBoolean("deleted", false));
        game.endBonusPlayerId = json.optString("endBonusPlayerId", null);
        if (json.has("bggPlayId")) game.bggPlayId = json.getLong("bggPlayId");
        if (!conflictCopy) { dao.deleteTurnsForGame(id); dao.deletePlayersForGame(id); }
        dao.putGame(game);
        JSONArray playerArray = json.optJSONArray("players");
        List<PlayerEntity> players = new ArrayList<>();
        java.util.Map<String, String> playerIds = new java.util.HashMap<>();
        if (playerArray != null) for (int i = 0; i < playerArray.length(); i++) {
            JSONObject p = playerArray.getJSONObject(i);
            String playerId = conflictCopy ? UUID.randomUUID().toString() : p.getString("id");
            playerIds.put(p.getString("id"), playerId);
            players.add(new PlayerEntity(playerId, id,
                    p.getString("name"), p.optInt("position", i)));
        }
        dao.putPlayers(players);
        JSONArray turnArray = json.optJSONArray("turns");
        if (turnArray != null) for (int i = 0; i < turnArray.length(); i++) {
                JSONObject t = turnArray.getJSONObject(i);
                String turnId = conflictCopy ? UUID.randomUUID().toString() : t.getString("id");
                String playerId = playerIds.getOrDefault(t.getString("playerId"), t.getString("playerId"));
                dao.putTurn(new TurnEntity(turnId, id, playerId, t.getInt("roundNumber"), t.getLong("createdAt")));
                JSONArray cs = t.optJSONArray("components");
                List<ScoreComponentEntity> components = new ArrayList<>();
                if (cs != null) for (int j = 0; j < cs.length(); j++) {
                    JSONObject c = cs.getJSONObject(j);
                    components.add(new ScoreComponentEntity(conflictCopy ? UUID.randomUUID().toString() : c.getString("id"), turnId, c.getInt("value"),
                            c.optInt("position", j), c.optString("kind", "LINE")));
                }
                dao.putComponents(components);
            }
        if (conflictCopy) queue(id, "UPSERT");
    }

    public boolean hasBggPlay(long id) { return dao.countBggPlay(id) > 0; }

    @Transaction
    public void importBggPlay(JSONObject play) throws JSONException {
        long playId = play.getLong("id");
        if (hasBggPlay(playId)) return;
        long date = play.optLong("dateEpoch", System.currentTimeMillis());
        String gameId = UUID.randomUUID().toString();
        GameEntity game = new GameEntity(gameId, "Qwirkle – BGG", COMPLETED, "BGG", date, date, 0, 1, 0, false, false);
        game.bggPlayId = playId;
        dao.putGame(game);
        JSONArray array = play.optJSONArray("players");
        List<PlayerEntity> players = new ArrayList<>();
        if (array != null) for (int i = 0; i < array.length(); i++) {
            JSONObject p = array.getJSONObject(i);
            players.add(new PlayerEntity(UUID.randomUUID().toString(), gameId,
                    p.optString("name", "Player " + (i + 1)), i));
        }
        dao.putPlayers(players);
        if (array != null) for (int i = 0; i < array.length(); i++) {
            JSONObject p = array.getJSONObject(i);
            PlayerEntity player = players.get(i);
            String turnId = UUID.randomUUID().toString();
            dao.putTurn(new TurnEntity(turnId, gameId, player.id, 1, date + i));
            dao.putComponents(List.of(new ScoreComponentEntity(UUID.randomUUID().toString(), turnId,
                    p.optInt("score", 0), 0, "BGG_TOTAL")));
        }
        dao.putBggLink(new BggPlayLinkEntity(gameId, playId));
    }
}
