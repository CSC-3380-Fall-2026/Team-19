package com.shuffly.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class ShufflyArtwork {

    public static StackPane createLikedSongsCover(double size) {
        return createCover(
            size,
            "#AA66FF",
            "#1DB954",
            "♥",
            null
        );
    }

    public static StackPane createStationCover(double size) {
        return createCover(
            size,
            "#25213D",
            "#A78BFA",
            "◉",
            null
        );
    }

    private static StackPane createCover(
            double size,
            String background,
            String accent,
            String symbol,
            String subtitle) {

        StackPane cover = new StackPane();
        cover.setPrefSize(size, size);
        cover.setMinSize(size, size);
        cover.setMaxSize(size, size);
        cover.setAlignment(Pos.CENTER);

        cover.setStyle(
            "-fx-background-color: " + background + ";" +
            "-fx-background-radius: 6px;"
        );

        Label symbolLabel = new Label(symbol);
        symbolLabel.setTextFill(Color.web(accent));
        symbolLabel.setFont(
            Font.font("System", FontWeight.BOLD, size * 0.42)
        );

        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.setTextFill(Color.WHITE);
        subtitleLabel.setFont(
            Font.font("System", FontWeight.BOLD, size * 0.075)
        );

        StackPane.setAlignment(symbolLabel, Pos.CENTER);
        StackPane.setAlignment(subtitleLabel, Pos.BOTTOM_CENTER);
        subtitleLabel.setTranslateY(-size * 0.12);

        cover.getChildren().addAll(symbolLabel, subtitleLabel);

        return cover;
    }
}