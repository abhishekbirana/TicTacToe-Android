
package com.abhishek.tictactoe.activities;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import java.util.Random;

public class ConfettiView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random();

    private final int[] colors = {
            0xFFFF5252,
            0xFFFFC107,
            0xFF00E676,
            0xFF40C4FF,
            0xFFE040FB,
            0xFFFF9100
    };

    private final float[] startX = new float[100];
    private final float[] startY = new float[100];
    private final float[] speedX = new float[100];
    private final float[] speedY = new float[100];
    private final float[] sizes = new float[100];
    private final float[] rotations = new float[100];
    private final int[] particleColors = new int[100];

    private ValueAnimator animator;
    private float progress;

    public ConfettiView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void startConfetti() {

        if (animator != null) {
            animator.cancel();
        }

        float width = getWidth();
        float height = getHeight();

        for (int i = 0; i < 100; i++) {

            startX[i] = random.nextFloat() * width;
            startY[i] = -random.nextFloat() * height;

            speedX[i] = (random.nextFloat() - 0.5f) * 250f;
            speedY[i] = 350f + random.nextFloat() * 450f;

            sizes[i] = 6f + random.nextFloat() * 9f;
            rotations[i] = random.nextFloat() * 360f;

            particleColors[i] = colors[
                    random.nextInt(colors.length)
                    ];
        }

        progress = 0f;
        setVisibility(VISIBLE);

        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(3000);
        animator.setInterpolator(new LinearInterpolator());

        animator.addUpdateListener(animation -> {
            progress = (float) animation.getAnimatedValue();
            invalidate();
        });

        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                setVisibility(INVISIBLE);
            }
        });

        animator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float height = getHeight();

        for (int i = 0; i < 100; i++) {

            float x = startX[i] + speedX[i] * progress;

            float y = startY[i]
                    + speedY[i] * progress
                    + 350f * progress * progress;

            if (y < -20 || y > height + 20) {
                continue;
            }

            paint.setColor(particleColors[i]);
            paint.setAlpha(255);

            canvas.save();

            canvas.rotate(
                    rotations[i] + progress * 360f,
                    x,
                    y
            );

            RectF rect = new RectF(
                    x - sizes[i] / 2,
                    y - sizes[i] / 2,
                    x + sizes[i] / 2,
                    y + sizes[i] / 2
            );

            canvas.drawRoundRect(rect, 3f, 3f, paint);

            canvas.restore();
        }
    }

    public void stopConfetti() {

        if (animator != null) {
            animator.cancel();
            animator = null;
        }

        setVisibility(INVISIBLE);
    }
}
