// app/src/main/java/com/example/fullscreenclock/AnalogClockView.java
package com.example.fullscreenclock;

import android.content.Context;
import android.graphics.*;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.view.View;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AnalogClockView extends View {

    private final Paint tickPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint handPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint secondPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint numberPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint datePaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);

    private final int white = Color.WHITE;
    private final int green = Color.GREEN;
    private final Rect textBounds = new Rect();
    private final SimpleDateFormat dayFmt = new SimpleDateFormat("EEE d", Locale.getDefault());

    public AnalogClockView(Context ctx) { super(ctx); init(); }
    public AnalogClockView(Context ctx, AttributeSet attrs) { super(ctx, attrs); init(); }
    public AnalogClockView(Context ctx, AttributeSet attrs, int defStyleAttr) { super(ctx, attrs, defStyleAttr); init(); }

    private void init() {
        setLayerType(LAYER_TYPE_HARDWARE, null);

        tickPaint.setStyle(Paint.Style.STROKE);
        tickPaint.setColor(green);
        tickPaint.setStrokeCap(Paint.Cap.ROUND);

        handPaint.setStyle(Paint.Style.STROKE);
        handPaint.setColor(white);
        handPaint.setStrokeCap(Paint.Cap.ROUND);

        secondPaint.setStyle(Paint.Style.STROKE);
        secondPaint.setColor(Color.RED);
        secondPaint.setStrokeCap(Paint.Cap.ROUND);

        numberPaint.setColor(white);
        numberPaint.setTextAlign(Paint.Align.CENTER);

        datePaint.setColor(white);
        datePaint.setTextAlign(Paint.Align.CENTER);
    }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);

        int w = getWidth();
        int h = getHeight();
        float cx = w / 2f;
        float cy = h / 2f;
        float radius = 0.95f * Math.min(w, h) / 2f;

        // background
        c.drawColor(Color.BLACK);

        // scale-dependent sizes
        tickPaint.setStrokeWidth(radius * 0.012f);
        handPaint.setStrokeWidth(radius * 0.04f);
        secondPaint.setStrokeWidth(radius * 0.012f);
        numberPaint.setTextSize(radius * 0.20f);
        datePaint.setTextSize(radius * 0.10f); // smaller date

        // ---- Rectangular Dial ----
        Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(6f);
        borderPaint.setColor(Color.WHITE);
        RectF rect = new RectF(0, 0, w, h);
        c.drawRect(rect, borderPaint);

        // ticks on rectangular edge
        for (int i = 0; i < 60; i++) {
            float angle = (float) Math.toRadians(i * 6);
            float sx = (float) (cx + Math.sin(angle) * (Math.min(cx, cy) * 0.92f));
            float sy = (float) (cy - Math.cos(angle) * (Math.min(cx, cy) * 0.92f));

            float dx = sx - cx;
            float dy = sy - cy;
            float scale = Float.MAX_VALUE;

            if (dx != 0) scale = Math.min(scale, (w/2f) / Math.abs(dx));
            if (dy != 0) scale = Math.min(scale, (h/2f) / Math.abs(dy));

            float ex = cx + dx * scale;
            float ey = cy + dy * scale;

            float inner = (i % 5 == 0) ? 0.90f : 0.96f;
            float inX = cx + dx * inner * scale;
            float inY = cy + dy * inner * scale;

            c.drawLine(inX, inY, ex, ey, tickPaint);
        }

        // numerals 12, 3, 6, 9
        drawCenteredText(c, "12", cx, textBounds.height() * 4f, numberPaint);
        drawCenteredText(c, "6", cx, h - textBounds.height() * 2f, numberPaint);
        drawCenteredText(c, "9", textBounds.width() * 2f, cy, numberPaint);
        drawCenteredText(c, "3", w - textBounds.width() * 2f, cy, numberPaint);

        // date text (center slightly below)
        String dateStr = dayFmt.format(Calendar.getInstance().getTime()).toUpperCase(Locale.getDefault());
        datePaint.getTextBounds(dateStr, 0, dateStr.length(), textBounds);
        c.drawText(dateStr, cx, cy + radius * 0.40f, datePaint);

        // time hands
        Calendar cal = Calendar.getInstance();
        int hour = cal.get(Calendar.HOUR);
        int minute = cal.get(Calendar.MINUTE);
        int second = cal.get(Calendar.SECOND);
        int ms = cal.get(Calendar.MILLISECOND);

        float secFrac = (second + ms / 1000f) / 60f;
        float minFrac = (minute + secFrac) / 60f;
        float hourFrac = (hour + minFrac) / 12f;

        drawHand(c, cx, cy, radius * 0.55f, hourFrac, handPaint);   // hour
        drawHand(c, cx, cy, radius * 0.75f, minFrac, handPaint);    // minute
        drawHand(c, cx, cy, radius * 0.85f, secFrac, secondPaint);  // second

        Paint cap = new Paint(Paint.ANTI_ALIAS_FLAG);
        cap.setColor(Color.WHITE);
        c.drawCircle(cx, cy, radius * 0.025f, cap);

        postInvalidateOnAnimation();
    }

    private void drawCenteredText(Canvas c, String text, float x, float y, TextPaint p) {
        p.getTextBounds(text, 0, text.length(), textBounds);
        c.drawText(text, x, y - textBounds.exactCenterY(), p);
    }

    // frac: 0..1 for full circle
    private void drawHand(Canvas c, float cx, float cy, float length, float frac, Paint p) {
        double angle = Math.toRadians(frac * 360d); // ✅ corrected full circle
        float x = cx + (float) Math.sin(angle) * length;
        float y = cy - (float) Math.cos(angle) * length;
        c.drawLine(cx, cy, x, y, p);
    }
}
