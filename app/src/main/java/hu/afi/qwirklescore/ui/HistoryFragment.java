package hu.afi.qwirklescore.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import hu.afi.qwirklescore.MainActivity;
import hu.afi.qwirklescore.R;
import hu.afi.qwirklescore.data.GameDetails;
import hu.afi.qwirklescore.data.GameRepository;
import hu.afi.qwirklescore.databinding.FragmentHistoryBinding;

public class HistoryFragment extends Fragment {
    private FragmentHistoryBinding binding;
    private GameRepository repository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        binding = FragmentHistoryBinding.inflate(inflater, container, false);
        repository = new GameRepository(requireContext());
        binding.gameList.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.back.setOnClickListener(v -> ((MainActivity) requireActivity()).navigateBack());
        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        var games = repository.listCompletedGames();
        GameAdapter adapter = new GameAdapter(new GameAdapter.Listener() {
            @Override
            public void onOpen(GameDetails game) {
                ((MainActivity) requireActivity()).showStats(game.game.id);
            }

            @Override
            public void onDelete(GameDetails game) {
                new AlertDialog.Builder(requireContext()).setMessage(R.string.delete_question)
                        .setNegativeButton(R.string.cancel, null)
                        .setPositiveButton(R.string.delete, (dialog, which) -> {
                            repository.deleteGame(game.game.id);
                            refresh();
                        }).show();
            }
        });
        adapter.submit(games);
        binding.gameList.setAdapter(adapter);
        binding.empty.setVisibility(games.isEmpty() ? View.VISIBLE : View.GONE);
        binding.gameList.setVisibility(games.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
