package com.shuffly.ui;

import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;
import com.shuffly.AppState;
import com.shuffly.model.Track;
import com.shuffly.spotify.SpotifyApiClient;
import com.shuffly.spotify.SpotifyAuth;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.OverrunStyle;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import com.shuffly.shuffle.ShuffleMode;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.geometry.Side;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;

public class PlayerBar extends HBox {

    private final AppState state;
    private final Label songTitleLabel;
    private final Label artistNameLabel;
    private final Button shuffleLabel;
    private final Button playBtn;
    private Slider progressSlider;
    private Label currentTimeLabel;
    private Label totalTimeLabel;
    private javafx.animation.Timeline progressTimeline;
    private boolean isSeeking = false;
    private boolean stationAdvanceInProgress = false;
    private boolean playlistAdvanceInProgress = false;
    private final ImageView albumArt;
    private String currentAlbumArtUrl = "";

    public PlayerBar(AppState state) {
        this.state = state;

        setPrefHeight(90);
        setSpacing(20);
        setAlignment(Pos.CENTER_LEFT);
        setPadding(new Insets(0, 20, 0, 20));
        setStyle("-fx-background-color: #181818; -fx-border-color: #282828; -fx-border-width: 1 0 0 0;");

        // Left: album art + song info
        HBox left = new HBox(15);
        left.setAlignment(Pos.CENTER_LEFT);
        left.setMinWidth(320);
        left.setPrefWidth(320);
        left.setMaxWidth(320);

        albumArt = new ImageView();
        albumArt.setFitWidth(56);
        albumArt.setFitHeight(56);
        albumArt.setPreserveRatio(false);
        albumArt.setSmooth(true);

        StackPane albumArtContainer = new StackPane(albumArt);
        albumArtContainer.setMinSize(56, 56);
        albumArtContainer.setPrefSize(56, 56);
        albumArtContainer.setMaxSize(56, 56);
        albumArtContainer.setStyle(
            "-fx-background-color: #333333; -fx-background-radius: 4px;"
        );
        
        songTitleLabel = new Label("No song playing");
        songTitleLabel.setTextFill(Color.WHITE);
        songTitleLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 14));

        artistNameLabel = new Label("—");
        artistNameLabel.setTextFill(Color.web("#b3b3b3"));
        artistNameLabel.setFont(Font.font(12));

        VBox songInfo = new VBox(3, songTitleLabel, artistNameLabel);
        songInfo.setMinWidth(0);
        songInfo.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(songInfo, Priority.ALWAYS);

        songTitleLabel.setMinWidth(0);
        songTitleLabel.setMaxWidth(Double.MAX_VALUE);
        songTitleLabel.setTextOverrun(OverrunStyle.ELLIPSIS);

        artistNameLabel.setMinWidth(0);
        artistNameLabel.setMaxWidth(Double.MAX_VALUE);
        artistNameLabel.setTextOverrun(OverrunStyle.ELLIPSIS);
        left.getChildren().addAll(albumArtContainer, songInfo);

        // Center: controls + progress
        VBox center = new VBox(8);
        center.setAlignment(Pos.CENTER);
        HBox.setHgrow(center, Priority.ALWAYS);

        Button prevBtn = controlButton("⏮");
        playBtn = playButton();
        Button nextBtn = controlButton("⏭");

        prevBtn.setOnAction(e -> {

            Track track;

            if (state.stationMode) {
                // Go back to the previous station track
                track = state.stationPlayer.getPreviousTrack();
            } else {
                // Normal playlist playback
                track = state.queueManager.previous();
            }

            if (track == null && state.stationMode) {
                return;
            }

            new Thread(() -> {
                try {
                    SpotifyApiClient api = new SpotifyApiClient();
                    String deviceId = api.getActiveDeviceId();

                    if (track != null) {
                        api.playTracks(List.of(track.getId()), deviceId);
                    } else {
                        api.previous(deviceId);
                    }

                    Platform.runLater(this::refresh);

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }).start();
        });
        nextBtn.setOnAction(e -> {

            Track track;

            if (state.stationMode) {
                // Get the next randomized station track
                track = state.stationPlayer.getNextTrack();
            } else {
                // Normal playlist playback
                track = state.queueManager.next();
            }

            // Don't fall back to Spotify's regular queue in Station Mode
            if (track == null && state.stationMode) {
                return;
            }

            new Thread(() -> {
                try {
                    SpotifyApiClient api = new SpotifyApiClient();
                    String deviceId = api.getActiveDeviceId();

                    if (track != null) {
                        api.playTracks(List.of(track.getId()), deviceId);
                    } else {
                        api.next(deviceId);
                    }

                    Platform.runLater(this::refresh);

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }).start();
        });
        playBtn.setOnAction(e -> {
            new Thread(() -> {
                try {
                    SpotifyApiClient api = new SpotifyApiClient();
                    String deviceId = api.getActiveDeviceId();

                    if (state.isPlaying) {
                        // Pause — keep current position
                        api.pause(deviceId);
                        state.isPlaying = false;
                    } else {
                        // Resume from current position (do NOT call playTracks here)
                        api.resume(deviceId);
                        state.isPlaying = true;
                    }

                    Platform.runLater(this::refresh);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }).start();
        });

        HBox controls = new HBox(20, prevBtn, playBtn, nextBtn);
        controls.setAlignment(Pos.CENTER);

        currentTimeLabel = new Label("0:00");
        currentTimeLabel.setTextFill(Color.web("#b3b3b3"));
        currentTimeLabel.setFont(Font.font(11));
        currentTimeLabel.setMinWidth(35);

        progressSlider = new Slider(0, 100, 0);
        progressSlider.setPrefWidth(400);
        progressSlider.setStyle("-fx-control-inner-background: #4d4d4d;");

        totalTimeLabel = new Label("0:00");
        totalTimeLabel.setTextFill(Color.web("#b3b3b3"));
        totalTimeLabel.setFont(Font.font(11));
        totalTimeLabel.setMinWidth(35);

        // User dragging seek bar
        progressSlider.setOnMousePressed(e -> isSeeking = true);
        progressSlider.setOnMouseReleased(e -> {
            isSeeking = false;
            seekToSliderPosition();
        });

        HBox progress = new HBox(10, currentTimeLabel, progressSlider, totalTimeLabel);
        progress.setAlignment(Pos.CENTER);

        center.getChildren().addAll(controls, progress);

        // Right: clickable shuffle pill
        shuffleLabel = new Button("Shuffle: " + state.currentShuffleMode);
        shuffleLabel.setTextFill(state.accentColor);
        shuffleLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 13));
        shuffleLabel.setStyle(
            "-fx-padding: 6 12; " +
            "-fx-background-color: #282828; " +
            "-fx-background-radius: 20; " +
            "-fx-cursor: hand;"
        );

        shuffleLabel.setOnAction(e -> {
            if (!state.stationMode) {
                showShuffleMenu();
            }
        });

        HBox right = new HBox(shuffleLabel);
        right.setAlignment(Pos.CENTER_RIGHT);
        right.setPrefWidth(220);

        getChildren().addAll(left, center, right);
        startProgressUpdates();
    }
    
    private void showShuffleMenu() {
        ContextMenu menu = new ContextMenu();

        for (ShuffleMode mode : ShuffleMode.values()) {
            MenuItem item = new MenuItem(mode.getLabel());

            item.setOnAction(e -> {
                if (mode == ShuffleMode.MOOD_BASED) {
                    showMoodPicker();
                } else {
                    applyShuffleMode(mode);
                }
            });

            menu.getItems().add(item);
        }

        menu.show(shuffleLabel, Side.TOP, 0, 0);
    }

    private void showMoodPicker() {
        List<String> moods = List.of(
            "Happy", "Chill", "Sad", "Energetic",
            "Focus", "Party", "Romantic", "Angry", "Custom mood..."
        );

        ChoiceDialog<String> dialog =
            new ChoiceDialog<>(state.selectedMood, moods);

        dialog.setTitle("Mood-Based Shuffle");
        dialog.setHeaderText("Choose your mood");
        dialog.setContentText("Mood:");

        dialog.showAndWait().ifPresent(mood -> {
            if (mood.equals("Custom mood...")) {
                TextInputDialog customDialog =
                    new TextInputDialog(state.selectedMood);

                customDialog.setTitle("Custom Mood");
                customDialog.setHeaderText("Describe your mood");
                customDialog.setContentText("Mood:");

                customDialog.showAndWait().ifPresent(customMood -> {
                    if (!customMood.isBlank()) {
                        applyMoodShuffle(customMood.trim());
                    }
                });
            } else {
                applyMoodShuffle(mood);
            }
        });
    }

    private void applyMoodShuffle(String mood) {
        state.selectedMood = mood;
        state.currentShuffleMode = "Mood-based (" + mood + ")";
        state.queueManager.setShuffleMode(ShuffleMode.MOOD_BASED);

        reshuffleQueue();
        refresh();
    }

    private void applyShuffleMode(ShuffleMode mode) {
        state.currentShuffleMode = mode.getLabel();
        state.queueManager.setShuffleMode(mode);

        reshuffleQueue();
        refresh();
    }

    private void reshuffleQueue() {
        if (state.selectedPlaylist == null) {
            return;
        }

        if (state.queueManager.getCurrent() != null) {
            state.queueManager.reshuffleUpcoming(
                state.selectedPlaylist.getTracks(),
                state.selectedMood
            );
        } else {
            state.queueManager.loadShuffled(
                state.selectedPlaylist.getTracks(),
                state.selectedMood
            );
        }
    }
    
    private void updateAlbumArt(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) {
            albumArt.setImage(null);
            currentAlbumArtUrl = "";
            return;
        }

        // Avoid reloading the same artwork every time playback is refreshed.
        if (imageUrl.equals(currentAlbumArtUrl)) {
            return;
        }

        currentAlbumArtUrl = imageUrl;
        albumArt.setImage(new Image(imageUrl, 56, 56, false, true, true));
    }

    public void refresh() {

        Track current;

        if (state.stationMode) {
            current = state.stationPlayer.getCurrentTrack();
        } else {
            current = state.queueManager.getCurrent();
        }

        if (current != null) {
            songTitleLabel.setText(current.getName());
            artistNameLabel.setText(current.getArtist());
            updateAlbumArt(current.getAlbumArtUrl());
        } else {
            songTitleLabel.setText("No song playing");
            artistNameLabel.setText("—");
            updateAlbumArt(null);
        }

        playBtn.setText(state.isPlaying ? "⏸" : "▶");

        if (state.stationMode && state.selectedStation != null) {
            shuffleLabel.setText("Station: " + state.selectedStation.getName());
        } else {
            shuffleLabel.setText("Shuffle: " + state.currentShuffleMode);
        }

        shuffleLabel.setTextFill(state.accentColor);
    }

    private Button playButton() {
        Button btn = new Button("▶");
        String style =
            "-fx-background-color: white; -fx-text-fill: black; -fx-font-size: 18px; " +
            "-fx-cursor: hand; -fx-background-radius: 50%; " +
            "-fx-min-width: 48px; -fx-min-height: 48px; -fx-max-width: 48px; -fx-max-height: 48px; " +
            "-fx-focus-color: transparent; -fx-faint-focus-color: transparent;";
        btn.setStyle(style);
        return btn;
    }

    private Button controlButton(String text) {
        Button btn = new Button(text);
        btn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: #b3b3b3; -fx-font-size: 16px; " +
            "-fx-cursor: hand; -fx-padding: 8; -fx-focus-color: transparent; -fx-faint-focus-color: transparent;"
        );
        btn.setOnMouseEntered(e -> btn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 16px; " +
            "-fx-cursor: hand; -fx-padding: 8; -fx-focus-color: transparent; -fx-faint-focus-color: transparent;"
        ));
        btn.setOnMouseExited(e -> btn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: #b3b3b3; -fx-font-size: 16px; " +
            "-fx-cursor: hand; -fx-padding: 8; -fx-focus-color: transparent; -fx-faint-focus-color: transparent;"
        ));
        return btn;
    }
    
    private String formatTime(long ms) {
        long totalSec = ms / 1000;
        long min = totalSec / 60;
        long sec = totalSec % 60;
        return String.format("%d:%02d", min, sec);
    }

    private void seekToSliderPosition() {
        if (!SpotifyAuth.isLoggedIn()) return;

        new Thread(() -> {
            try {
                SpotifyApiClient api = new SpotifyApiClient();
                JSONObject playing = api.getCurrentlyPlaying();
                if (playing == null) return;

                JSONObject item = playing.optJSONObject("item");
                if (item == null) return;

                long duration = item.optLong("duration_ms", 0);
                long position = (long) (progressSlider.getValue() / 100.0 * duration);

                String deviceId = api.getActiveDeviceId();
                api.seek(position, deviceId);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }).start();
    }

    public void startProgressUpdates() {
        if (progressTimeline != null) {
            progressTimeline.stop();
        }

        progressTimeline = new javafx.animation.Timeline(
            new javafx.animation.KeyFrame(
                javafx.util.Duration.seconds(1),
                e -> pollPlaybackState()
            )
        );
        progressTimeline.setCycleCount(javafx.animation.Animation.INDEFINITE);
        progressTimeline.play();
    }
    
    private void advanceStation() {

        if (!state.stationMode || stationAdvanceInProgress) {
            return;
        }

        stationAdvanceInProgress = true;

        Track nextTrack = state.stationPlayer.getNextTrack();

        if (nextTrack == null) {
            stationAdvanceInProgress = false;
            return;
        }

        new Thread(() -> {
            try {
                SpotifyApiClient api = new SpotifyApiClient();
                String deviceId = api.getActiveDeviceId();

                api.playTracks(
                    List.of(nextTrack.getId()),
                    deviceId
                );

                Platform.runLater(() -> {
                    state.isPlaying = true;
                    stationAdvanceInProgress = false;
                    refresh();
                });

            } catch (Exception ex) {
                ex.printStackTrace();

                Platform.runLater(() -> {
                    stationAdvanceInProgress = false;
                });
            }
        }).start();
    }
    
    private void advancePlaylist() {

        if (state.stationMode || playlistAdvanceInProgress) {
            return;
        }

        playlistAdvanceInProgress = true;

        Track nextTrack = state.queueManager.next();

        if (nextTrack == null) {
            playlistAdvanceInProgress = false;
            state.isPlaying = false;
            Platform.runLater(this::refresh);
            return;
        }

        new Thread(() -> {
            try {
                SpotifyApiClient api = new SpotifyApiClient();
                String deviceId = api.getActiveDeviceId();

                api.playTracks(
                    List.of(nextTrack.getId()),
                    deviceId
                );

                Platform.runLater(() -> {
                    state.isPlaying = true;
                    playlistAdvanceInProgress = false;
                    refresh();
                });

            } catch (Exception ex) {
                ex.printStackTrace();

                Platform.runLater(() -> {
                    playlistAdvanceInProgress = false;
                });
            }
        }).start();
    }

    private void pollPlaybackState() {
        if (!SpotifyAuth.isLoggedIn() || isSeeking) return;

        new Thread(() -> {
            try {
                SpotifyApiClient api = new SpotifyApiClient();
                JSONObject playing = api.getCurrentlyPlaying();

                Platform.runLater(() -> {
                    if (playing == null) {
                        currentTimeLabel.setText("0:00");
                        totalTimeLabel.setText("0:00");
                        progressSlider.setValue(0);
                        return;
                    }

                    boolean isPlayingNow = playing.optBoolean("is_playing", false);
                    long progressMs = playing.optLong("progress_ms", 0);

                    JSONObject item = playing.optJSONObject("item");
                    if (item != null) {
                    	String trackId = item.optString("id", "");

                    	if (!state.stationMode && !trackId.isBlank()) {
                    	    Track spotifyTrack = state.findTrackById(trackId);

                    	    if (spotifyTrack == null) {
                    	        String spotifyName = item.optString("name", "Unknown");
                    	        String spotifyArtist = "Unknown";
                    	        String albumArtUrl = "";

                    	        JSONArray artists = item.optJSONArray("artists");
                    	        if (artists != null && artists.length() > 0) {
                    	            spotifyArtist = artists.getJSONObject(0)
                    	                .optString("name", "Unknown");
                    	        }

                    	        JSONObject album = item.optJSONObject("album");
                    	        if (album != null) {
                    	            JSONArray images = album.optJSONArray("images");
                    	            if (images != null && images.length() > 0) {
                    	                albumArtUrl = images.getJSONObject(0)
                    	                    .optString("url", "");
                    	            }
                    	        }

                    	        spotifyTrack = new Track(
                    	            trackId,
                    	            spotifyName,
                    	            spotifyArtist,
                    	            albumArtUrl,
                    	            (int) item.optLong("duration_ms", 0)
                    	        );
                    	    }

                    	    state.queueManager.setCurrent(spotifyTrack);
                    	}
                        long durationMs = item.optLong("duration_ms", 1);
                        String name = item.optString("name", "Unknown");
                        // Automatically advance when a song is nearly finished.
                        if (isPlayingNow
                                && durationMs > 0
                                && progressMs >= durationMs - 1500) {

                            if (state.stationMode && !stationAdvanceInProgress) {
                                advanceStation();
                            } else if (!state.stationMode && !playlistAdvanceInProgress) {
                                advancePlaylist();
                            }
                        }
                        String artist = "Unknown";
                        JSONArray artists = item.optJSONArray("artists");
                        if (artists != null && artists.length() > 0) {
                            artist = artists.getJSONObject(0).optString("name", artist);
                        }

                        songTitleLabel.setText(name);
                        artistNameLabel.setText(artist);
                        Track currentTrack = state.stationMode
                                ? state.stationPlayer.getCurrentTrack()
                                : state.queueManager.getCurrent();

                        if (currentTrack != null) {
                            updateAlbumArt(currentTrack.getAlbumArtUrl());
                        }
                        currentTimeLabel.setText(formatTime(progressMs));
                        totalTimeLabel.setText(formatTime(durationMs));
                        progressSlider.setValue(100.0 * progressMs / durationMs);

                        state.isPlaying = isPlayingNow;
                        playBtn.setText(isPlayingNow ? "⏸" : "▶");
                    }
                });
            } catch (Exception ex) {
                // avoid spamming console every second
            }
        }).start();
    }
}