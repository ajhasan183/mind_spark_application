package com.example.mindspark.Classes;

import android.util.Log;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.*;
import java.util.concurrent.TimeUnit;

public class BadgeManager {

    private static final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private static final String TAG = "BadgeManager";

    public static void unlockBadge(String userId, String badgeId) {
        DocumentReference userRef = db.collection("Users").document(userId);

        userRef.get().addOnSuccessListener(doc -> {
            if (!doc.exists()) return;

            List<String> unlocked = (List<String>) doc.get("unlockedBadges");
            if (unlocked == null) unlocked = new ArrayList<>();

            if (!unlocked.contains(badgeId)) {
                unlocked.add(badgeId);
                Map<String, Object> update = new HashMap<>();
                update.put("unlockedBadges", unlocked);
                userRef.update(update)
                        .addOnSuccessListener(aVoid -> Log.d(TAG, "Unlocked badge: " + badgeId))
                        .addOnFailureListener(e -> Log.e(TAG, "Failed to unlock badge: " + badgeId, e));
            }
        });
    }

    public static void checkProfileCompletion(String userId) {
        DocumentReference userRef = db.collection("Users").document(userId);
        userRef.get().addOnSuccessListener(doc -> {
            if (!doc.exists()) return;

            String name = doc.getString("FullName");
            String avatar = doc.getString("avatar");

            if (name != null && !name.isEmpty() && avatar != null && !avatar.isEmpty()) {
                unlockBadge(userId, "profile_pro");
            }
        });
    }

    public static void checkFirstRiddle(String userId) {
        db.collection("Users").document(userId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        List<String> answered = (List<String>) doc.get("answeredRiddles");
                        if (answered != null && answered.size() == 1) {
                            unlockBadge(userId, "first_riddle");
                        }
                    }
                })
                .addOnFailureListener(e -> Log.e(TAG, "Failed to check first riddle", e));
    }


    public static void checkCollector(String userId) {
        db.collection("Users").document(userId)
                .get()
                .addOnSuccessListener(doc -> {
                    List<String> unlocked = (List<String>) doc.get("unlockedBadges");
                    if (unlocked != null && unlocked.size() >= 5) {
                        unlockBadge(userId, "collector");
                    }
                });
    }

    public static void updateLoginStreak(String userId) {
        DocumentReference userRef = db.collection("Users").document(userId);

        userRef.get().addOnSuccessListener(doc -> {
            if (!doc.exists()) return;

            Timestamp lastLogin = doc.getTimestamp("lastLogin");
            long streak = doc.getLong("loginStreak") != null ? doc.getLong("loginStreak") : 0;
            Date now = new Date();

            long diff = lastLogin != null
                    ? TimeUnit.DAYS.convert(now.getTime() - lastLogin.toDate().getTime(), TimeUnit.MILLISECONDS)
                    : -1;

            if (diff == 1) streak++;
            else if (diff > 1 || diff < 0) streak = 1;

            Map<String, Object> updates = new HashMap<>();
            updates.put("lastLogin", new Timestamp(now));
            updates.put("loginStreak", streak);
            userRef.update(updates);

            if (streak == 5) unlockBadge(userId, "streak_5");
            if (streak == 30) unlockBadge(userId, "streak_30");
        });
    }
}

