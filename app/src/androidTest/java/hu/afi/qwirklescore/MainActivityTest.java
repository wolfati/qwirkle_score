package hu.afi.qwirklescore;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import org.junit.Rule;
import org.junit.Test;
import static org.junit.Assert.assertNotNull;

public class MainActivityTest {
    @Rule public ActivityScenarioRule<MainActivity> activity=new ActivityScenarioRule<>(MainActivity.class);
    @Test public void homeOffersNewGame() { activity.getScenario().onActivity(screen -> assertNotNull(screen.findViewById(R.id.new_game))); }
}
