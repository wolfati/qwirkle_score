package hu.afi.qwirklescore.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import hu.afi.qwirklescore.R;
import hu.afi.qwirklescore.data.GameDetails;
import hu.afi.qwirklescore.data.GameRepository;
import hu.afi.qwirklescore.databinding.FragmentStatsBinding;

public class StatsFragment extends Fragment {
    private static final String GAME_ID = "gameId"; private FragmentStatsBinding binding; private GameDetails game;
    public static StatsFragment newInstance(String id) { var f = new StatsFragment(); var b = new Bundle(); b.putString(GAME_ID, id); f.setArguments(b); return f; }
    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        binding = FragmentStatsBinding.inflate(inflater, container, false); game = new GameRepository(requireContext()).get(requireArguments().getString(GAME_ID));
        if (game == null) { ((hu.afi.qwirklescore.MainActivity) requireActivity()).showHome(); return binding.getRoot(); }
        binding.results.setText(GamePresentation.results(requireContext(), game));
        binding.components.setText(GamePresentation.componentStats(requireContext(), game));
        binding.scoreLog.setText(GamePresentation.scoreLog(requireContext(), game));
        binding.chart.setSeries(GamePresentation.chartSeries(game));
        binding.back.setOnClickListener(v -> ((hu.afi.qwirklescore.MainActivity) requireActivity()).navigateBack()); binding.share.setOnClickListener(v -> share()); binding.bgg.setOnClickListener(v -> openBgg()); return binding.getRoot();
    }
    private void share() { Intent i = new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, GamePresentation.share(requireContext(), game)); startActivity(Intent.createChooser(i, getString(R.string.share))); }
    private void openBgg() { String summary = GamePresentation.share(requireContext(), game); ClipboardManager cm = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE); cm.setPrimaryClip(ClipData.newPlainText("Qwirkle", summary)); Toast.makeText(requireContext(), R.string.copied_bgg, Toast.LENGTH_LONG).show(); startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://boardgamegeek.com/boardgame/25669/qwirkle"))); }
}
