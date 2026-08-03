package hu.afi.qwirklescore.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "sync_operations", indices = {@Index("gameId")})
public class SyncOperationEntity {
    @PrimaryKey @NonNull public String id;
    @NonNull public String gameId;
    @NonNull public String type;
    public long createdAt;
    public int attemptCount;

    public SyncOperationEntity(@NonNull String id, @NonNull String gameId,
                               @NonNull String type, long createdAt, int attemptCount) {
        this.id = id;
        this.gameId = gameId;
        this.type = type;
        this.createdAt = createdAt;
        this.attemptCount = attemptCount;
    }
}
