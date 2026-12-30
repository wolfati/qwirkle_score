package hu.afi.qwirklescore.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

import hu.afi.qwirklescore.MainActivity;
import hu.afi.qwirklescore.R;
import hu.afi.qwirklescore.data.GameDetails;
import hu.afi.qwirklescore.data.GameRepository;
import hu.afi.qwirklescore.data.PlayerEntity;
import hu.afi.qwirklescore.data.TurnWithComponents;
import hu.afi.qwirklescore.databinding.FragmentGameBinding;
import hu.afi.qwirklescore.scoring.ScoreRules;

public class GameFragment extends Fragment {
    private static final String GAME_ID = "gameId";
    private FragmentGameBinding binding;
    private final List<Integer> pending = new ArrayList<>();
    private GameRepository repository; private String gameId; private GameDetails game;
    public static GameFragment newInstance(String id) { GameFragment f = new GameFragment(); Bundle b = new Bundle(); b.putString(GAME_ID, id); f.setArguments(b); return f; }
    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        binding = FragmentGameBinding.inflate(inflater, container, false); repository = new GameRepository(requireContext()); gameId = requireArguments().getString(GAME_ID);
        int[] ids = {R.id.score1, R.id.score2, R.id.score3, R.id.score4, R.id.score5, R.id.score12};
        int[] values = {1, 2, 3, 4, 5, 12};
        for (int i = 0; i < ids.length; i++) { final int value = values[i]; binding.getRoot().findViewById(ids[i]).setOnClickListener(v -> { pending.add(value); renderPending(); }); }
        binding.undo.setOnClickListener(v -> { if (!pending.isEmpty()) pending.remove(pending.size() - 1); renderPending(); });
        binding.pass.setOnClickListener(v -> { pending.clear(); pending.add(0); save(false); });
        binding.confirm.setOnClickListener(v -> save(false));
        binding.finish.setOnClickListener(v -> new AlertDialog.Builder(requireContext()).setMessage(R.string.finish_bonus)
                .setNegativeButton(R.string.cancel, null).setPositiveButton(R.string.finish_bonus, (d, w) -> save(true)).show());
        binding.home.setOnClickListener(v -> ((MainActivity) requireActivity()).showHome());
        binding.scoreboard.setOnClickListener(v -> ((MainActivity) requireActivity()).showScoreboard(gameId));
        var prefs = requireContext().getSharedPreferences("settings", 0);
        binding.showLastScores.setChecked(prefs.getBoolean("showLastScores", false));
        binding.showLastScores.setOnCheckedChangeListener((v, checked) -> { prefs.edit().putBoolean("showLastScores", checked).apply(); renderLastScores(); });
        binding.stepBack.setOnClickListener(v -> { List<Integer> undone = repository.undoLastTurn(gameId); if (undone == null) return; pending.clear(); pending.addAll(undone); refresh(); });
        refresh(); return binding.getRoot();
    }
    private void refresh() {
        game = repository.get(gameId); if (game == null) { ((MainActivity) requireActivity()).showHome(); return; }
        if (!GameRepository.ACTIVE.equals(game.game.status)) { ((MainActivity) requireActivity()).showCompletedStats(gameId); return; }
        binding.round.setText(getString(R.string.round_format, game.game.roundNumber));
        binding.player.setText(game.players.get(game.game.currentPlayerIndex).name); renderPending(); renderLastScores();
    }
    private void renderLastScores() {
        binding.lastScoresPanel.setVisibility(binding.showLastScores.isChecked() ? View.VISIBLE : View.GONE);
        StringJoiner rows = new StringJoiner("\n");
        for (PlayerEntity player : game.players) {
            String last = "—";
            for (TurnWithComponents turn : game.turns) if (turn.turn.playerId.equals(player.id)) last = String.valueOf(turn.total());
            rows.add(getString(R.string.last_score_row, player.name, last, game.totalFor(player.id)));
        }
        binding.lastScores.setText(rows.toString());
        binding.stepBack.setEnabled(!game.turns.isEmpty());
    }
    private void renderPending() { binding.expression.setText(ScoreRules.expression(pending)); binding.score.setText(String.valueOf(ScoreRules.total(pending))); binding.undo.setEnabled(!pending.isEmpty()); }
    private void save(boolean finish) { repository.addTurn(gameId, new ArrayList<>(pending), finish); pending.clear(); if (finish) ((MainActivity) requireActivity()).showCompletedStats(gameId); else refresh(); }
}
