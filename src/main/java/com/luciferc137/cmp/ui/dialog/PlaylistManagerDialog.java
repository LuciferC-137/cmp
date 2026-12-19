package com.luciferc137.cmp.ui.dialog;

import com.luciferc137.cmp.database.LibraryService;
import com.luciferc137.cmp.database.model.PlaylistEntity;
import com.luciferc137.cmp.library.Music;
import com.luciferc137.cmp.ui.utils.ThemeManager;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Controller for the playlist management dialog.
 */
public class PlaylistManagerDialog {

    private final LibraryService libraryService = LibraryService.getInstance();
    private Consumer<PlaylistEntity> onPlaylistSelected;
    private Runnable onPlaylistCreated;

    /**
     * Shows a dialog to select or create a playlist.
     *
     * @param onSelect Callback when a playlist is selected
     * @param onCreate Callback when a new playlist is created
     */
    public static void show(Consumer<PlaylistEntity> onSelect, Runnable onCreate) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Playlist Manager");
        dialog.setHeaderText("Select or create a playlist");

        // Apply dark theme
        applyDarkTheme(dialog);

        ButtonType selectButtonType = new ButtonType("Select", ButtonBar.ButtonData.OK_DONE);
        ButtonType createButtonType = new ButtonType("New Playlist", ButtonBar.ButtonData.LEFT);
        dialog.getDialogPane().getButtonTypes().addAll(selectButtonType, createButtonType, ButtonType.CANCEL);

        LibraryService libraryService = LibraryService.getInstance();
        List<PlaylistEntity> playlists = libraryService.getAllPlaylists();

        dialog.initModality(Modality.WINDOW_MODAL);

        ListView<PlaylistEntity> listView = new ListView<>();
        listView.getItems().addAll(playlists);
        listView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(PlaylistEntity item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });
        listView.setPrefHeight(200);
        listView.setPrefWidth(300);

        VBox content = new VBox(10);
        content.getChildren().addAll(new Label("Available playlists:"), listView);
        content.setPadding(new Insets(10));

        dialog.getDialogPane().setContent(content);

        // Enable/disable select button based on selection
        dialog.getDialogPane().lookupButton(selectButtonType).setDisable(true);
        listView.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            dialog.getDialogPane().lookupButton(selectButtonType).setDisable(newVal == null);
        });

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent()) {
            if (result.get() == selectButtonType) {
                PlaylistEntity selected = listView.getSelectionModel().getSelectedItem();
                if (selected != null && onSelect != null) {
                    onSelect.accept(selected);
                }
            } else if (result.get() == createButtonType) {
                showCreatePlaylistDialog(onCreate, null);
            }
        }
    }

    /**
     * Shows a dialog to create a new playlist.
     *
     * @param onCreate Callback when a new playlist is created
     * @return Optional containing the created PlaylistEntity if successful, or empty if canceled
     */
    public static Optional<PlaylistEntity> showCreatePlaylistDialog(Runnable onCreate) {
        return showCreatePlaylistDialog(onCreate, null);
    }

    /**
     * Shows a dialog to create a new playlist.
     *
     * @param onCreate Callback when a new playlist is created
     * @param initialTracks Optional list of initial tracks to add to the playlist
     * @return Optional containing the created PlaylistEntity if successful, or empty if canceled
     */
    public static Optional<PlaylistEntity> showCreatePlaylistDialog(Runnable onCreate,
                                                                    @Nullable List<Music> initialTracks) {
        Dialog<PlaylistEntity> dialog = new Dialog<>();
        dialog.setTitle("Create Playlist");
        dialog.setHeaderText("Enter playlist details");

        // Apply dark theme
        applyDarkTheme(dialog);

        ButtonType createButtonType = new ButtonType("Create", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField nameField = new TextField();
        nameField.setPromptText("Playlist name");

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);

        dialog.getDialogPane().setContent(grid);

        // Disable create button if name is empty
        dialog.getDialogPane().lookupButton(createButtonType).setDisable(true);
        nameField.textProperty().addListener((obs, old, newVal) -> {
            dialog.getDialogPane().lookupButton(createButtonType).setDisable(
                    newVal == null || newVal.trim().isEmpty());
        });

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == createButtonType) {
                String name = nameField.getText().trim();
                if (!name.isEmpty()) {
                    LibraryService libraryService = LibraryService.getInstance();
                    Optional<PlaylistEntity> created = libraryService.createPlaylist(name);
                    if (created.isPresent() && initialTracks != null) {
                        libraryService.addMusicToPlaylist(created.get(), initialTracks);
                    }
                    if (created.isPresent()) {
                        if (onCreate != null) {
                            onCreate.run();
                        }
                        return created.get();
                    }
                }
            }
            return null;
        });

        return dialog.showAndWait();
    }

    /**
     * Shows a simple dialog to select a playlist for adding a song.
     *
     * @param onSelect Callback with the selected playlist
     */
    public static void showPlaylistSelector(Consumer<PlaylistEntity> onSelect) {
        LibraryService libraryService = LibraryService.getInstance();
        List<PlaylistEntity> playlists = libraryService.getAllPlaylists();

        if (playlists.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("No Playlists");
            alert.setHeaderText(null);
            alert.setContentText("No playlists available. Create one first.");
            ThemeManager.applyDarkTheme(alert);
            alert.showAndWait();
            return;
        }

        ChoiceDialog<PlaylistEntity> dialog = new ChoiceDialog<>(playlists.get(0), playlists);
        dialog.setTitle("Add to Playlist");
        dialog.setHeaderText("Select a playlist");
        dialog.setContentText("Playlist:");
        ThemeManager.applyDarkTheme(dialog);

        dialog.showAndWait().ifPresent(onSelect);
    }

    /**
     * Applies the dark theme stylesheet to a dialog.
     */
    private static void applyDarkTheme(Dialog<?> dialog) {
        ThemeManager.applyDarkTheme(dialog);
    }
}

