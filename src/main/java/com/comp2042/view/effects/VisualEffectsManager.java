package com.comp2042.view.effects;

import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

/**
 * Manages lightweight, 60 FPS visual effects including coin-pickup particle bursts,
 * floating score popups, board flash/shake cues, and UI transitions without altering game tick speed.
 */
public class VisualEffectsManager {

    private static final int MAX_PARTICLES = 48;
    private static final int MAX_FLOATING_TEXTS = 8;

    private final double[] px = new double[MAX_PARTICLES];
    private final double[] py = new double[MAX_PARTICLES];
    private final double[] pvx = new double[MAX_PARTICLES];
    private final double[] pvy = new double[MAX_PARTICLES];
    private final double[] pLife = new double[MAX_PARTICLES];
    private final double[] pMaxLife = new double[MAX_PARTICLES];
    private final Color[] pColor = new Color[MAX_PARTICLES];

    private final double[] fx = new double[MAX_FLOATING_TEXTS];
    private final double[] fy = new double[MAX_FLOATING_TEXTS];
    private final double[] fLife = new double[MAX_FLOATING_TEXTS];
    private final String[] fText = new String[MAX_FLOATING_TEXTS];
    private final Color[] fColor = new Color[MAX_FLOATING_TEXTS];

    private double flashAlpha = 0.0;
    private Color flashColor = Color.TRANSPARENT;
    private double shakeRemaining = 0.0;
    private double shakeIntensity = 0.0;
    private final Font floatingFont = Font.font("Segoe UI", FontWeight.BOLD, 13);

    private AnimationTimer effectTimer;
    private long lastNanos = 0L;

    /**
     * Constructs a {@code VisualEffectsManager}.
     */
    public VisualEffectsManager() {
    }

