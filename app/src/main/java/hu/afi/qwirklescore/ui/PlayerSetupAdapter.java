package hu.afi.qwirklescore.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import hu.afi.qwirklescore.R;

public class PlayerSetupAdapter extends RecyclerView.Adapter<PlayerSetupAdapter.Holder> {
    private final List<String> names;
    private final Runnable onRemoved;
    public PlayerSetupAdapter(List<String> names, Runnable onRemoved) { this.names = names; this.onRemoved = onRemoved; }
    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_player, parent, false));
    }
    @Override public void onBindViewHolder(@NonNull Holder h, int position) {
        h.name.setText(names.get(position));
        h.up.setEnabled(position > 0); h.down.setEnabled(position < names.size() - 1);
        h.up.setOnClickListener(v -> move(h.getBindingAdapterPosition(), -1));
        h.down.setOnClickListener(v -> move(h.getBindingAdapterPosition(), 1));
        h.remove.setOnClickListener(v -> { int p = h.getBindingAdapterPosition(); if (p >= 0) { names.remove(p); notifyDataSetChanged(); onRemoved.run(); } });
    }
    private void move(int from, int delta) {
        if (from < 0) return; int to = from + delta; if (to < 0 || to >= names.size()) return;
        String value = names.remove(from); names.add(to, value); notifyDataSetChanged();
    }
    @Override public int getItemCount() { return names.size(); }
    static class Holder extends RecyclerView.ViewHolder {
        final TextView name; final View up, down, remove;
        Holder(View item) { super(item); name = item.findViewById(R.id.name); up = item.findViewById(R.id.up); down = item.findViewById(R.id.down); remove = item.findViewById(R.id.remove); }
    }
}
