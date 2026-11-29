package com.example.workout;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import androidx.core.content.ContextCompat;

import java.util.TreeMap;
import java.util.Map;
import java.util.Date;
import java.util.Locale;
import java.text.SimpleDateFormat;

public class ProgressGraphView extends View {

    private Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private TreeMap<Long, Double> data = new TreeMap<>();

    public ProgressGraphView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setData(TreeMap<Long, Double> data) {
        this.data = data;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float density = getResources().getDisplayMetrics().density;
        canvas.save();
        canvas.scale(density, density);
        canvas.drawColor(ContextCompat.getColor(getContext(), R.color.app_background));

        float left = 50;
        float right = getWidth() / density - 20;
        float top = 25;
        float bottom = getHeight() / density - 45;

        paint.setColor(ContextCompat.getColor(getContext(), R.color.graph_text));
        paint.setStrokeWidth(1);
        paint.setTextSize(12);

        canvas.drawLine(left, top, left, bottom, paint);
        canvas.drawLine(left, bottom, right, bottom, paint);

        canvas.drawText("Weight", 5, 15, paint);
        canvas.drawText("Date", (left + right) / 2 - 12,
                bottom + 35, paint);

        if (data.isEmpty()) {
            canvas.drawText("No workout data", left + 10,
                    top + 20, paint);
            canvas.restore();
            return;
        }

        long firstDate = data.firstKey();
        long lastDate = data.lastKey();

        double maxWeight = 1;

        for (double weight : data.values()) {
            maxWeight = Math.max(maxWeight, weight);
        }

        double step = Math.ceil(maxWeight / 4);
        maxWeight = step * 4;

        for (int i = 0; i <= 4; i++) {
            float y = bottom - (bottom - top) * i / 4;

            paint.setColor(ContextCompat.getColor(getContext(), R.color.graph_grid));
            canvas.drawLine(left, y, right, y, paint);

            paint.setColor(ContextCompat.getColor(getContext(), R.color.graph_text));
            canvas.drawText(String.format(Locale.US, "%.0f", step * i),
                    5, y + 4, paint);
        }

        float previousX = 0;
        float previousY = 0;
        boolean firstPoint = true;

        paint.setColor(ContextCompat.getColor(getContext(), R.color.graph_line));
        paint.setStrokeWidth(2);

        for (Map.Entry<Long, Double> entry : data.entrySet()) {

            float x;

            if (firstDate == lastDate) {
                x = (left + right) / 2;
            } else {
                x = left + (right - left) *
                        ((float) (entry.getKey() - firstDate)
                                / (lastDate - firstDate));
            }

            float y = bottom - (bottom - top) *
                    (float) (entry.getValue() / maxWeight);

            if (!firstPoint) {
                canvas.drawLine(previousX, previousY, x, y, paint);
            }

            canvas.drawCircle(x, y, 4, paint);

            previousX = x;
            previousY = y;
            firstPoint = false;
        }

        SimpleDateFormat format =
                new SimpleDateFormat("M/d", Locale.US);


        paint.setColor(ContextCompat.getColor(getContext(), R.color.graph_text));

        String start = format.format(new Date(firstDate));
        String end = format.format(new Date(lastDate));

        if (firstDate == lastDate) {
            canvas.drawText(start,
                    (left + right - paint.measureText(start)) / 2,
                    bottom + 15, paint);
        } else {
            canvas.drawText(start, left, bottom + 15, paint);
            canvas.drawText(end, right - paint.measureText(end),
                    bottom + 15, paint);
        }

        canvas.restore();
    }
}
