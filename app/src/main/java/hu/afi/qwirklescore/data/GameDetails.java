package hu.afi.qwirklescore.data;

import androidx.room.Embedded;
import androidx.room.Relation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GameDetails {
    @Embedded public GameEntity game;
    @Relation(parentColumn = "id", entityColumn = "gameId")
    public List<PlayerEntity> players;
    @Relation(entity = TurnEntity.class, parentColumn = "id", entityColumn = "gameId")
    public List<TurnWithComponents> turns;

    public void sort() {
        if (players == null) players = new ArrayList<>();
        if (turns == null) turns = new ArrayList<>();
        players.sort(Comparator.comparingInt(p -> p.position));
        turns.sort(Comparator.comparingInt((TurnWithComponents t) -> t.turn.roundNumber)
                .thenComparingLong(t -> t.turn.createdAt));
        for (TurnWithComponents turn : turns) {
            if (turn.components != null) turn.components.sort(Comparator.comparingInt(c -> c.position));
        }
    }

    public int totalFor(String playerId) {
        int total = 0;
        if (turns != null) for (TurnWithComponents turn : turns) {
            if (turn.turn.playerId.equals(playerId)) total += turn.total();
        }
        return total;
    }
}
