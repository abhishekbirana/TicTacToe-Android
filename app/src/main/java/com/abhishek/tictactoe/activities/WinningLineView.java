
package com.abhishek.tictactoe.activities;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

public class WinningLineView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    private float progress = 0f;
    private float startX, startY, endX, endY;

    public WinningLineView(Context context, AttributeSet attrs) {
        super(context, attrs);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(7f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setShadowLayer(12f, 0, 0, 0xFF42D9FF);

        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    public void showWinningLine(int[] combination, int color) {

        if (combination == null || combination.length != 3) {
            return;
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

        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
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

        float currentX = startX + (endX - startX) * progress;
        float currentY = startY + (endY - startY) * progress;

        path.reset();
        path.moveTo(startX, startY);
        path.lineTo(currentX, currentY);

        canvas.drawPath(path, paint);
    }

    public void clearLine() {
        progress = 0f;
        invalidate();
    }
}
