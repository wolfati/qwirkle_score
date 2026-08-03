package hu.afi.qwirklescore.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.StringJoiner;

import hu.afi.qwirklescore.R;
import hu.afi.qwirklescore.data.GameDetails;
import hu.afi.qwirklescore.data.GameRepository;
import hu.afi.qwirklescore.data.PlayerEntity;

public class GameAdapter extends RecyclerView.Adapter<GameAdapter.Holder> {
    public interface Listener { void onOpen(GameDetails game); void onDelete(GameDetails game); }
    private final Listener listener;
    private List<GameDetails> games = new ArrayList<>();
    public GameAdapter(Listener listener) { this.listener = listener; }
    public void submit(List<GameDetails> games) { this.games = games; notifyDataSetChanged(); }
    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_game, parent, false));
    }
    @Override public void onBindViewHolder(@NonNull Holder holder, int position) {
        GameDetails game = games.get(position);
        StringJoiner scores = new StringJoiner("  ·  ");
        for (PlayerEntity player : game.players) scores.add(player.name + " " + game.totalFor(player.id));
        String status = GameRepository.ACTIVE.equals(game.game.status)
                ? holder.itemView.getContext().getString(R.string.active)
                : holder.itemView.getContext().getString(R.string.completed);
        holder.title.setText(status + " · " + DateFormat.getDateInstance(DateFormat.SHORT).format(new Date(game.game.updatedAt)));
        holder.summary.setText(scores.toString());
        holder.itemView.setOnClickListener(v -> listener.onOpen(game));
        holder.itemView.setOnLongClickListener(v -> { listener.onDelete(game); return true; });
    }
    @Override public int getItemCount() { return games.size(); }
    static class Holder extends RecyclerView.ViewHolder {
        final TextView title, summary;
        Holder(View item) { super(item); title = item.findViewById(R.id.title); summary = item.findViewById(R.id.summary); }
    }
}
