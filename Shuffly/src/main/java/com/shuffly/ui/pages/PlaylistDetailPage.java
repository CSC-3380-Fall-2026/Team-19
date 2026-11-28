package com.shuffly.ui.pages;

import com.shuffly.AppState;
import com.shuffly.model.Playlist;
import com.shuffly.model.Track;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import com.shuffly.spotify.SpotifyApiClient;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import com.shuffly.ui.TrackRow;
import javafx.scene.control.ListView;

public class PlaylistDetailPage extends VBox {

    public PlaylistDetailPage(AppState state, Runnable onBack) {
        setSpacing(16);
        setPadding(new Insets(10, 0, 20, 0));
        setFillWidth(true);

        Playlist playlist = state.selectedPlaylist;

        // Back
        Button backBtn = new Button("← Back to Library");
        backBtn.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #b3b3b3;" +
            "-fx-font-size: 13px;" +
            "-fx-cursor: hand;" +
            "-fx-padding: 0 0 8 0;"
        );
        backBtn.setOnAction(e -> {
            if (onBack != null) onBack.run();
        });

        // Header
        String titleText = playlist != null ? playlist.getName() : "Playlist";
        Label title = new Label(titleText);
        title.setTextFill(Color.WHITE);
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setWrapText(true);
        title.setMaxWidth(700);

        int count = playlist != null ? playlist.getTrackCount() : 0;
        Label subtitle = new Label(count + " songs");
        subtitle.setTextFill(Color.web("#b3b3b3"));
        subtitle.setFont(Font.font(14));

        Button playAllBtn = new Button("Play");
        playAllBtn.setStyle(
            "-fx-background-color: #1db954;" +
            "-fx-text-fill: black;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 20px;" +
            "-fx-padding: 10 24;" +
            "-fx-cursor: hand;"
        );
        playAllBtn.setOnAction(e -> {
            if (playlist != null && !playlist.getTracks().isEmpty()) {

                // Exit Station Mode
                state.stationMode = false;
                state.selectedStation = null;
                state.stationPlayer.clear();

                // Load the playlist
                state.queueManager.loadShuffled(
                    playlist.getTracks(),
                    state.selectedMood
                );

                // Start the first song on Spotify
                Track firstTrack = state.queueManager.getCurrent();

                if (firstTrack != null) {
                    state.isPlaying = true;
                    startSpotifyTrack(firstTrack);
                }
            }
        });

        HBox headerRow = new HBox(16);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        headerRow.getChildren().addAll(title, spacer, playAllBtn);

        // Tracks - virtualized list to reduce memory usage
        ListView<Track> trackList = new ListView<>();

        if (playlist != null) {
            trackList.getItems().setAll(playlist.getTracks());
        }

        trackList.setCellFactory(listView -> new javafx.scene.control.ListCell<Track>() {
            @Override
            protected void updateItem(Track track, boolean empty) {
                super.updateItem(track, empty);

                if (empty || track == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    TrackRow row = new TrackRow(
                        state,
                        track,
                        String.valueOf(getIndex() + 1),
                        false,
                        () -> {
                            state.stationMode = false;
                            state.selectedStation = null;
                            state.stationPlayer.clear();

                            state.queueManager.loadPlaylist(
                                java.util.List.of(track),
                                false
                            );

                            state.isPlaying = true;
                            startSpotifyTrack(track);
                        },
                        true
                    );

                    setGraphic(row);
                }
            }
        });

        trackList.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-control-inner-background: #121212;"
        );

        VBox.setVgrow(trackList, Priority.ALWAYS);
        trackList.setPrefHeight(480);

        getChildren().addAll(backBtn, headerRow, subtitle, trackList);
    }
    
    private void startSpotifyTrack(Track track) {

        if (track == null) {
            return;
        }

        new Thread(() -> {
            try {
                SpotifyApiClient api = new SpotifyApiClient();
                String deviceId = api.getActiveDeviceId();

                api.playTracks(
                    java.util.List.of(track.getId()),
                    deviceId
                );

            } catch (Exception ex) {
                ex.printStackTrace();

                Platform.runLater(() -> {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Playback Error");
                    alert.setHeaderText("Couldn't start playback");
                    alert.setContentText(
                        "Make sure Spotify is open and an active device is available."
                    );
                    alert.showAndWait();
                });
            }
        }).start();
    }
}