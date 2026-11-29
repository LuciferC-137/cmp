package com.luciferc137.cmp.shader.assets;

import com.luciferc137.cmp.MainApp;
import com.luciferc137.cmp.shader.ShaderBackgroundEngine;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.io.IOException;
import java.util.logging.Level;
import java.util.stream.Collectors;

public class AssetsAccessor {

    private static AssetsAccessor instance;
    private static final String ASSETS_FOLDER_NAME = "assets";
    private static final String SHADERS_FOLDER_NAME = "shaders";
    private static final String BACKGROUNDS_FOLDER_NAME = "backgrounds";
    private final Path assetsPath;
    private final Path shadersPath;
    private final Path backgroundsPath;

    private AssetsAccessor() {
        this.assetsPath = MainApp.getAppFolder().resolve(ASSETS_FOLDER_NAME);
        this.shadersPath = assetsPath.resolve(SHADERS_FOLDER_NAME);
        this.backgroundsPath = assetsPath.resolve(BACKGROUNDS_FOLDER_NAME);
    }

    public static AssetsAccessor getInstance() {
        if (instance == null) {
            instance = new AssetsAccessor();
        }
        return instance;
    }

    public static void ensureFolders() {
        getInstance().internalEnsureFolders();
    }

    private void internalEnsureFolders() {
        try {
            if (!Files.exists(assetsPath)) {
                Files.createDirectory(assetsPath);
            }
            if (!Files.exists(shadersPath)) {
                Files.createDirectory(shadersPath);
            } else if (!Files.exists(shadersPath.resolve(getDefaultShaderResource().getFileName())
            )) {
                Files.copy(getDefaultShaderResource(), shadersPath.resolve(getDefaultShaderResource().getFileName()));
            }
            if (!Files.exists(backgroundsPath)) {
                Files.createDirectory(backgroundsPath);
            } else if (!Files.exists(backgroundsPath.resolve(getDefaultImageResource().getFileName())
            )) {
                Files.copy(getDefaultImageResource(), backgroundsPath.resolve(getDefaultImageResource().getFileName()));
            }
        } catch (IOException e) {
            MainApp.logger.log(Level.WARNING, "Failed to ensure assets folders: " + e.getMessage(), e);
        }
    }

    public static List<Path> getAvailableShaders() {
        return getInstance().getAvailableShadersInternal();
    }

    public static List<Path> getAvailableBackgrounds() {
        return getInstance().getAvailableBackgroundsInternal();
    }

    private List<Path> getAvailableShadersInternal() {
        try {
            return Files.list(shadersPath).filter(this::isValidShaderFile).collect(Collectors.toList());
        } catch (IOException e) {
            MainApp.logger.log(Level.WARNING, "Failed to read shaders: " + e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    private List<Path> getAvailableBackgroundsInternal() {
        try {
            return Files.list(backgroundsPath).filter(this::isValidBackgroundFile).collect(Collectors.toList());
        } catch (IOException e) {
            MainApp.logger.log(Level.WARNING, "Failed to read backgrounds: " + e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    private boolean isValidShaderFile(Path file) {
        return Files.isRegularFile(file) && file.toString().endsWith(".frag");
    }

    private boolean isValidBackgroundFile(Path file) {
        return Files.isRegularFile(file) && (file.toString().endsWith(".png") || file.toString().endsWith(".jpg"));
    }

    public Path getDefaultShaderResource() {
        URL path = ShaderBackgroundEngine.class.getResource(ShaderBackgroundEngine.DEFAULT_SHADER_RESOURCE.toString());
        return path != null ? Path.of(path.getFile()) : null;
    }

    public Path getDefaultImageResource() {
        URL path = ShaderBackgroundEngine.class.getResource(ShaderBackgroundEngine.DEFAULT_IMG_RESOURCE.toString());
        return path != null ? Path.of(path.getFile()) : null;
    }
}
