package com.luciferc137.cmp.settings;

import com.luciferc137.cmp.shader.ShaderBackgroundEngine;

/**
 * Class representing the application settings.
 * This class is serialized to JSON by SettingsManager.
 */
public class Settings {

    /**
     * Last used volume (0-100)
     */
    private int lastVolume = 50;

    /**
     * Music folder path
     */
    private String musicFolderPath = "";

    /**
     * Background render mode
     */
    private ShaderBackgroundEngine.RenderMode renderMode = ShaderBackgroundEngine.RenderMode.SHADER;

    /**
     * Selected shader path
     */
    private String selectedShaderPath = "";

    /**
     * Selected background image path
     */
    private String selectedImagePath = "";

    /**
     * Selected background color
     */
    private String selectedColor = ShaderBackgroundEngine.DEFAULT_COLOR.toString();

    /**
     * Show Lyrics in main window
     */
    private boolean showLyricsMainWindow = false;

    public Settings() {
        // Default constructor for deserialization
    }

    public int getLastVolume() {
        return lastVolume;
    }

    public void setLastVolume(int lastVolume) {
        this.lastVolume = Math.clamp(lastVolume, 0, 100);
    }

    public String getMusicFolderPath() {
        return musicFolderPath;
    }

    public void setMusicFolderPath(String musicFolderPath) {
        this.musicFolderPath = musicFolderPath != null ? musicFolderPath : "";
    }

    public ShaderBackgroundEngine.RenderMode getRenderMode() {
        return renderMode;
    }

    public void setRenderMode(ShaderBackgroundEngine.RenderMode renderMode) {
        this.renderMode = renderMode;
    }

    public String getSelectedShaderPath() {
        return selectedShaderPath;
    }

    public void setSelectedShaderPath(String selectedShaderPath) {
        this.selectedShaderPath = selectedShaderPath != null ? selectedShaderPath : "";
    }

    public String getSelectedImagePath() {
        return selectedImagePath;
    }

    public void setSelectedImagePath(String selectedImagePath) {
        this.selectedImagePath = selectedImagePath != null ? selectedImagePath : "";
    }

    public String getSelectedColor() {
        return selectedColor;
    }

    public void setSelectedColor(String selectedColor) {
        this.selectedColor = selectedColor != null ? selectedColor : ShaderBackgroundEngine.DEFAULT_COLOR.toString();
    }

    public boolean isShowLyricsMainWindow() {
        return showLyricsMainWindow;
    }

    public void setShowLyricsMainWindow(boolean showLyricsMainWindow) {
        this.showLyricsMainWindow = showLyricsMainWindow;
    }

    @Override
    public String toString() {
        return "Settings{" +
                "lastVolume=" + lastVolume +
                ", musicFolderPath='" + musicFolderPath + '\'' +
                ", selectedShaderPath='" + selectedShaderPath + '\'' +
                ", selectedImagePath='" + selectedImagePath + '\'' +
                ", selectedColor='" + selectedColor + '\'' +
                ", renderMode=" + renderMode.toString() +
                ", showLyricsMainWindow=" + showLyricsMainWindow +
                '}';
    }
}

