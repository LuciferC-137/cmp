package com.luciferc137.cmp.shader;

import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Public facade of the shader background system.
 */
public final class ShaderBackgroundEngine {


    public enum RenderMode {
        SHADER("Shader"),
        STATIC_IMAGE("Static Image"),
        BG_COLOR("Background Color");

        private final String displayName;
        RenderMode(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }

    public static final Path DEFAULT_IMG_RESOURCE = Path.of("/assets/placeholder_bg.png");
    public static final Path DEFAULT_SHADER_RESOURCE = Path.of("/assets/square_bg.frag");
    public static final Color DEFAULT_COLOR = Color.valueOf("0x1a1a1aff");
    private static final int DEFAULT_WIDTH = 16;
    private static final int DEFAULT_HEIGHT = 16;

    private final ReadOnlyObjectWrapper<Image> outputImage =
            new ReadOnlyObjectWrapper<>(this, "outputImage");
    private final SimpleBooleanProperty running =
            new SimpleBooleanProperty(this, "running", false);

    private int viewportWidth = DEFAULT_WIDTH;
    private int viewportHeight = DEFAULT_HEIGHT;
    private RenderMode renderMode = RenderMode.BG_COLOR;
    private ShaderRenderer renderer;

    private final AtomicLong generation = new AtomicLong();

    private Path shaderPath;
    private Path staticImagePath;
    private Color backgroundColor = DEFAULT_COLOR;

    public ShaderBackgroundEngine() {
        this.shaderPath = Path.of(getDefaultShaderResource());
        this.staticImagePath = Path.of(getDefaultImageResource());
    }

    /**
     * Start the engine. Must be called from the JavaFX Application Thread.
     * Shows the static placeholder immediately, then spawns the dedicated
     * GL render thread, which takes over {@link #outputImageProperty()} as
     * soon as its first frame is ready. Call {@link #resize} beforehand (or
     * shortly after) with the real background size — it defaults to a small
     * placeholder size otherwise.
     */
    public void start() {
        if (running.get()) {
            return;
        }
        final long gen = generation.incrementAndGet();
        switch (renderMode) {
            case SHADER -> {
                renderer = new ShaderRenderer(shaderPath, viewportWidth, viewportHeight,
                        img -> publish(gen, img));
                renderer.start();
            }
            case STATIC_IMAGE -> loadImage(staticImagePath);
            case BG_COLOR -> loadSolidBackground(backgroundColor);
        }
        running.set(true);
    }

    /**
     * Stop the engine and release its GL resources. Blocks briefly (up to
     * ~1s) until the render thread has shut down cleanly.
     */
    public void stop() {
        generation.incrementAndGet();
        if (!running.get()) {
            return;
        }
        if (renderer != null) {
            renderer.stop();
        }
        renderer = null;
        running.set(false);
    }

    private void publish(long gen, Image img) {
        if (Platform.isFxApplicationThread()) {
            if (gen == generation.get()) outputImage.set(img);
        } else {
            Platform.runLater(() -> {
                if (gen == generation.get()) outputImage.set(img);
            });
        }
    }

    /**
     * Set the shader path. If the path is not valid, falls back to the default shader.
     */
    public void setShaderPath(Path shaderPath) {
        this.shaderPath = isValidFile(shaderPath) ? shaderPath : Path.of(getDefaultShaderResource());
        restartIfActive(RenderMode.SHADER);
    }

    public String getDefaultShaderResource() {
        URL path = ShaderBackgroundEngine.class.getResource(DEFAULT_SHADER_RESOURCE.toString());
        return path != null ? path.getFile() : "";
    }

    /**
     * Set the static image path. If the path is not valid, falls back to the default image.
     */
    public void setStaticImagePath(Path staticImagePath) {
        this.staticImagePath = isValidFile(staticImagePath) ? staticImagePath : Path.of(getDefaultImageResource());
        restartIfActive(RenderMode.STATIC_IMAGE);
    }

    public String getDefaultImageResource() {
        URL path = ShaderBackgroundEngine.class.getResource(DEFAULT_IMG_RESOURCE.toString());
        return path != null ? path.getFile() : "";
    }

    /**
     * Set the background color. If the color is null, falls back to the default color.
     */
    public void setBackgroundColor(Color backgroundColor) {
        this.backgroundColor = backgroundColor != null ? backgroundColor : DEFAULT_COLOR;
        restartIfActive(RenderMode.BG_COLOR);
    }

    /**
     * Switches the engine to a different render mode. Restarts the engine.
     */
    public void setRenderMode(RenderMode mode) {
        if (renderMode == mode) {
            return;
        }
        renderMode = mode;
        if (running.get()) {
            stop();
            start();
        }
    }

    /**
     * Inform the engine of the current display size of the background (in
     * JavaFX scene pixels), so it can correctly size the rendering target.
     */
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        this.viewportWidth  = Math.min(width, 4096);
        this.viewportHeight = Math.min(height, 4096);
        if (renderer != null) {
            renderer.requestResize(width, height);
        }
    }

    /**
     * Image currently produced by the engine. To bind to the background {@code ImageView}:
     * {@code backgroundView.imageProperty().bind(engine.outputImageProperty());}
     */
    public ReadOnlyObjectProperty<Image> outputImageProperty() {
        return outputImage.getReadOnlyProperty();
    }

    private void loadImage(Path imgPath) {
        try (InputStream stream = Files.newInputStream(imgPath)) {
            outputImage.set(new Image(stream));
        } catch (Exception e) {
            throw new IllegalStateException("Could not load image (" + imgPath + ")", e);
        }
    }

    private void loadSolidBackground(Color color) {
        WritableImage image = new WritableImage(1, 1);
        image.getPixelWriter().setColor(0, 0, color);
        outputImage.set(image);
    }

    /**
     * Applies a full configuration atomically. Restarts the engine once,
     * only if it was already running, so the result never depends on call order.
     */
    public void configure(RenderMode mode, Path shaderPath, Path imagePath, Color color) {
        boolean wasRunning = running.get();
        stop();

        this.renderMode = mode != null ? mode : RenderMode.SHADER;
        this.shaderPath = isValidFile(shaderPath) ? shaderPath : Path.of(getDefaultShaderResource());
        this.staticImagePath = isValidFile(imagePath) ? imagePath : Path.of(getDefaultImageResource());
        this.backgroundColor = color != null ? color : DEFAULT_COLOR;

        if (wasRunning) {
            start();
        }
    }

    private static boolean isValidFile(Path p) {
        return p != null && p.toFile().exists();
    }

    private void restartIfActive(RenderMode affectedMode) {
        if (running.get() && renderMode == affectedMode) {
            stop();
            start();
        }
    }
}