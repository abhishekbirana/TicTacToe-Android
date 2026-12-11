
package com.abhishek.tictactoe.activities;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

public class DrawCountdownView extends View {

    private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint numberPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF ringBounds = new RectF();

    private float progress = 0f;
    private float numberScale = 1f;

    private ValueAnimator animator;

    public DrawCountdownView(Context context, AttributeSet attrs) {
        super(context, attrs);
        initialize();
    }

    public DrawCountdownView(Context context) {
        super(context);
        initialize();
    }

    private void initialize() {

        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setStrokeWidth(9f);
        ringPaint.setStrokeCap(Paint.Cap.ROUND);
        ringPaint.setColor(0xFF42D9FF);

        backgroundPaint.setStyle(Paint.Style.STROKE);
        backgroundPaint.setStrokeWidth(9f);
        backgroundPaint.setColor(0xFF30445E);

        numberPaint.setColor(0xFFFFFFFF);
        numberPaint.setTextAlign(Paint.Align.CENTER);
        numberPaint.setTypeface(android.graphics.Typeface.create(
                "sans-serif-black",
                android.graphics.Typeface.BOLD
        ));
    }

    public void startCountdown() {

        stopCountdown();

        progress = 0f;
        numberScale = 1f;

        animator = ValueAnimator.ofFloat(0f, 1f);

        animator.setDuration(3000);
        animator.setInterpolator(new LinearInterpolator());

        animator.addUpdateListener(animation -> {

            progress = (float) animation.getAnimatedValue();

            float pulse = (float) Math.sin(progress * Math.PI * 8);

            numberScale = 1f + (pulse * 0.07f);

            invalidate();
        });

        animator.start();
    }

    public void stopCountdown() {

        if (animator != null) {
            animator.cancel();
            animator = null;
        }

        progress = 0f;
        numberScale = 1f;

        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float centerX = getWidth() / 2f;
        float centerY = getHeight() / 2f;
        float radius = Math.min(getWidth(), getHeight()) / 2f - 12f;

        ringBounds.set(
                centerX - radius,
                centerY - radius,
                centerX + radius,
                centerY + radius
        );

        canvas.drawArc(ringBounds, 0, 360, false, backgroundPaint);
        canvas.drawArc(ringBounds, -90, progress * 360f, false, ringPaint);

        String number;

        if (progress < 0.3333f) {
            number = "3";
        } else if (progress < 0.6666f) {
            number = "2";
        } else if (progress < 1f) {
            number = "1";
        } else {
            number = "0";
        }

        numberPaint.setTextSize(radius * 0.95f);

        canvas.save();
        canvas.scale(numberScale, numberScale, centerX, centerY);

        Paint.FontMetrics metrics = numberPaint.getFontMetrics();
        float textY = centerY - (metrics.ascent + metrics.descent) / 2f;

        canvas.drawText(number, centerX, textY, numberPaint);
        canvas.restore();
    }
}
