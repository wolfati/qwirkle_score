package hu.afi.qwirklescore.scoring;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.StringJoiner;

public final class ScoreRules {
    private ScoreRules() {}
    public static boolean isLineComponent(int value) {
        return value >= 0 && value <= 5 || value == 12;
    }
    public static int total(Collection<Integer> values) {
        int sum = 0;
        for (int value : values) sum += value;
        return sum;
    }
    public static List<Integer> parse(String expression) {
        List<Integer> values = new ArrayList<>();
        String trimmed = expression == null ? "" : expression.trim();
        if (trimmed.isEmpty()) return values;
        for (String part : trimmed.split("\\+")) {
            int value;
            try { value = Integer.parseInt(part.trim()); }
            catch (NumberFormatException ex) { throw new IllegalArgumentException("Invalid score", ex); }
            if (!isLineComponent(value)) throw new IllegalArgumentException("Invalid component");
            values.add(value);
        }
        return values;
    }
    public static String expression(Collection<Integer> values) {
        StringJoiner joiner = new StringJoiner(" + ");
        for (int value : values) joiner.add(String.valueOf(value));
        return joiner.toString();
    }
}
