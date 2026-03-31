package com.example.flappythieu;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Random;

public class GameView extends View {
    private final Bitmap bird;
    private final Bitmap background;
    private int birdX, birdY, birdVelocity;
    private final int gravity = 3;
    private boolean isPlaying = false;
    private final Handler handler;
    private final Runnable runnable;
    
    private int score = 0;
    private final Paint scorePaint;
    private final Paint pipePaint;
    private final Paint aiStatusPaint;
    
    // Pipe variables
    private int pipeX;
    private final int pipeGap = 400;
    private int topPipeY;
    private final Random random;
    
    private final Rect bgRect = new Rect();
    private final int birdWidth = 150;
    private final int birdHeight;

    // AI Variables
    private boolean isAIEnabled = true;

    public GameView(Context context) {
        this(context, null);
    }

    public GameView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public GameView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        
        // Load and resize bird
        Bitmap originalBird = BitmapFactory.decodeResource(getResources(), R.drawable.progile_bird);
        birdHeight = (originalBird.getHeight() * birdWidth) / originalBird.getWidth();
        bird = Bitmap.createScaledBitmap(originalBird, birdWidth, birdHeight, true);
        
        // Load background
        background = BitmapFactory.decodeResource(getResources(), R.drawable.bg_game);
        
        random = new Random();
        handler = new Handler(Looper.getMainLooper());
        runnable = this::invalidate;

        scorePaint = new Paint();
        scorePaint.setColor(Color.WHITE);
        scorePaint.setTextSize(100);
        scorePaint.setFakeBoldText(true);
        scorePaint.setShadowLayer(5, 0, 0, Color.BLACK);

        aiStatusPaint = new Paint();
        aiStatusPaint.setColor(Color.YELLOW);
        aiStatusPaint.setTextSize(50);
        aiStatusPaint.setFakeBoldText(true);
        aiStatusPaint.setShadowLayer(3, 0, 0, Color.BLACK);

        pipePaint = new Paint();
        pipePaint.setColor(Color.GREEN);

        resetGame();
    }

    private void resetGame() {
        birdX = 100;
        birdY = 600;
        birdVelocity = 0;
        pipeX = 1000;
        topPipeY = -random.nextInt(500);
        score = 0;
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        
        int width = getWidth();
        int height = getHeight();

        // 1. Draw background
        if (background != null) {
            bgRect.set(0, 0, width, height);
            canvas.drawBitmap(background, null, bgRect, null);
        } else {
            canvas.drawColor(Color.CYAN);
        }

        if (isPlaying && !isInEditMode()) {
            // --- AI Logic ---
            if (isAIEnabled) {
                // Calculate the center of the gap
                int gapTop = 600 + topPipeY;
                int gapBottom = gapTop + pipeGap;
                int gapCenter = gapTop + (pipeGap / 2);
                
                // Bird's vertical center
                int birdCenterY = birdY + (birdHeight / 2);

                // AI decides to jump if bird is falling below the gap center
                // We add a small offset to make the movement look more natural
                if (birdCenterY > gapCenter) {
                    birdVelocity = -35; 
                }
            }

            // 2. Bird physics
            birdVelocity += gravity;
            birdY += birdVelocity;

            // 3. Pipe movement logic
            pipeX -= 15;
            if (pipeX < -200) {
                pipeX = width;
                topPipeY = -random.nextInt(600);
                score++;
            }

            // Check floor/ceiling collision
            if (birdY > height || birdY < 0) {
                isPlaying = false;
                resetGame();
            }
        }

        // 4. Draw bird
        if (bird != null) {
            canvas.drawBitmap(bird, birdX, birdY, null);
        }

        // 5. Draw pipes
        canvas.drawRect(pipeX, 0, pipeX + 150, 600 + topPipeY, pipePaint); // Upper pipe
        canvas.drawRect(pipeX, 600 + topPipeY + pipeGap, pipeX + 150, height, pipePaint); // Lower pipe

        // 6. Draw score and AI status
        canvas.drawText("Score: " + score, 50, 150, scorePaint);
        if (isAIEnabled) {
            canvas.drawText("AI MODE: ON", 50, 220, aiStatusPaint);
        }

        if (isPlaying && !isInEditMode()) {
            handler.postDelayed(runnable, 16);
        } else if (!isPlaying) {
            String msg = "TAP TO START";
            float textWidth = scorePaint.measureText(msg);
            canvas.drawText(msg, width/2f - textWidth/2f, height/2f, scorePaint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            // Manual jump
            birdVelocity = -35; 
            
            if (!isPlaying) {
                isPlaying = true;
                handler.post(runnable);
            }
            


            performClick();
        }
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}
