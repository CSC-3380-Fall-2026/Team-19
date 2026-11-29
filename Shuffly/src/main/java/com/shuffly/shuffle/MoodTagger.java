
package com.shuffly.shuffle;

import com.shuffly.model.Track;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MoodTagger {

    public static final int VERSION = 4;
    
    private static final Map<String, List<String>> ARTIST_GENRES =
            new HashMap<>();

    private static final Map<String, List<String>> GENRE_MOODS =
            new HashMap<>();

    private static final Map<String, List<String>> MOOD_KEYWORDS =
            new HashMap<>();

    static {
        addMood("happy",
                "happy", "smile", "sunshine", "joy", "beautiful",
                "wonderful", "bright", "paradise", "celebrate",
                "summer", "bliss", "freedom", "fun", "good time",
                "good life", "cheerful", "laughter", "golden",
                "best day", "feel good", "lovely", "hope", "brighter", "good times", "good days", "better days");

        addMood("chill",
                "relax", "calm", "peace", "dream", "sleep",
                "quiet", "rain", "moonlight", "breeze",
                "floating", "ambient", "mellow", "slow",
                "easy", "sunset", "waves", "soft", "gentle",
                "night", "midnight", "acoustic", "lofi", "lounge", "shadows", "nightcall", "after dark", "night drive", "city lights");

        addMood("sad",
                "heartbreak", "tears", "lonely", "goodbye",
                "broken", "miss you", "without you", "grief",
                "empty", "regret", "lost", "farewell",
                "hurt", "cry", "crying", "blue", "pain",
                "never again", "last time", "alone", "sorry", "scars", "gone", "fading", "disappear", "fall apart");

        addMood("energetic",
                "fire", "power", "fight", "run", "alive",
                "strong", "energy", "rise", "wild",
                "rush", "adrenaline", "intense", "unstoppable",
                "runaway", "fast", "burn", "explosion",
                "rock", "hard", "thunder", "champion", "battle", "rip and tear", "killer", "warrior", "breakthrough");

        addMood("focus",
                "instrumental", "concentration", "study",
                "piano", "ambient", "meditation", "deep work",
                "minimal", "classical", "background",
                "strings", "orchestra", "soundtrack",
                "study music", "reading", "focus", "solo piano", "instrumental version", "piano solo", "study session");

        addMood("party",
                "party", "dance", "club", "tonight",
                "celebration", "disco", "remix", "celebrate",
                "turn up", "dancefloor", "dj", "beat",
                "hands up", "let's go", "get down",
                "floor", "weekend", "afterparty", "rave", "anthem", "hands up", "dance all night", "get the party started");

        addMood("romantic",
                "love", "baby", "kiss", "forever",
                "romance", "lover", "darling", "heart",
                "sweetheart", "together", "crush",
                "beautiful girl", "beautiful boy", "hold me",
                "falling for you", "my love", "wedding",
                "valentine", "soulmate", "my heart", "in love", "fall in love", "your eyes");

        addMood("angry",
                "rage", "angry", "hate", "war",
                "destroy", "revenge", "betrayed", "fury",
                "violence", "fight", "furious", "mad",
                "enemy", "monster", "scream", "vengeance",
                "riot", "chaos", "hell", "no mercy", "payback", "fight back", "betrayal");
    }
    static {
        // Artist genre profiles from the Shuffly library.
        addArtist("Avenged Sevenfold", "metal", "hard rock");
        addArtist("blink-182", "pop punk");
        addArtist("Bullet For My Valentine", "metalcore");
        addArtist("NF", "hip hop", "emo rap");
        addArtist("Paramore", "pop punk", "alternative rock");
        addArtist("Eminem", "hip hop");
        addArtist("Five Finger Death Punch", "metal", "hard rock");
        addArtist("mgk", "pop punk", "hip hop");
        addArtist("Fall Out Boy", "pop punk", "pop rock");
        addArtist("Tonight Alive", "pop punk");
        addArtist("The Midnight", "synthwave", "electronic");
        addArtist("Good Charlotte", "pop punk");
        addArtist("Sum 41", "punk rock", "pop punk");
        addArtist("Maroon 5", "pop", "funk pop");
        addArtist("Flyleaf", "alternative metal");
        addArtist("Rihanna", "pop", "rnb", "dance pop");
        addArtist("The Weeknd", "rnb", "synth pop");
        addArtist("Green Day", "punk rock");
        addArtist("Simple Plan", "pop punk");
        addArtist("Breaking Benjamin", "alternative metal", "post grunge");
        addArtist("Taylor Swift", "pop", "country pop");
        addArtist("Killswitch Engage", "metalcore");
        addArtist("Pitbull", "hip hop", "dance pop");
        addArtist("Deftones", "alternative metal", "shoegaze");
        addArtist("Jimmy Eat World", "emo rock", "alternative rock");
        addArtist("The Used", "emo rock", "post hardcore");
        addArtist("BOYS LIKE GIRLS", "pop rock");
        addArtist("P!nk", "pop rock");
        addArtist("5 Seconds of Summer", "pop rock", "pop punk");
        addArtist("Kesha", "dance pop");
        addArtist("Three Days Grace", "post grunge", "alternative metal");
        addArtist("Evanescence", "alternative metal", "gothic rock");
        addArtist("Yellowcard", "pop punk");
        addArtist("Marshmello", "edm", "future bass");
        addArtist("Lady Gaga", "dance pop");
        addArtist("Linkin Park", "nu metal", "rap rock");
        addArtist("Juice WRLD", "emo rap", "hip hop");
        addArtist("My Chemical Romance", "emo rock", "post hardcore");
        addArtist("Foo Fighters", "alternative rock", "hard rock");
        addArtist("Bowling For Soup", "pop punk");

        // Genre-to-mood tendencies.
        addGenreMoods("metal", "energetic", "angry");
        addGenreMoods("metalcore", "energetic", "angry");
        addGenreMoods("alternative metal", "energetic", "angry");
        addGenreMoods("hard rock", "energetic");
        addGenreMoods("post grunge", "energetic", "sad");
        addGenreMoods("punk rock", "energetic");
        addGenreMoods("pop punk", "energetic", "happy");
        addGenreMoods("emo rock", "sad", "energetic");
        addGenreMoods("post hardcore", "energetic", "sad");
        addGenreMoods("nu metal", "energetic", "angry");
        addGenreMoods("rap rock", "energetic");

        addGenreMoods("hip hop", "energetic");
        addGenreMoods("emo rap", "sad");
        addGenreMoods("rnb", "romantic", "chill");

        addGenreMoods("pop", "happy");
        addGenreMoods("pop rock", "happy", "energetic");
        addGenreMoods("dance pop", "party");
        addGenreMoods("funk pop", "happy", "party");
        addGenreMoods("country pop", "happy", "romantic");

        addGenreMoods("electronic", "chill", "party");
        addGenreMoods("synthwave", "chill", "focus");
        addGenreMoods("synth pop", "chill", "party");
        addGenreMoods("edm", "party", "energetic");
        addGenreMoods("future bass", "party", "chill");

        addGenreMoods("alternative rock", "energetic");
        addGenreMoods("shoegaze", "chill");
        addGenreMoods("gothic rock", "sad");
    }

    private static void addMood(String mood, String... keywords) {
        MOOD_KEYWORDS.put(mood, List.of(keywords));
    }
    
    private static void addArtist(String artist, String... genres) {
        ARTIST_GENRES.put(
                normalize(artist),
                List.of(genres)
        );
    }

    private static void addGenreMoods(String genre, String... moods) {
        GENRE_MOODS.put(
                normalize(genre),
                List.of(moods)
        );
    }

    public static void assignTags(Track track) {

        if (track == null
                || track.areMoodTagsCustomized()
                || !track.getMoodTags().isEmpty()) {
            return;
        }

        analyzeTrack(track);
    }

    public static void recalculateTags(Track track) {

        if (track == null || track.areMoodTagsCustomized()) {
            return;
        }

        analyzeTrack(track);
    }
    
    private static void analyzeTrack(Track track) {
        Map<String, Integer> scores = new HashMap<>();

        String normalizedTitle = normalize(track.getName());
        String normalizedArtist = normalize(track.getArtist());

        // Score mood keywords found in the song title and artist.
        for (Map.Entry<String, List<String>> entry : MOOD_KEYWORDS.entrySet()) {
            String mood = entry.getKey();

            for (String keyword : entry.getValue()) {
                String normalizedKeyword = normalize(keyword);

                if (containsPhrase(normalizedTitle, normalizedKeyword)) {
                    scores.merge(mood, 2, Integer::sum);
                }

                if (containsPhrase(normalizedArtist, normalizedKeyword)) {
                    scores.merge(mood, 1, Integer::sum);
                }
            }
        }

        // Use the artist's known genres as additional mood signals.
        for (Map.Entry<String, List<String>> entry : ARTIST_GENRES.entrySet()) {

            if (containsPhrase(normalizedArtist, entry.getKey())) {

                for (String genre : entry.getValue()) {

                    List<String> genreMoods = GENRE_MOODS.get(genre);

                    if (genreMoods != null) {
                        for (String mood : genreMoods) {
                            scores.merge(mood, 1, Integer::sum);
                        }
                    }
                }
            }
        }

        // Assign each qualifying mood only once.
        for (Map.Entry<String, Integer> entry : scores.entrySet()) {
            if (entry.getValue() >= 2
                    && !track.getMoodTags().contains(entry.getKey())) {
                track.getMoodTags().add(entry.getKey());
            }
        }
    }
    
    private static boolean containsPhrase(String text, String phrase) {
        String normalizedPhrase = normalize(phrase);

        return (" " + text + " ").contains(
                " " + normalizedPhrase + " "
        );
    }

    private static String normalize(String text) {
        if (text == null) {
            return "";
        }

        return text.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", " ")
                .trim()
                .replaceAll("\\s+", " ");
    }
}
