package hu.afi.qwirklescore;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import org.junit.Rule;
import org.junit.Test;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import hu.afi.qwirklescore.ui.HistoryFragment;
import hu.afi.qwirklescore.ui.HomeFragment;

public class MainActivityTest {
    @Rule public ActivityScenarioRule<MainActivity> activity=new ActivityScenarioRule<>(MainActivity.class);
    @Test public void homeOffersNewGame() { activity.getScenario().onActivity(screen -> assertNotNull(screen.findViewById(R.id.new_game))); }
    @Test public void historyScreenBackButtonReturnsHome() {
        activity.getScenario().onActivity(screen -> {
            screen.showHistory();
            screen.getSupportFragmentManager().executePendingTransactions();
            assertTrue(screen.getSupportFragmentManager().findFragmentById(R.id.fragment_container) instanceof HistoryFragment);
            screen.findViewById(R.id.back).performClick();
            screen.getSupportFragmentManager().executePendingTransactions();
            assertTrue(screen.getSupportFragmentManager().findFragmentById(R.id.fragment_container) instanceof HomeFragment);
        });
    }
}
