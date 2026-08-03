package hu.afi.qwirklescore.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "games")
public class GameEntity {
    @PrimaryKey @NonNull public String id;
    @NonNull public String title;
    @NonNull public String status;
    @NonNull public String source;
    public long createdAt;
    public long updatedAt;
    public int currentPlayerIndex;
    public int roundNumber;
    public String endBonusPlayerId;
    public Long bggPlayId;
    public long serverVersion;
    public boolean dirty;
    public boolean deleted;

    public GameEntity(@NonNull String id, @NonNull String title, @NonNull String status,
                      @NonNull String source, long createdAt, long updatedAt,
                      int currentPlayerIndex, int roundNumber, long serverVersion,
                      boolean dirty, boolean deleted) {
        this.id = id;
        this.title = title;
        this.status = status;
        this.source = source;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.currentPlayerIndex = currentPlayerIndex;
        this.roundNumber = roundNumber;
        this.serverVersion = serverVersion;
        this.dirty = dirty;
        this.deleted = deleted;
    }
}
