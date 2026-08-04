package hu.afi.qwirklescore.ui;

import android.content.Context;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.StringJoiner;

import hu.afi.qwirklescore.R;
import hu.afi.qwirklescore.data.GameDetails;
import hu.afi.qwirklescore.data.PlayerEntity;
import hu.afi.qwirklescore.data.ScoreComponentEntity;
import hu.afi.qwirklescore.data.TurnWithComponents;
import hu.afi.qwirklescore.scoring.ScoreRules;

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
    public static String componentStats(Context context, GameDetails game) {
        StringBuilder b = new StringBuilder();
        int[] values = {1, 2, 3, 4, 5, 12};
        for (int value : values) {
            b.append(context.getString(R.string.component_frequency_row, value,
                    countsForPlayers(context, game, "LINE", value))).append('\n');
        }
        b.append(context.getString(R.string.named_frequency_row, context.getString(R.string.pass),
                countsForPlayers(context, game, "LINE", 0))).append('\n');
        b.append(context.getString(R.string.named_frequency_row, context.getString(R.string.finish_bonus_short),
                countsForPlayers(context, game, "END_BONUS", 6)));
        return b.toString();
    }

    private static String countsForPlayers(Context context, GameDetails game, String kind, int value) {
        StringJoiner counts = new StringJoiner(" • ");
        for (PlayerEntity player : game.players) {
            int count = 0;
            for (TurnWithComponents turn : game.turns) {
                if (!turn.turn.playerId.equals(player.id) || turn.components == null) continue;
                for (ScoreComponentEntity component : turn.components) {
                    if (kind.equals(component.kind) && component.value == value) count++;
                }
            }
            counts.add(context.getString(R.string.player_frequency, player.name, count));
        }
        return counts.toString();
    }

    public static String scoreLog(Context context, GameDetails game) {
        if (game.turns.isEmpty()) return context.getString(R.string.no_recorded_scores);
        StringJoiner rows = new StringJoiner("\n");
        for (TurnWithComponents turn : game.turns) {
            PlayerEntity player = null;
            for (PlayerEntity candidate : game.players) {
                if (candidate.id.equals(turn.turn.playerId)) { player = candidate; break; }
            }
            if (player == null) continue;

            List<Integer> lineValues = new ArrayList<>();
            boolean hasEndBonus = false;
            Integer importedTotal = null;
            if (turn.components != null) for (ScoreComponentEntity component : turn.components) {
                if ("LINE".equals(component.kind)) lineValues.add(component.value);
                else if ("END_BONUS".equals(component.kind)) hasEndBonus = true;
                else if ("BGG_TOTAL".equals(component.kind)) importedTotal = component.value;
            }

            if (importedTotal != null) {
                rows.add(context.getString(R.string.imported_total_log, player.name, importedTotal));
                continue;
            }

            String round = context.getString(R.string.round_short, turn.turn.roundNumber);
            boolean pass = !hasEndBonus && !lineValues.isEmpty();
            for (int value : lineValues) if (value != 0) { pass = false; break; }
            if (pass) {
                rows.add(context.getString(R.string.pass_log, round, player.name));
            } else if (hasEndBonus) {
                String expression = ScoreRules.expression(lineValues);
                if (expression.isEmpty()) expression = "0";
                rows.add(context.getString(R.string.bonus_score_log, round, player.name, expression,
                        context.getString(R.string.finish_bonus_component), turn.total()));
            } else {
                String expression = ScoreRules.expression(lineValues);
                if (expression.isEmpty()) expression = "0";
                rows.add(context.getString(R.string.score_log_row, round, player.name, expression, turn.total()));
            }
        }
        String result = rows.toString();
        return result.isEmpty() ? context.getString(R.string.no_recorded_scores) : result;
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
