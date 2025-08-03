package com.example.mindspark.Classes;

import android.content.Context;
import android.util.Log;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class BadgeSeeder {

    private final FirebaseFirestore db;

    public BadgeSeeder(Context context) {
        db = FirebaseFirestore.getInstance();
    }

    public void seedBadges() {
        addBadge("brainstormer", "Brainstormer", "Solved The Joker's Game","milestone");
        addBadge("collector", "Collector", "Earned 5 other badges.", "milestone");
        addBadge("profile_pro", "Profile Pro", "Completed their profile (name + avatar).", "milestone");
        addBadge("puzzle_lover", "Puzzle Lover", "Solve The Man in The Elevator", "milestone");

        addBadge("gavel_master", "Gavel Master", "Solve The Stolen Ring", "milestone");
        addBadge("first_riddle", "First Riddle Solved", "Solve The Candle Riddle", "milestone");
        addBadge("streak_5", "5-Day Streak", "Login for 5 days in a row",  "milestone");
        addBadge("streak_30", "30-Day Streak", "Login for 30 days in a row",  "milestone");
        addBadge("riddle_10", "10 Riddles Solved", "Solve 10 riddles", "milestone");
        addBadge("reflection_master", "Reflection Master", "Solve the mirror riddle", "milestone");
    }

    private void addBadge(String id, String name, String description, String type) {
        String unlockedImageName = "badge_" + id;
        String lockedImageName = "badge_" + id + "_locked";
        addBadge(id, name, description, lockedImageName, unlockedImageName, type, null);
    }

    private void addBadge(String id, String name, String description, String lockedImageName, String unlockedImageName, String type, String riddleId) {
        db.collection("Badges").document(id).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Log.d("BadgeSeeder", "Badge already exists: " + id);
                        return;
                    }

                    Map<String, Object> badge = new HashMap<>();
                    badge.put("id", id);
                    badge.put("name", name);
                    badge.put("description", description);
                    badge.put("lockedImageName", lockedImageName);
                    badge.put("unlockedImageName", unlockedImageName);
                    badge.put("type", type);
                    if (riddleId != null) badge.put("riddleId", riddleId);

                    db.collection("Badges")
                            .document(id)
                            .set(badge)
                            .addOnSuccessListener(aVoid -> Log.d("BadgeSeeder", "Badge added: " + id))
                            .addOnFailureListener(e -> Log.e("BadgeSeeder", "Failed to add badge: " + id, e));
                })
                .addOnFailureListener(e -> Log.e("BadgeSeeder", "Error checking badge: " + id, e));
    }


}