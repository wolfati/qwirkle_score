package hu.afi.qwirklescore.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Upsert;

import java.util.List;

@Dao
public interface GameDao {
    @Transaction @Query("SELECT * FROM games WHERE deleted = 0 ORDER BY CASE status WHEN 'ACTIVE' THEN 0 ELSE 1 END, updatedAt DESC")
    List<GameDetails> listGames();

    @Transaction @Query("SELECT * FROM games WHERE deleted = 0 AND status = 'ACTIVE' ORDER BY updatedAt DESC")
    List<GameDetails> listActiveGames();

    @Transaction @Query("SELECT * FROM games WHERE deleted = 0 AND status = 'COMPLETED' ORDER BY updatedAt DESC")
    List<GameDetails> listCompletedGames();

    @Transaction @Query("SELECT * FROM games WHERE id = :id LIMIT 1")
    GameDetails getGame(String id);

    @Transaction @Query("SELECT * FROM games WHERE dirty = 1")
    List<GameDetails> dirtyGames();

    @Upsert void putGame(GameEntity game);
    @Upsert void putPlayers(List<PlayerEntity> players);
    @Upsert void putPlayer(PlayerEntity player);
    @Upsert void putTurn(TurnEntity turn);
    @Upsert void putComponents(List<ScoreComponentEntity> components);
    @Upsert void putOperation(SyncOperationEntity operation);
    @Upsert void putBggLink(BggPlayLinkEntity link);

    @Query("DELETE FROM score_components WHERE turnId = :turnId") void deleteComponents(String turnId);
    @Query("DELETE FROM turns WHERE id = :turnId") void deleteTurn(String turnId);
    @Query("DELETE FROM players WHERE gameId = :gameId") void deletePlayersForGame(String gameId);
    @Query("DELETE FROM turns WHERE gameId = :gameId") void deleteTurnsForGame(String gameId);
    @Query("DELETE FROM sync_operations WHERE gameId = :gameId") void clearOperations(String gameId);
    @Query("UPDATE sync_operations SET attemptCount = attemptCount + 1 WHERE gameId = :gameId") void incrementAttempts(String gameId);
    @Query("UPDATE games SET dirty = 0, serverVersion = :serverVersion WHERE id = :gameId") void markSynced(String gameId, long serverVersion);
    @Query("SELECT COUNT(*) FROM games WHERE bggPlayId = :bggPlayId") int countBggPlay(long bggPlayId);
}