    /**
     * Starts the 60 FPS effect loop if not already running.
     *
     * @param onFrame callback invoked each frame while effects are active
     */
    public void ensureRunning(Runnable onFrame) {
        if (effectTimer != null) {
            return;
        }
        lastNanos = 0L;
        effectTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastNanos == 0L) {
                    lastNanos = now;
                    return;
                }
                double dt = Math.min(0.05, (now - lastNanos) / 1_000_000_000.0);
                lastNanos = now;
                update(dt);
                if (onFrame != null) {
                    onFrame.run();
                }
                if (!hasActiveEffects()) {
                    stopLoop();
                }
            }
        };
        effectTimer.start();
    }

    /**
     * Spawns a burst of particles and a floating "+N" label at the given canvas coordinates.
     *
     * @param cx     center X in pixels
     * @param cy     center Y in pixels
     * @param points points awarded
     * @param color  accent color for the burst
     */
    public void spawnCoinBurst(double cx, double cy, int points, Color color) {
        Color burstColor = color != null ? color : Color.GOLD;
        int spawned = 0;
        for (int i = 0; i < MAX_PARTICLES && spawned < 14; i++) {
            if (pLife[i] <= 0.0) {
                double angle = (Math.PI * 2.0 * spawned) / 14.0;
                double speed = 45.0 + (spawned % 3) * 25.0;
                px[i] = cx;
                py[i] = cy;
                pvx[i] = Math.cos(angle) * speed;
                pvy[i] = Math.sin(angle) * speed;
                pMaxLife[i] = 0.45;
                pLife[i] = 0.45;
                pColor[i] = burstColor;
                spawned++;
            }
        }
        for (int i = 0; i < MAX_FLOATING_TEXTS; i++) {
            if (fLife[i] <= 0.0) {
                fx[i] = cx;
                fy[i] = cy - 6.0;
                fLife[i] = 0.75;
                fText[i] = "+" + points;
                fColor[i] = burstColor.brighter();
                break;
            }
        }
    }

    /**
     * Triggers a brief colored board flash (e.g., on shrink, obstacle spawn, or death).
     *
     * @param color flash color
     * @param alpha initial opacity in [0, 1]
     */
    public void triggerFlash(Color color, double alpha) {
        this.flashColor = color != null ? color : Color.WHITE;
        this.flashAlpha = Math.max(0.0, Math.min(1.0, alpha));
    }

    /**
     * Triggers a short screen-shake effect on a target node (e.g., the board frame on death).
     *
     * @param target    node to shake
     * @param intensity maximum pixel offset
     * @param duration  duration in seconds
     */
    public void triggerShake(Node target, double intensity, double duration) {
        this.shakeIntensity = intensity;
        this.shakeRemaining = duration;
        if (target != null) {
            TranslateTransition tt = new TranslateTransition(Duration.millis(45), target);
            tt.setFromX(-intensity);
            tt.setToX(intensity);
            tt.setCycleCount(6);
            tt.setAutoReverse(true);
            tt.setOnFinished(e -> target.setTranslateX(0));
            tt.play();
        }
    }

    /**
     * Plays a quick scale "pop" animation on a score label.
     *
     * @param node target label or node
     */
    public void playScorePop(Node node) {
        if (node == null) {
            return;
        }
        ScaleTransition st = new ScaleTransition(Duration.millis(110), node);
        st.setFromX(1.0);
        st.setFromY(1.0);
        st.setToX(1.22);
        st.setToY(1.22);
        st.setAutoReverse(true);
        st.setCycleCount(2);
        st.setOnFinished(e -> {
            node.setScaleX(1.0);
            node.setScaleY(1.0);
        });
        st.play();
    }

    /**
     * Slides and fades in an overlay node (e.g., Game Over or Level Complete banner).
     *
     * @param overlay target overlay node
     */
    public void playOverlaySlideIn(Node overlay) {
        if (overlay == null) {
            return;
        }
        overlay.setOpacity(0.0);
        overlay.setTranslateY(-18.0);
        FadeTransition ft = new FadeTransition(Duration.millis(220), overlay);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);
        TranslateTransition tt = new TranslateTransition(Duration.millis(220), overlay);
        tt.setFromY(-18.0);
        tt.setToY(0.0);
        ft.play();
        tt.play();
    }

    private void update(double dt) {
        for (int i = 0; i < MAX_PARTICLES; i++) {
            if (pLife[i] > 0.0) {
                px[i] += pvx[i] * dt;
                py[i] += pvy[i] * dt;
                pLife[i] -= dt;
            }
        }
        for (int i = 0; i < MAX_FLOATING_TEXTS; i++) {
            if (fLife[i] > 0.0) {
                fy[i] -= 28.0 * dt;
                fLife[i] -= dt;
            }
        }
        if (flashAlpha > 0.0) {
            flashAlpha = Math.max(0.0, flashAlpha - dt * 2.4);
        }
        if (shakeRemaining > 0.0) {
            shakeRemaining = Math.max(0.0, shakeRemaining - dt);
        }
    }

    /**
     * Renders active particles, floating score popups, and board flash onto the canvas.
     *
     * @param gc     graphics context
     * @param width  canvas width
     * @param height canvas height
     */
    public void render(GraphicsContext gc, double width, double height) {
        if (flashAlpha > 0.01) {
            gc.save();
            gc.setGlobalAlpha(flashAlpha);
            gc.setFill(flashColor);
            gc.fillRect(0, 0, width, height);
            gc.restore();
        }
        for (int i = 0; i < MAX_PARTICLES; i++) {
            if (pLife[i] > 0.0) {
                double ratio = pLife[i] / pMaxLife[i];
                gc.save();
                gc.setGlobalAlpha(ratio);
                gc.setFill(pColor[i]);
                double size = 3.0 + 3.0 * ratio;
                gc.fillOval(px[i] - size * 0.5, py[i] - size * 0.5, size, size);
                gc.restore();
            }
        }
        for (int i = 0; i < MAX_FLOATING_TEXTS; i++) {
            if (fLife[i] > 0.0) {
                gc.save();
                gc.setGlobalAlpha(Math.min(1.0, fLife[i] * 1.5));
                gc.setFill(fColor[i]);
                gc.setFont(floatingFont);
                gc.fillText(fText[i], fx[i] - 10.0, fy[i]);
                gc.restore();
            }
        }
    }

    private boolean hasActiveEffects() {
        if (flashAlpha > 0.01 || shakeRemaining > 0.0) {
            return true;
        }
        for (int i = 0; i < MAX_PARTICLES; i++) {
            if (pLife[i] > 0.0) {
                return true;
            }
        }
        for (int i = 0; i < MAX_FLOATING_TEXTS; i++) {
            if (fLife[i] > 0.0) {
                return true;
            }
        }
        return false;
    }

    /**
     * Stops the effect animation timer and clears all active effects.
     */
    public void stopLoop() {
        if (effectTimer != null) {
            effectTimer.stop();
            effectTimer = null;
        }
    }
}
