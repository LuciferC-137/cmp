package com.luciferc137.cmp;

import com.luciferc137.cmp.shader.assets.AssetsAccessor;
import com.luciferc137.cmp.ui.Coordinator;
import com.luciferc137.cmp.ui.controllers.MainController;
import com.luciferc137.cmp.ui.keyboard.MprisMediaKeyService;
import com.luciferc137.cmp.ui.utils.ThemeManager;
import com.luciferc137.cmp.ui.keyboard.KeyBoardShortCut;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.logging.Logger;


public class MainApp extends Application {
    public static KeyBoardShortCut keyBoardShortCut;
    public static MprisMediaKeyService mprisMediaKeyService;
    public static Logger logger = Logger.getLogger(MainApp.class.getName());
    private static final String APP_FOLDER_NAME = ".cmp";

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/ui/main.fxml")
        );

        Scene scene = new Scene(loader.load());
        MainController controller = loader.getController();
        keyBoardShortCut = new KeyBoardShortCut(controller);
        keyBoardShortCut.mainSceneShortcuts(scene);

        mprisMediaKeyService = new MprisMediaKeyService(controller, "CMP", "CMP");
        mprisMediaKeyService.register();
        MainApp.mprisMediaKeyService.setPositionSupplier(Coordinator.playbackHandler()::getCurrentPosition);

        // Assets Consistency Check
        AssetsAccessor.ensureFolders();

        // Apply dark theme stylesheet
        scene.getStylesheets().add(ThemeManager.getDarkThemeUrl());

        stage.setTitle("Custom Music Player");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    @Override
    public void stop() throws Exception {
        super.stop();
        mprisMediaKeyService.unregister();
    }

    /**
     * Returns the app folder path (~/.cmp/).
     */
    public static Path getAppFolder() {
        String userHome = System.getProperty("user.home");
        return Paths.get(userHome, APP_FOLDER_NAME);
    }
}