package hu.afi.qwirklescore.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "turns",
        foreignKeys = {
                @ForeignKey(entity = GameEntity.class, parentColumns = "id", childColumns = "gameId", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = PlayerEntity.class, parentColumns = "id", childColumns = "playerId", onDelete = ForeignKey.CASCADE)
        }, indices = {@Index("gameId"), @Index("playerId")})
public class TurnEntity {
    @PrimaryKey @NonNull public String id;
    @NonNull public String gameId;
    @NonNull public String playerId;
    public int roundNumber;
    public long createdAt;

    public TurnEntity(@NonNull String id, @NonNull String gameId, @NonNull String playerId,
                      int roundNumber, long createdAt) {
        this.id = id;
        this.gameId = gameId;
        this.playerId = playerId;
        this.roundNumber = roundNumber;
        this.createdAt = createdAt;
    }
}
