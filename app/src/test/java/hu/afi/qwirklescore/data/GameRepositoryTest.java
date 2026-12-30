package hu.afi.qwirklescore.data;

import android.content.Context;
import androidx.test.core.app.ApplicationProvider;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(application=android.app.Application.class, sdk=34)
public class GameRepositoryTest {
    private Context context;
    private GameRepository repository;
    @Before public void setUp() { context=ApplicationProvider.getApplicationContext(); AppDatabase.get(context).clearAllTables(); repository=new GameRepository(context); }
    @Test public void supportsSixPlayersAndPersistsTurns() {
        String id=repository.createGame(List.of("A","B","C","D","E","F")); GameDetails game=repository.get(id); assertEquals(6,game.players.size());
        repository.addTurn(id,new ArrayList<>(List.of(2,3,3)),false); game=repository.get(id); assertEquals(8,game.totalFor(game.players.get(0).id)); assertEquals(1,game.game.currentPlayerIndex);
    }
    @Test public void finishAddsSixAndCompletesGame() {
        String id=repository.createGame(List.of("A","B")); repository.addTurn(id,new ArrayList<>(List.of(12)),true); GameDetails game=repository.get(id);
        assertEquals(GameRepository.COMPLETED,game.game.status); assertEquals(18,game.totalFor(game.players.get(0).id));
    }
    @Test public void editingRecalculatesTotal() {
        String id=repository.createGame(List.of("A","B")); repository.addTurn(id,new ArrayList<>(List.of(2)),false); GameDetails game=repository.get(id);
        repository.replaceTurn(id,game.turns.get(0).turn.id,new ArrayList<>(List.of(4,5))); assertEquals(9,repository.get(id).totalFor(game.players.get(0).id));
    }
    @Test public void editingFinalTurnKeepsEndBonus() {
        String id=repository.createGame(List.of("A","B")); repository.addTurn(id,new ArrayList<>(List.of(12)),true); GameDetails game=repository.get(id);
        repository.replaceTurn(id,game.turns.get(0).turn.id,new ArrayList<>(List.of(5))); assertEquals(11,repository.get(id).totalFor(game.players.get(0).id));
    }
    @Test public void activeAndCompletedGamesAreListedSeparately() {
        repository.createGame(List.of("Active A", "Active B"));
        String completedId=repository.createGame(List.of("Finished A", "Finished B"));
        repository.addTurn(completedId,new ArrayList<>(List.of(5)),true);

        assertEquals(1,repository.listActiveGames().size());
        assertEquals(1,repository.listCompletedGames().size());
        assertEquals(completedId,repository.listCompletedGames().get(0).game.id);

        repository.deleteGame(completedId);
        assertTrue(repository.listCompletedGames().isEmpty());
    }
    @Test public void undoLastTurnRestoresPlayerAndRound() {
        String id=repository.createGame(List.of("A","B")); assertNull(repository.undoLastTurn(id));
        repository.addTurn(id,new ArrayList<>(List.of(2)),false); repository.addTurn(id,new ArrayList<>(List.of(3,4)),false);
        assertEquals(List.of(3,4),repository.undoLastTurn(id)); GameDetails game=repository.get(id);
        assertEquals(1,game.turns.size()); assertEquals(1,game.game.currentPlayerIndex); assertEquals(1,game.game.roundNumber);
    }
    @Test public void completedGamesAreNewestFirst() {
        String olderId=repository.createGame(List.of("Older A", "Older B"));
        repository.addTurn(olderId,new ArrayList<>(List.of(1)),true);
        GameDetails older=repository.get(olderId); older.game.updatedAt=100; AppDatabase.get(context).gameDao().putGame(older.game);

        String newerId=repository.createGame(List.of("Newer A", "Newer B"));
        repository.addTurn(newerId,new ArrayList<>(List.of(2)),true);
        GameDetails newer=repository.get(newerId); newer.game.updatedAt=200; AppDatabase.get(context).gameDao().putGame(newer.game);

        List<GameDetails> history=repository.listCompletedGames();
        assertEquals(List.of(newerId,olderId),List.of(history.get(0).game.id,history.get(1).game.id));
    }
}
