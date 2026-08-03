package hu.afi.qwirklescore.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {GameEntity.class, PlayerEntity.class, TurnEntity.class,
        ScoreComponentEntity.class, SyncOperationEntity.class, BggPlayLinkEntity.class},
        version = 1, exportSchema = true)
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase instance;
    public abstract GameDao gameDao();

    public static AppDatabase get(Context context) {
        if (instance == null) synchronized (AppDatabase.class) {
            if (instance == null) {
                instance = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "qwirkle-score.db")
                        .allowMainThreadQueries()
                        .build();
            }
        }
        return instance;
    }
}
