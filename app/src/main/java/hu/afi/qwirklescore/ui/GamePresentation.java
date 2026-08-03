package hu.afi.qwirklescore.ui;

import android.content.Context;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

import hu.afi.qwirklescore.R;
import hu.afi.qwirklescore.data.GameDetails;
import hu.afi.qwirklescore.data.PlayerEntity;
import hu.afi.qwirklescore.data.ScoreComponentEntity;
import hu.afi.qwirklescore.data.TurnWithComponents;

public final class GamePresentation {
    private GamePresentation() {}
    public static String share(Context context, GameDetails game) {
        StringBuilder b = new StringBuilder(context.getString(R.string.game_share_title)).append('\n')
                .append(DateFormat.getDateInstance().format(new Date(game.game.createdAt))).append("\n\n");
        List<PlayerEntity> sorted = new ArrayList<>(game.players);
        sorted.sort(Comparator.comparingInt((PlayerEntity p) -> game.totalFor(p.id)).reversed());
        for (int i = 0; i < sorted.size(); i++) b.append(i + 1).append(". ").append(sorted.get(i).name).append(": ").append(game.totalFor(sorted.get(i).id)).append('\n');
        b.append("\nQwirkle Score"); return b.toString();
    }
    public static String results(Context context, GameDetails game) {
        int max = Integer.MIN_VALUE; List<PlayerEntity> winners = new ArrayList<>();
        for (PlayerEntity p : game.players) { int total = game.totalFor(p.id); if (total > max) { max = total; winners.clear(); winners.add(p); } else if (total == max) winners.add(p); }
        StringJoiner names = new StringJoiner(", "); for (PlayerEntity p : winners) names.add(p.name);
        StringBuilder b = new StringBuilder(winners.size() > 1 ? context.getString(R.string.tie) : context.getString(R.string.winner))
                .append(": ").append(names).append(" — ").append(max).append(' ').append(context.getString(R.string.points)).append("\n\n");
        List<PlayerEntity> sorted = new ArrayList<>(game.players); sorted.sort(Comparator.comparingInt((PlayerEntity p) -> game.totalFor(p.id)).reversed());
        for (PlayerEntity p : sorted) b.append(p.name).append(": ").append(game.totalFor(p.id)).append('\n'); return b.toString();
    }
    public static String componentStats(GameDetails game) {
        StringBuilder b = new StringBuilder(); int[] values = {1,2,3,4,5,12};
        for (int value : values) { b.append(value).append(":  "); for (PlayerEntity p : game.players) {
            int count = 0; for (TurnWithComponents t : game.turns) if (t.turn.playerId.equals(p.id)) for (ScoreComponentEntity c : t.components) if ("LINE".equals(c.kind) && c.value == value) count++;
            b.append(p.name).append(' ').append(count).append("   "); } b.append('\n'); }
        return b.toString();
    }
    public static List<List<Integer>> chartSeries(GameDetails game) {
        List<List<Integer>> result = new ArrayList<>();
        for (PlayerEntity p : game.players) {
            List<Integer> totals = new ArrayList<>(); totals.add(0); int running = 0;
            for (TurnWithComponents t : game.turns) if (t.turn.playerId.equals(p.id)) { running += t.total(); totals.add(running); }
            result.add(totals);
        } return result;
    }
}
