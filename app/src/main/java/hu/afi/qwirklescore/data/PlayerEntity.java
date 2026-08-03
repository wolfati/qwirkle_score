package hu.afi.qwirklescore.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "players",
        foreignKeys = @ForeignKey(entity = GameEntity.class, parentColumns = "id", childColumns = "gameId", onDelete = ForeignKey.CASCADE),
        indices = {@Index("gameId")})
public class PlayerEntity {
    @PrimaryKey @NonNull public String id;
    @NonNull public String gameId;
    @NonNull public String name;
    public int position;

    public PlayerEntity(@NonNull String id, @NonNull String gameId, @NonNull String name, int position) {
        this.id = id;
        this.gameId = gameId;
        this.name = name;
        this.position = position;
    }
}
