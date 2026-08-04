package hu.afi.qwirklescore.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import hu.afi.qwirklescore.MainActivity;
import hu.afi.qwirklescore.R;
import hu.afi.qwirklescore.data.GameRepository;
import hu.afi.qwirklescore.databinding.FragmentSetupBinding;

public class SetupFragment extends Fragment {
    private FragmentSetupBinding binding;
    private final List<String> names = new ArrayList<>();
    private PlayerSetupAdapter adapter;
    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        binding = FragmentSetupBinding.inflate(inflater, container, false);
        adapter = new PlayerSetupAdapter(names); binding.playerList.setLayoutManager(new LinearLayoutManager(requireContext())); binding.playerList.setAdapter(adapter);
        binding.addPlayer.setOnClickListener(v -> add());
        binding.playerName.setOnEditorActionListener((v, action, e) -> { if (action == EditorInfo.IME_ACTION_DONE) { add(); return true; } return false; });
        binding.back.setOnClickListener(v -> ((hu.afi.qwirklescore.MainActivity) requireActivity()).navigateBack());
        binding.start.setOnClickListener(v -> start());
        return binding.getRoot();
    }
    private void add() {
        String name = String.valueOf(binding.playerName.getText()).trim(); if (name.isEmpty() || names.size() >= 6) return;
        for (String existing : names) if (existing.equalsIgnoreCase(name)) return;
        names.add(name); adapter.notifyItemInserted(names.size() - 1); binding.playerName.setText("");
    }
    private void start() {
        Set<String> unique = new HashSet<>(); for (String n : names) unique.add(n.toLowerCase(Locale.ROOT));
        if (names.size() < 2 || names.size() > 6 || unique.size() != names.size()) { Toast.makeText(requireContext(), R.string.need_players, Toast.LENGTH_LONG).show(); return; }
        String id = new GameRepository(requireContext()).createGame(new ArrayList<>(names));
        ((MainActivity) requireActivity()).showGame(id);
    }
}
