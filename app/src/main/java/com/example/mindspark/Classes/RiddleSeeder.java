package com.example.mindspark.Classes;

import android.content.Context;
import android.util.Log;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RiddleSeeder {

    private static final String TAG = "Seeder";

    private final Context context;
    private final FirestoreVideoUploader uploader;
    private final FirebaseFirestore firestore;

    public RiddleSeeder(Context context) {
        this.context = context;
        this.uploader = new FirestoreVideoUploader(context);
        this.firestore = FirebaseFirestore.getInstance();
    }

    public void seedRiddles() {
        List<Riddle> riddles = getPredefinedRiddles();

        for (Riddle r : riddles) {
            checkAndUploadRiddle(r);
        }
    }

    private void checkAndUploadRiddle(Riddle riddle) {
        firestore.collection("videos")
                .whereEqualTo("title", riddle.getTitle())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        uploader.uploadVideo(
                                riddle.getRiddleId(),
                                riddle.getVideoUrl(),
                                riddle.getTitle(),
                                riddle.getQuestion(),
                                riddle.getOptions(),
                                riddle.getAnswer(),
                                riddle.getDifficulty(),
                                riddle.getBadge(),
                                riddle.getExplanation()
                        );
                    } else {
                        Log.d(TAG, "Riddle already exists: " + riddle.getTitle());
                    }
                })
                .addOnFailureListener(e -> Log.e(TAG, "Error checking riddle existence", e));
    }

    private List<Riddle> getPredefinedRiddles() {
        List<Riddle> list = new ArrayList<>();

        list.add(new Riddle(
                "candle",
                "candle_riddle.mp4",
                "The Candle Riddle",
                "You have 10 candles. Three blow out, two melt. How many are left?",
                Arrays.asList("5", "7", "10", "None"),
                "10",
                "Easy",
                "first_riddle",
                "Even if some candles blow out or melt, they’re still there physically. The riddle asks how many you HAVE, not how many are lit or usable. So the answer is still 10."
        ));//"perception_keeper",

        list.add(new Riddle(
                "jokers",
                "jokers_riddle.mp4",
                "The Joker's Game",
                "In a standard deck of 52 cards plus 2 jokers, how many cards are not numbered?",
                Arrays.asList("4", "12", "16", "6"),
                "16",
                "Medium",
                "brainstormer",
                "Numbered cards are 2–10 in each suit (9 cards × 4 suits = 36). Aces (1), face cards (J, Q, K), and jokers are not considered “numbered”. There are:\n" +
                        "4 Aces\n4 Jacks\n4 Queens\n4 Kings\n2 Jokers\n→ Total = 18. But if Jokers are excluded, answer would be 16."
        ));//"number_logic_master",

        list.add(new Riddle(
                "man in elevator",
                "the_man_in_the_elevator.mp4",
                "The Man in The Elevator",
                "A man lives on the 10th floor. Every day he takes the elevator to the ground floor to go to work. When he returns, he takes the elevator to the 7th floor and walks the rest—unless it's raining. Why?",
                Arrays.asList("He likes walking", "He’s scared of elevators", "He's short", "He’s exercising"),
                "He's short",
                "Hard",
                "puzzle_lover",
                "The man is too short to reach the button for the 10th floor, so he presses 7 and walks the rest. When it rains, he uses his umbrella to press the higher button."
        ));//"short_story_solver",

        list.add(new Riddle(
                "mirror",
                "mirror_riddle.mp4",
                "The Mirror Puzzle",
                "If you look into a mirror and see a clock showing 3:15, what time is it really?",
                Arrays.asList("8:45", "3:15", "9:45", "12:30"),
                "8:45",
                "Hard",
                "reflection_master",
                "When you look into a mirror, the image is reversed horizontally (left becomes right). A clock showing 3:15 in the mirror would actually reflect a clock where:\n" +
                        "\n" +
                        "The minute hand at 3 (15 minutes) becomes 45 minutes (points to 9).\n" +
                        "\n" +
                        "The hour hand at just past 3 becomes just before 9.\n" +
                        "\n" +
                        "So the real time is 8:45."
        ));//"reflection_master",

        list.add(new Riddle(
                "stolen ring",
                "the_stolen_ring.mp4",
                "The Stolen Ring",
                "A woman reports her diamond ring stolen. The police find no sign of forced entry and only the window was broken from the inside. The next day they arrest her. Why?",
                Arrays.asList("Insurance fraud", "No fingerprints", "Window was broken inward", "It was a lie"),
                "Insurance fraud",
                "Medium",
                "gavel_master",
                "If the window is broken from the inside, it couldn’t have been a break-in. That proves the woman staged it for insurance."
        ));//"crime_scene_cracker",

        return list;
    }

}
