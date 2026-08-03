package hu.afi.qwirklescore;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import hu.afi.qwirklescore.ui.GameFragment;
import hu.afi.qwirklescore.ui.HomeFragment;
import hu.afi.qwirklescore.ui.ScoreboardFragment;
import hu.afi.qwirklescore.ui.SettingsFragment;
import hu.afi.qwirklescore.ui.SetupFragment;
import hu.afi.qwirklescore.ui.StatsFragment;

public class MainActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state); setContentView(R.layout.activity_main);
        if (state == null) show(new HomeFragment(), false);
    }
    private void show(Fragment fragment, boolean backStack) {
        var tx = getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, fragment);
        if (backStack) tx.addToBackStack(null); tx.commit();
    }
    public void showHome() { getSupportFragmentManager().popBackStack(null, androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE); show(new HomeFragment(), false); }
    public void showSetup() { show(new SetupFragment(), true); }
    public void showGame(String id) { show(GameFragment.newInstance(id), true); }
    public void showScoreboard(String id) { show(ScoreboardFragment.newInstance(id), true); }
    public void showStats(String id) { show(StatsFragment.newInstance(id), true); }
    public void showSettings() { show(new SettingsFragment(), true); }
}
