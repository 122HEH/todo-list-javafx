package com.example.todolist;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.util.Duration;

/**
 * Classe utilitaire pour les animations réutilisables dans toute l'application
 */
public class AnimationUtils {

    // === ANIMATIONS DE BASE ===

    /**
     * Zoom sur un élément
     */
    public void zoomIn(Node node, double scale, int durationMs) {
        ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(durationMs), node);
        scaleTransition.setToX(scale);
        scaleTransition.setToY(scale);
        scaleTransition.play();
    }

    public void zoomOut(Node node, int durationMs) {
        ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(durationMs), node);
        scaleTransition.setToX(1.0);
        scaleTransition.setToY(1.0);
        scaleTransition.play();
    }

    /**
     * Rotation complète de 360 degrés
     */
    public void rotate360(Node node, int durationMs) {
        RotateTransition rotate = new RotateTransition(Duration.millis(durationMs), node);
        rotate.setByAngle(360);
        rotate.play();
    }

    /**
     * Apparition en fade-in avec zoom
     */
    public void fadeInZoom(Node node, int durationMs) {
        node.setOpacity(0);
        node.setScaleX(0.8);
        node.setScaleY(0.8);

        FadeTransition fade = new FadeTransition(Duration.millis(durationMs), node);
        fade.setToValue(1);

        ScaleTransition scale = new ScaleTransition(Duration.millis(durationMs), node);
        scale.setToX(1.0);
        scale.setToY(1.0);

        ParallelTransition parallel = new ParallelTransition(fade, scale);
        parallel.play();
    }

    /**
     * Disparition en fade-out avec rétrécissement
     */
    public void fadeOutShrink(Node node, int durationMs, Runnable onFinished) {
        FadeTransition fade = new FadeTransition(Duration.millis(durationMs), node);
        fade.setToValue(0);

        ScaleTransition scale = new ScaleTransition(Duration.millis(durationMs), node);
        scale.setToX(0.8);
        scale.setToY(0.8);

        ParallelTransition parallel = new ParallelTransition(fade, scale);
        parallel.setOnFinished(e -> {
            if (onFinished != null) onFinished.run();
        });
        parallel.play();
    }

    // === ANIMATIONS DE BOUTONS ===

    /**
     * Effet de pression sur un bouton
     */
    public void setupButtonPressEffect(Node button) {
        button.setOnMousePressed(e -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(100), button);
            scale.setToX(0.95);
            scale.setToY(0.95);
            scale.play();
        });

        button.setOnMouseReleased(e -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(100), button);
            scale.setToX(1.0);
            scale.setToY(1.0);
            scale.play();
        });
    }

    /**
     * Effet de survol sur un bouton
     */
    public void setupButtonHoverEffect(Node button) {
        button.setOnMouseEntered(e -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(200), button);
            scale.setToX(1.05);
            scale.setToY(1.05);
            scale.play();
        });

        button.setOnMouseExited(e -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(200), button);
            scale.setToX(1.0);
            scale.setToY(1.0);
            scale.play();
        });
    }

    // === ANIMATIONS AVANCÉES ===

    /**
     * Vibration légère (pour erreur ou attention)
     */
    public void shake(Node node, int durationMs) {
        TranslateTransition shake = new TranslateTransition(Duration.millis(durationMs), node);
        shake.setFromX(0);
        shake.setByX(10);
        shake.setCycleCount(4);
        shake.setAutoReverse(true);
        shake.play();
    }

    /**
     * Pulse (agrandissement/rétrécissement répété)
     */
    public void pulse(Node node, int durationMs, int cycles) {
        ScaleTransition pulse = new ScaleTransition(Duration.millis(durationMs), node);
        pulse.setFromX(1.0);
        pulse.setFromY(1.0);
        pulse.setToX(1.1);
        pulse.setToY(1.1);
        pulse.setCycleCount(cycles);
        pulse.setAutoReverse(true);
        pulse.play();
    }
}