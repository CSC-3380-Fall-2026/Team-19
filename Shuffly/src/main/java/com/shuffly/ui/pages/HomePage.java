package com.shuffly.ui.pages;

import com.shuffly.AppState;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import com.shuffly.spotify.*;
import java.util.function.Consumer;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import com.shuffly.model.Playlist;
import com.shuffly.model.Station;
import javafx.scene.control.ScrollPane;
import com.shuffly.ui.ShufflyArtwork;

public class HomePage extends VBox {

    private final AppState state;
    private final Consumer<String> onNavigate;

    public HomePage(AppState state, Consumer<String> onNavigate) {
        this.state = state;
        this.onNavigate = onNavigate;

        setSpacing(25);
        setPadding(new Insets(10, 0, 20, 0));

        Label welcome = new Label("Welcome to Shuffly");
        welcome.setTextFill(Color.WHITE);
        welcome.setFont(Font.font("System", FontWeight.BOLD, 28));

        Label subtitle = new Label("Connect your Spotify account to start using smarter shuffle modes; Requires Spotify Premium");
        subtitle.setTextFill(Color.web("#b3b3b3"));
        subtitle.setFont(Font.font(15));
        subtitle.setPadding(new Insets(0, 0, 10, 0));

        VBox connectionCard = new VBox(18);
        connectionCard.setPadding(new Insets(28));
        connectionCard.setStyle("-fx-background-color: #181818; -fx-background-radius: 12px;");
        connectionCard.setMaxWidth(480);

        Label statusLabel = new Label();
        statusLabel.setFont(Font.font(15));
        
        Label connectionMessage = new Label();
        connectionMessage.setTextFill(Color.web("#ff6b6b"));
        connectionMessage.setFont(Font.font(13));
        connectionMessage.setWrapText(true);
        connectionMessage.setVisible(false);
        connectionMessage.setManaged(false);

        Button connectBtn = new Button();
        connectBtn.setFont(Font.font("System", FontWeight.SEMI_BOLD, 14));
        connectBtn.setCursor(javafx.scene.Cursor.HAND);

        state.spotifyConnected = SpotifyAuth.isLoggedIn();

        if (state.spotifyConnected) {
            try {
                state.spotifyUserName = TokenStorage.loadUsername();
            } catch (Exception e) {
                System.err.println("Could not load Spotify username:");
                e.printStackTrace();
            }

            if (state.spotifyUserName == null
                    || state.spotifyUserName.isBlank()) {
                state.spotifyUserName = "Spotify User";
            }
        }

        updateConnectionUI(statusLabel, connectBtn);

        connectBtn.setOnAction(e -> {
            if (!state.spotifyConnected) {
            	connectBtn.setDisable(true);
            	connectBtn.setText("Connecting...");
            	connectionMessage.setVisible(false);
            	connectionMessage.setManaged(false);
                // Run on a background thread so the UI doesn't freeze
                new Thread(() -> {
                    try {
                        String token = SpotifyAuth.login();
                        if (token != null) {
                            SpotifyApiClient api = new SpotifyApiClient();
                            String name = api.getCurrentUserName();
                            if (name != null) {
                                TokenStorage.saveUsername(name);
                            }
                            
                            //Load real playlists + liked songs
                            state.spotifyService.loadUserLibrary(state);

                            javafx.application.Platform.runLater(() -> {
                                state.spotifyConnected = true;
                                state.spotifyUserName = name != null ? name : "Spotify User";
                                connectBtn.setDisable(false);
                                updateConnectionUI(statusLabel, connectBtn);
                            });
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();

                        javafx.application.Platform.runLater(() -> {
                        	connectBtn.setDisable(false);
                        	connectBtn.setText("Connect to Spotify");
                            connectionMessage.setText(
                                "Unable to connect to Spotify. Please try again."
                            );
                            connectionMessage.setManaged(true);
                            connectionMessage.setVisible(true);
                        });
                    }
                }).start();
            } else {
                SpotifyAuth.logout();
                state.spotifyConnected = false;
                state.spotifyUserName = null;
                state.playlists.clear();
                state.likedSongs.clear();
                updateConnectionUI(statusLabel, connectBtn);
            }
        });

        connectionCard.getChildren().addAll(statusLabel, connectionMessage, connectBtn);
        Label quickAccessTitle = new Label("Explore Shuffly");
        quickAccessTitle.setTextFill(Color.WHITE);
        quickAccessTitle.setFont(Font.font("System", FontWeight.BOLD, 22));

        HBox firstRow = new HBox(16);
        firstRow.getChildren().addAll(
            createQuickAccessCard(
                "Mood Shuffle",
                "Find music that matches your mood.",
                "Shuffle Mode",
                "#263C32"
            ),
            createQuickAccessCard(
                "Stations",
                "Explore personalized radio from your library.",
                "Library",
                "#332746"
            )
        );

        HBox secondRow = new HBox(16);
        secondRow.getChildren().addAll(
            createQuickAccessCard(
                "Your Library",
                "Explore your playlists and liked songs.",
                "Library",
                "#263448"
            ),
            createQuickAccessCard(
                "Search Music",
                "Find tracks across Spotify.",
                "Search",
                "#443323"
            )
        );

        getChildren().addAll(
        	    welcome,
        	    subtitle,
        	    connectionCard,
        	    quickAccessTitle,
        	    firstRow,
        	    secondRow,
        	    createRecentlyPlayedItemsSection()
        	);
    }
    

	private VBox createQuickAccessCard(
	        String title,
	        String description,
	        String destination,
	        String backgroundColor) {
	
	    VBox card = new VBox(12);
	    card.setPadding(new Insets(22));
	    card.setPrefHeight(125);
	    card.setMaxWidth(Double.MAX_VALUE);
	
	    card.setStyle(
	        "-fx-background-color: " + backgroundColor + ";" +
	        "-fx-background-radius: 12px;" +
	        "-fx-cursor: hand;"
	    );
	
	    Label titleLabel = new Label(title);
	    titleLabel.setTextFill(Color.WHITE);
	    titleLabel.setFont(Font.font("System", FontWeight.BOLD, 19));
	
	    Label descriptionLabel = new Label(description);
	    descriptionLabel.setTextFill(Color.web("#b3b3b3"));
	    descriptionLabel.setFont(Font.font(13));
	    descriptionLabel.setWrapText(true);
	
	    card.getChildren().addAll(titleLabel, descriptionLabel);
	
	    card.setOnMouseClicked(e -> onNavigate.accept(destination));
	
	    card.setOnMouseEntered(e ->
	        card.setStyle(
	            "-fx-background-color: derive(" + backgroundColor + ", 15%);" +
	            "-fx-background-radius: 12px;" +
	            "-fx-cursor: hand;"
	        )
	    );
	
	    card.setOnMouseExited(e ->
	        card.setStyle(
	            "-fx-background-color: " + backgroundColor + ";" +
	            "-fx-background-radius: 12px;" +
	            "-fx-cursor: hand;"
	        )
	    );
	
	    HBox.setHgrow(card, Priority.ALWAYS);
	
	    return card;
	}

	private VBox createRecentlyPlayedItemsSection() {
	    VBox section = new VBox(12);

	    Label title = new Label("Recently Played");
	    title.setTextFill(Color.WHITE);
	    title.setFont(Font.font("System", FontWeight.BOLD, 22));

	    HBox cards = new HBox(16);

	    if (state.recentlyPlayedItems.isEmpty()) {
	        Label empty = new Label(
	            "Your recently opened playlists and stations will appear here."
	        );
	        empty.setTextFill(Color.web("#b3b3b3"));
	        cards.getChildren().add(empty);
	    } else {
	        for (Object item : state.recentlyPlayedItems) {
	            VBox card = new VBox(8);
	            card.setPrefWidth(150);
	            card.setPrefHeight(175);
	            card.setMinHeight(175);
	            card.setMaxHeight(175);
	            card.setMinWidth(150);
	            card.setPadding(new Insets(10));
	            card.setStyle(
	                "-fx-background-color: #181818;" +
	                "-fx-background-radius: 10px;" +
	                "-fx-cursor: hand;"
	            );

	            String name;
	            String imageUrl;
	            Node customCover = null;

	            if (item instanceof Playlist playlist) {
	                name = playlist.getName();
	                imageUrl = playlist.getImageUrl();

	                if ("liked".equals(playlist.getId())) {
	                    customCover = ShufflyArtwork.createLikedSongsCover(130);
	                }

	                card.setOnMouseClicked(e -> {
	                    state.selectedPlaylist = playlist;
	                    state.addRecentlyPlayedPlaylist(playlist);
	                    onNavigate.accept("PlaylistDetail");
	                });

	            } else if (item instanceof Station station) {
	                name = station.getName();
	                imageUrl = station.getImageUrl();

	                customCover = ShufflyArtwork.createStationCover(130);

	                card.setOnMouseClicked(e -> {
	                    state.selectedStation = station;
	                    state.addRecentlyPlayedStation(station);
	                    onNavigate.accept("StationDetail");
	                });

	            } else {
	                continue;
	            }

	            if (customCover != null) {
	                card.getChildren().add(customCover);

	            } else if (imageUrl != null && !imageUrl.isBlank()) {
	                try {
	                    ImageView cover = new ImageView(
	                        new Image(imageUrl, true)
	                    );
	                    cover.setFitWidth(130);
	                    cover.setFitHeight(130);
	                    cover.setPreserveRatio(false);

	                    card.getChildren().add(cover);
	                } catch (Exception ex) {
	                    System.err.println("Could not load recent item artwork.");
	                }
	            }

	            Label nameLabel = new Label(name);
	            nameLabel.setTextFill(Color.WHITE);
	            nameLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 14));
	            nameLabel.setWrapText(true);
	            nameLabel.setMaxWidth(130);

	            card.getChildren().add(nameLabel);
	            cards.getChildren().add(card);
	        }
	    }

