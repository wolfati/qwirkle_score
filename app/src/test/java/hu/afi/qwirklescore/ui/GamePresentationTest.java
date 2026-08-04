package hu.afi.qwirklescore.ui;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

import hu.afi.qwirklescore.data.AppDatabase;
import hu.afi.qwirklescore.data.GameDetails;
import hu.afi.qwirklescore.data.GameRepository;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(application = android.app.Application.class, sdk = 34, qualifiers = "en")
public class GamePresentationTest {
    private Context context;
    private GameRepository repository;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        AppDatabase.get(context).clearAllTables();
        repository = new GameRepository(context);
    }

    @Test
    public void scoreLogShowsExactTurnsPassAndFinishBonus() {
        String id = repository.createGame(List.of("Anna", "Bela"));
        repository.addTurn(id, new ArrayList<>(List.of(2, 3, 3)), false);
        repository.addTurn(id, new ArrayList<>(), false);
        repository.addTurn(id, new ArrayList<>(List.of(12)), false);
        repository.addTurn(id, new ArrayList<>(List.of(5)), true);

        GameDetails game = repository.get(id);
        String log = GamePresentation.scoreLog(context, game);
        assertTrue(log.contains("R1 · Anna: 2 + 3 + 3 = 8"));
        assertTrue(log.contains("R1 · Bela: Pass (0 points)"));
        assertTrue(log.contains("R2 · Anna: 12 = 12"));
        assertTrue(log.contains("R2 · Bela: 5 + finish bonus (+6) = 11"));
    }

    @Test
    public void componentStatsCountsOccurrencesNotPointTotals() {
        String id = repository.createGame(List.of("Anna", "Bela"));
        repository.addTurn(id, new ArrayList<>(List.of(2, 3, 3)), false);
        repository.addTurn(id, new ArrayList<>(), false);
        repository.addTurn(id, new ArrayList<>(List.of(12)), false);
        repository.addTurn(id, new ArrayList<>(List.of(5)), true);

        String stats = GamePresentation.componentStats(context, repository.get(id));
        assertTrue(stats.contains("2 → Anna: 1 • Bela: 0"));
        assertTrue(stats.contains("3 → Anna: 2 • Bela: 0"));
        assertTrue(stats.contains("12 → Anna: 1 • Bela: 0"));
        assertTrue(stats.contains("Pass → Anna: 0 • Bela: 1"));
        assertTrue(stats.contains("Finish bonus → Anna: 0 • Bela: 1"));
    }

    @Test
    public void importedBggTotalIsNotPresentedAsKnownRoundData() throws Exception {
        JSONObject play = new JSONObject().put("id", 42L).put("dateEpoch", 1000L)
                .put("players", new JSONArray().put(new JSONObject().put("name", "Anna").put("score", 83)));
        repository.importBggPlay(play);

        String log = GamePresentation.scoreLog(context, repository.listCompletedGames().get(0));
        assertTrue(log.contains("Anna: Imported total: 83 points"));
        assertFalse(log.contains("R1"));
    }
}
