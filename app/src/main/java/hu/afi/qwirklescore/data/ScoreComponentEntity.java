package hu.afi.qwirklescore.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "score_components",
        foreignKeys = @ForeignKey(entity = TurnEntity.class, parentColumns = "id", childColumns = "turnId", onDelete = ForeignKey.CASCADE),
        indices = {@Index("turnId")})
public class ScoreComponentEntity {
    @PrimaryKey @NonNull public String id;
    @NonNull public String turnId;
    public int value;
    public int position;
    @NonNull public String kind;

    public ScoreComponentEntity(@NonNull String id, @NonNull String turnId, int value,
                                int position, @NonNull String kind) {
        this.id = id;
        this.turnId = turnId;
        this.value = value;
        this.position = position;
        this.kind = kind;
    }
}
