package com.danush.hydroutine;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.animation.ValueAnimator;

public class WaterLevelView extends View {

    private int fillPercent = 0; // 0..100
    private final Paint backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint wavePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float waveOffset = 0;

    public WaterLevelView(Context context) {
        super(context);
        init();
    }

    public WaterLevelView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public WaterLevelView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        // Dark blue background for contrast
        backgroundPaint.setColor(Color.parseColor("#1A1A2E"));
        backgroundPaint.setStyle(Paint.Style.STROKE);
        backgroundPaint.setStrokeWidth(8);
        
        // Water fill with gradient
        fillPaint.setStyle(Paint.Style.FILL);
        
        // Wave effect
        wavePaint.setColor(Color.parseColor("#4FC3F7"));
        wavePaint.setStyle(Paint.Style.FILL);
        wavePaint.setAlpha(180);
    }

    public void setFillPercent(int percent) {
        try {
            int target = Math.max(0, Math.min(100, percent));
            ValueAnimator animator = ValueAnimator.ofInt(this.fillPercent, target);
            animator.setDuration(800);
            animator.setInterpolator(new DecelerateInterpolator());
            animator.addUpdateListener(a -> {
                try {
                    this.fillPercent = (int) a.getAnimatedValue();
                    invalidate();
                } catch (Exception e) {
                    // Silent fail
                }
            });
            animator.start();
        } catch (Exception e) {
            // Silent fail to prevent crashes
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        try {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            float cornerRadius = 32;
            
            // Background container
            canvas.drawRoundRect(0, 0, w, h, cornerRadius, cornerRadius, backgroundPaint);
            
            // Fill level with gradient
            float fillHeight = h * (fillPercent / 100f);
            if (fillHeight > 0) {
                // Create gradient for water
                LinearGradient gradient = new LinearGradient(0, h - fillHeight, 0, h,
                        Color.parseColor("#81D4FA"), Color.parseColor("#29B6F6"), Shader.TileMode.CLAMP);
                fillPaint.setShader(gradient);
                
                // Draw water fill
                canvas.drawRoundRect(0, h - fillHeight, w, h, cornerRadius, cornerRadius, fillPaint);
                
                // Add wave effect
                drawWaves(canvas, w, h - fillHeight, fillHeight);
            }
        } catch (Exception e) {
            // Silent fail to prevent crashes
        }
    }

    private void drawWaves(Canvas canvas, float width, float waterTop, float waterHeight) {
        try {
            if (waterHeight < 20) return; // Don't draw waves for very low water
            
            waveOffset += 0.1f;
            Path wavePath = new Path();
            float waveHeight = Math.min(15, waterHeight * 0.1f);
            
            wavePath.moveTo(0, waterTop);
            for (float x = 0; x <= width; x += 5) {
                float y = waterTop + (float) (Math.sin((x * 0.02) + waveOffset) * waveHeight);
                wavePath.lineTo(x, y);
            }
            wavePath.lineTo(width, waterTop);
            wavePath.close();
            
            canvas.drawPath(wavePath, wavePaint);
        } catch (Exception e) {
            // Silent fail to prevent crashes
        }
    }
}



