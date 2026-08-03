package hu.afi.qwirklescore.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "bgg_play_links")
public class BggPlayLinkEntity {
    @PrimaryKey @NonNull public String localGameId;
    public long bggPlayId;

    public BggPlayLinkEntity(@NonNull String localGameId, long bggPlayId) {
        this.localGameId = localGameId;
        this.bggPlayId = bggPlayId;
    }
}
