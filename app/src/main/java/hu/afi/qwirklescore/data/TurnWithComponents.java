package hu.afi.qwirklescore.data;

import androidx.room.Embedded;
import androidx.room.Relation;

import java.util.List;

public class TurnWithComponents {
    @Embedded public TurnEntity turn;
    @Relation(parentColumn = "id", entityColumn = "turnId")
    public List<ScoreComponentEntity> components;

    public int total() {
        int total = 0;
        if (components != null) for (ScoreComponentEntity component : components) total += component.value;
        return total;
    }
}
