package com.bank.ui;

import java.util.List;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.util.Duration;

/**
 * Reusable JavaFX animation helpers for smooth, modern UI motion and visual feedback.
 */
public final class UiAnimations {

    private UiAnimations() {}

    /** Smoothly fades and glides a node upward into place. */
    public static void fadeSlideIn(Node node, double delayMillis) {
        node.setOpacity(0.0);
        node.setTranslateY(10.0);

        FadeTransition fade = new FadeTransition(Duration.millis(260), node);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.setInterpolator(Interpolator.EASE_OUT);

        TranslateTransition slide = new TranslateTransition(Duration.millis(260), node);
        slide.setFromY(10.0);
        slide.setToY(0.0);
        slide.setInterpolator(Interpolator.EASE_OUT);

        ParallelTransition combined = new ParallelTransition(fade, slide);
        combined.setDelay(Duration.millis(delayMillis));
        combined.play();
    }

    /** Plays a clean staggered entrance across a row or group of cards. */
    public static void staggeredEntrance(List<? extends Node> nodes) {
        for (int i = 0; i < nodes.size(); i++) {
            fadeSlideIn(nodes.get(i), i * 55.0);
        }
    }

    /** Subtle scale pulse drawing attention to updated numbers or successful actions. */
    public static void pulse(Node node) {
        ScaleTransition up = new ScaleTransition(Duration.millis(110), node);
        up.setToX(1.045);
        up.setToY(1.045);
        up.setInterpolator(Interpolator.EASE_OUT);

        ScaleTransition down = new ScaleTransition(Duration.millis(140), node);
        down.setToX(1.0);
        down.setToY(1.0);
        down.setInterpolator(Interpolator.EASE_IN);

        new SequentialTransition(up, down).play();
    }

    /** Horizontal error shake for invalid inputs (e.g. wrong ATM PIN or domain exception). */
    public static void shakeError(Node node) {
        TranslateTransition t1 = shiftX(node, 7, 45);
        TranslateTransition t2 = shiftX(node, -7, 50);
        TranslateTransition t3 = shiftX(node, 5, 45);
        TranslateTransition t4 = shiftX(node, -5, 45);
        TranslateTransition reset = shiftX(node, 0, 40);
        new SequentialTransition(t1, t2, t3, t4, reset).play();
    }

    /** Smooth gentle hover elevation for interactive cards and UML nodes. */
    public static void attachHoverLift(Node node) {
        node.setOnMouseEntered(e -> {
            TranslateTransition lift = new TranslateTransition(Duration.millis(140), node);
            lift.setToY(-2.5);
            lift.setInterpolator(Interpolator.EASE_OUT);
            lift.play();
        });
        node.setOnMouseExited(e -> {
            TranslateTransition settle = new TranslateTransition(Duration.millis(150), node);
            settle.setToY(0.0);
            settle.setInterpolator(Interpolator.EASE_OUT);
            settle.play();
        });
    }

    /** Brief smooth crossfade when toggling Light / Dark theme stylesheets. */
    public static void crossfade(Node root) {
        FadeTransition fade = new FadeTransition(Duration.millis(220), root);
        fade.setFromValue(0.84);
        fade.setToValue(1.0);
        fade.setInterpolator(Interpolator.EASE_OUT);
        fade.play();
    }

    private static TranslateTransition shiftX(Node node, double toX, double millis) {
        TranslateTransition tt = new TranslateTransition(Duration.millis(millis), node);
        tt.setToX(toX);
        return tt;
    }
}
