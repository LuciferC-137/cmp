package com.luciferc137.cmp.ui.utils;

import com.luciferc137.cmp.shader.ShaderBackgroundEngine;
import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;

/**
 * Connects the background engine to an ImageView: binds the output image,
 * forwards the container size to the engine, and crops the image to fill
 * the container (like CSS "background-size: cover").
 */
public final class BackgroundBinder {

    private BackgroundBinder() {}

    public static void bind(ShaderBackgroundEngine engine, ImageView view, Region container) {
        view.setPreserveRatio(false);
        view.setSmooth(true);
        view.setManaged(false);
        view.imageProperty().bind(engine.outputImageProperty());

        Runnable onResize = () -> {
            engine.resize((int) Math.round(container.getWidth()),
                    (int) Math.round(container.getHeight()));
            fitCover(view, container);
        };

        container.widthProperty().addListener((o, a, b) -> onResize.run());
        container.heightProperty().addListener((o, a, b) -> onResize.run());
        view.imageProperty().addListener((o, a, b) -> fitCover(view, container));

        onResize.run();
    }

    private static void fitCover(ImageView view, Region container) {
        Image img = view.getImage();
        double w = container.getWidth();
        double h = container.getHeight();
        if (img == null || img.getWidth() <= 0 || img.getHeight() <= 0 || w <= 0 || h <= 0) {
            view.setViewport(null);
            return;
        }

        double scale = Math.max(w / img.getWidth(), h / img.getHeight());
        double viewW = w / scale;
        double viewH = h / scale;

        view.setViewport(new Rectangle2D(
                (img.getWidth() - viewW) / 2,
                (img.getHeight() - viewH) / 2,
                viewW, viewH));
        view.setFitWidth(w);
        view.setFitHeight(h);
    }
}