	    ScrollPane scroll = new ScrollPane(cards);
	    scroll.setFitToHeight(true);
	    scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
	    scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
	    scroll.setPrefHeight(195);
	    scroll.setStyle(
	        "-fx-background-color: transparent;" +
	        "-fx-background: transparent;"
	    );

	    section.getChildren().addAll(title, scroll);
	    return section;
	}

    private void updateConnectionUI(Label statusLabel, Button connectBtn) {
        if (state.spotifyConnected) {
            statusLabel.setText("Connected as " + state.spotifyUserName);
            statusLabel.setTextFill(Color.web("#1db954"));

            connectBtn.setText("Disconnect");
            connectBtn.setStyle(
                "-fx-background-color: #282828; -fx-text-fill: white; " +
                "-fx-background-radius: 20px; -fx-padding: 12 28; -fx-cursor: hand;"
            );
        } else {
            statusLabel.setText("Not connected to Spotify");
            statusLabel.setTextFill(Color.web("#b3b3b3"));

            connectBtn.setText("Connect to Spotify");
            connectBtn.setStyle(
                "-fx-background-color: #1db954; -fx-text-fill: black; " +
                "-fx-background-radius: 20px; -fx-padding: 12 28; -fx-cursor: hand;"
            );
        }
    }
}