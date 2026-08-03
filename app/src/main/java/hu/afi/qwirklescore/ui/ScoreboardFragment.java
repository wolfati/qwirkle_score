package hu.afi.qwirklescore.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import hu.afi.qwirklescore.MainActivity;
import hu.afi.qwirklescore.R;
import hu.afi.qwirklescore.data.GameDetails;
import hu.afi.qwirklescore.data.GameRepository;
import hu.afi.qwirklescore.data.PlayerEntity;
import hu.afi.qwirklescore.data.TurnWithComponents;
import hu.afi.qwirklescore.databinding.FragmentScoreboardBinding;
import hu.afi.qwirklescore.scoring.ScoreRules;

public class ScoreboardFragment extends Fragment {
    private static final String GAME_ID = "gameId"; private String gameId; private GameRepository repository; private FragmentScoreboardBinding binding; private GameDetails game;
    public static ScoreboardFragment newInstance(String id) { var f = new ScoreboardFragment(); var b = new Bundle(); b.putString(GAME_ID, id); f.setArguments(b); return f; }
    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        binding = FragmentScoreboardBinding.inflate(inflater, container, false); gameId = requireArguments().getString(GAME_ID); repository = new GameRepository(requireContext());
        binding.back.setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());
        binding.stats.setOnClickListener(v -> ((MainActivity) requireActivity()).showStats(gameId));
        binding.share.setOnClickListener(v -> share()); refresh(); return binding.getRoot();
    }
    private TextView cell(String text, boolean bold) { TextView v = new TextView(requireContext()); v.setText(text); v.setPadding(16, 14, 16, 14); if (bold) v.setTypeface(v.getTypeface(), android.graphics.Typeface.BOLD); v.setMinWidth(100); return v; }
    private void refresh() {
        game = repository.get(gameId); if (game == null) return; binding.table.removeAllViews();
        TableRow header = new TableRow(requireContext()); header.addView(cell("#", true)); for (PlayerEntity p : game.players) header.addView(cell(p.name, true)); binding.table.addView(header);
        int maxRound = 0; for (TurnWithComponents t : game.turns) maxRound = Math.max(maxRound, t.turn.roundNumber);
        for (int round = 1; round <= maxRound; round++) { TableRow row = new TableRow(requireContext()); row.addView(cell(getString(R.string.round_short, round), true));
            for (PlayerEntity p : game.players) { TurnWithComponents found = null; for (TurnWithComponents t : game.turns) if (t.turn.roundNumber == round && t.turn.playerId.equals(p.id)) { found = t; break; }
                TextView score = cell(found == null ? "—" : String.valueOf(found.total()), false); if (found != null) { TurnWithComponents edit = found; score.setOnLongClickListener(v -> { edit(edit); return true; }); } row.addView(score); }
            binding.table.addView(row); }
        TableRow total = new TableRow(requireContext()); total.addView(cell(getString(R.string.total), true)); for (PlayerEntity p : game.players) total.addView(cell(String.valueOf(game.totalFor(p.id)), true)); binding.table.addView(total);
    }
    private void edit(TurnWithComponents turn) {
        EditText input = new EditText(requireContext()); input.setInputType(InputType.TYPE_CLASS_TEXT); List<Integer> values = new ArrayList<>();
        turn.components.stream().filter(c -> "LINE".equals(c.kind)).forEach(c -> values.add(c.value)); input.setText(ScoreRules.expression(values));
        new AlertDialog.Builder(requireContext()).setTitle(R.string.edit_score).setMessage(R.string.edit_score_hint).setView(input)
                .setNegativeButton(R.string.cancel, null).setPositiveButton(R.string.save, (d, w) -> { try { repository.replaceTurn(gameId, turn.turn.id, ScoreRules.parse(input.getText().toString())); refresh(); }
                    catch (IllegalArgumentException ex) { Toast.makeText(requireContext(), R.string.invalid_components, Toast.LENGTH_LONG).show(); } }).show();
    }
    private void share() { Intent i = new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, GamePresentation.share(requireContext(), game)); startActivity(Intent.createChooser(i, getString(R.string.share))); }
}
