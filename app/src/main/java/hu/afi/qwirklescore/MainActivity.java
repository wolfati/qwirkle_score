package hu.afi.qwirklescore;

import android.os.Bundle;
import android.view.WindowManager;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import hu.afi.qwirklescore.ui.GameFragment;
import hu.afi.qwirklescore.ui.HomeFragment;
import hu.afi.qwirklescore.ui.HistoryFragment;
import hu.afi.qwirklescore.ui.ScoreboardFragment;
import hu.afi.qwirklescore.ui.SettingsFragment;
import hu.afi.qwirklescore.ui.SetupFragment;
import hu.afi.qwirklescore.ui.StatsFragment;
import hu.afi.qwirklescore.ui.SystemBarInsets;

public class MainActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state); setContentView(R.layout.activity_main);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        SystemBarInsets.apply(findViewById(R.id.fragment_container));
        if (state == null) show(new HomeFragment(), false);
    }
    private void show(Fragment fragment, boolean backStack) {
        var tx = getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, fragment);
        if (backStack) tx.addToBackStack(null); tx.commit();
    }
    public void showHome() {
        FragmentManager manager = getSupportFragmentManager();
        manager.popBackStackImmediate(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        if (!(manager.findFragmentById(R.id.fragment_container) instanceof HomeFragment)) show(new HomeFragment(), false);
    }
    public void showSetup() { show(new SetupFragment(), true); }
    public void showGame(String id) { show(GameFragment.newInstance(id), true); }
    public void showScoreboard(String id) { show(ScoreboardFragment.newInstance(id), true); }
    public void showStats(String id) { show(StatsFragment.newInstance(id), true); }
    public void showHistory() { show(new HistoryFragment(), true); }
    public void showCompletedStats(String id) {
        getSupportFragmentManager().popBackStackImmediate(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        show(StatsFragment.newInstance(id), true);
    }
    public void navigateBack() { getOnBackPressedDispatcher().onBackPressed(); }
    public void showSettings() { show(new SettingsFragment(), true); }
}
