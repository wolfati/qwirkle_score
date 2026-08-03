package hu.afi.qwirklescore.scoring;

import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class ScoreRulesTest {
    @Test public void combinesCrossingLines() { assertEquals(8, ScoreRules.total(List.of(2,3,3))); }
    @Test public void acceptsQwirkleAndPass() { assertEquals(List.of(12,0), ScoreRules.parse("12+0")); }
    @Test(expected=IllegalArgumentException.class) public void rejectsIllegalComponent() { ScoreRules.parse("6"); }
    @Test public void roundTripsExpression() { assertEquals("2 + 3 + 12", ScoreRules.expression(ScoreRules.parse("2+3+12"))); }
}
