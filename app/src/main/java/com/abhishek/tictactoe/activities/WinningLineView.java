
package com.abhishek.tictactoe.activities;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

public class WinningLineView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private float startX;
    private float startY;
    private float endX;
    private float endY;
    private float progress;

    private ValueAnimator animator;

    public WinningLineView(Context context, AttributeSet attrs) {
        super(context, attrs);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(7f);
        paint.setStrokeCap(Paint.Cap.ROUND);

        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    public void showWinningLine(int[] combination, int color) {

        if (combination == null || combination.length != 3) {
            return;
        }

        if (animator != null) {
            animator.cancel();
        }

        float cellWidth = getWidth() / 3f;
        float cellHeight = getHeight() / 3f;

        int first = combination[0];
        int last = combination[2];

        startX = (first % 3 + 0.5f) * cellWidth;
        startY = (first / 3 + 0.5f) * cellHeight;

        endX = (last % 3 + 0.5f) * cellWidth;
        endY = (last / 3 + 0.5f) * cellHeight;

        paint.setColor(color);
        paint.setShadowLayer(12f, 0, 0, color);

        progress = 0f;

        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(600);
        animator.setInterpolator(new DecelerateInterpolator());

        animator.addUpdateListener(animation -> {
            progress = (float) animation.getAnimatedValue();
            invalidate();
        });

        animator.start();
    }


    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (progress <= 0f) {
            return;
        }

        float currentX = startX + (endX - startX) * progress;
        float currentY = startY + (endY - startY) * progress;

        canvas.drawLine(startX, startY, currentX, currentY, paint);
    }

    public void clearLine() {
        if (animator != null) {
            animator.cancel();
            animator = null;
        }

        progress = 0f;

        startX = 0f;
        startY = 0f;
        endX = 0f;
        endY = 0f;

        paint.clearShadowLayer();

        invalidate();
    }

}
