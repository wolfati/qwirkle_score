package hu.afi.qwirklescore.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class ScoreChartView extends View {
    private static final int[] COLORS = {0xff1565c0, 0xff2e7d32, 0xffef6c00, 0xffc62828, 0xff6a1b9a, 0xff00838f};
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private List<List<Integer>> series = new ArrayList<>();
    public ScoreChartView(Context c, @Nullable AttributeSet a) { super(c, a); paint.setStrokeWidth(5f); paint.setStyle(Paint.Style.STROKE); }
    public void setSeries(List<List<Integer>> series) { this.series = series == null ? new ArrayList<>() : series; invalidate(); }
    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float left = 42f, top = 24f, right = getWidth() - 18f, bottom = getHeight() - 36f;
        paint.setColor(0x44777777); paint.setStrokeWidth(2f);
        canvas.drawLine(left, bottom, right, bottom, paint); canvas.drawLine(left, top, left, bottom, paint);
        int max = 1, points = 1;
        for (List<Integer> values : series) for (int v : values) max = Math.max(max, v);
        for (List<Integer> values : series) points = Math.max(points, values.size());
        for (int s = 0; s < series.size(); s++) {
            List<Integer> values = series.get(s); if (values.isEmpty()) continue;
            Path path = new Path(); paint.setColor(COLORS[s % COLORS.length]); paint.setStrokeWidth(5f);
            for (int i = 0; i < values.size(); i++) {
                float x = left + (right - left) * i / Math.max(1, points - 1);
                float y = bottom - (bottom - top) * values.get(i) / max;
                if (i == 0) path.moveTo(x, y); else path.lineTo(x, y);
                canvas.drawCircle(x, y, 5f, paint);
            }
            canvas.drawPath(path, paint);
        }
    }
}
