package hu.afi.qwirklescore.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.work.Constraints;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import hu.afi.qwirklescore.R;
import hu.afi.qwirklescore.databinding.FragmentSettingsBinding;
import hu.afi.qwirklescore.data.AppDatabase;
import hu.afi.qwirklescore.sync.AuthService;
import hu.afi.qwirklescore.sync.BggImporter;
import hu.afi.qwirklescore.sync.SecureTokenStore;
import hu.afi.qwirklescore.sync.SyncWorker;

public class SettingsFragment extends Fragment {
    private FragmentSettingsBinding binding; private SecureTokenStore tokens; private SharedPreferences prefs;
    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false); tokens = new SecureTokenStore(requireContext()); prefs = requireContext().getSharedPreferences("settings", 0);
        binding.bggUsername.setText(prefs.getString("bggUsername", "")); binding.register.setOnClickListener(v -> auth(true)); binding.login.setOnClickListener(v -> auth(false));
        binding.logout.setOnClickListener(v -> logout()); binding.sync.setOnClickListener(v -> schedule()); binding.importBgg.setOnClickListener(v -> importBgg());
        binding.poweredBgg.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://boardgamegeek.com")))); binding.back.setOnClickListener(v -> ((hu.afi.qwirklescore.MainActivity) requireActivity()).navigateBack()); render(); return binding.getRoot();
    }
    private void render() { boolean signed = tokens.signedIn(); binding.status.setText(signed ? R.string.signed_in : R.string.signed_out); binding.logout.setEnabled(signed); binding.sync.setEnabled(signed); binding.importBgg.setEnabled(signed); }
    private void auth(boolean register) { String email = String.valueOf(binding.email.getText()).trim(); String password = String.valueOf(binding.password.getText()); binding.status.setText(R.string.working);
        new AuthService(requireContext()).authenticate(register, email, password, (ok, msg) -> { Toast.makeText(requireContext(), ok ? "OK" : msg, Toast.LENGTH_LONG).show(); render(); if (ok) schedule(); }); }
    private void schedule() { Constraints c = new Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build(); OneTimeWorkRequest r = new OneTimeWorkRequest.Builder(SyncWorker.class).setConstraints(c).build();
        WorkManager.getInstance(requireContext()).enqueueUniqueWork("manual-sync", ExistingWorkPolicy.REPLACE, r); Toast.makeText(requireContext(), R.string.sync_queued, Toast.LENGTH_SHORT).show(); }
    private void importBgg() { String username = String.valueOf(binding.bggUsername.getText()).trim(); if (username.isEmpty()) return; prefs.edit().putString("bggUsername", username).apply(); binding.status.setText(R.string.working);
        new BggImporter(requireContext()).importPlays(username, (ok, count, message) -> { Toast.makeText(requireContext(), ok ? getString(R.string.imported_count, count) : message, Toast.LENGTH_LONG).show(); render(); }); }
    private void logout() { new AlertDialog.Builder(requireContext()).setMessage(R.string.logout_data)
            .setNegativeButton(R.string.remove_local, (d,w) -> new AuthService(requireContext()).logout((ok,msg) -> { AppDatabase.get(requireContext()).clearAllTables(); render(); }))
            .setPositiveButton(R.string.keep, (d,w) -> new AuthService(requireContext()).logout((ok,msg) -> render())).show(); }
}
