package com.example.mindspark.Classes;

import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class UserManager {

    private static List<String> unlockedBadges = new ArrayList<>();

    public interface BadgeLoadCallback {
        void onBadgesLoaded(List<String> badgeIds);
    }

    public static void fetchUnlockedBadges(final BadgeLoadCallback callback) {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        FirebaseFirestore.getInstance()
                .collection("Users")
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    unlockedBadges.clear();
                    List<String> list = (List<String>) documentSnapshot.get("unlockedBadges");

                    if (list != null) {
                        unlockedBadges.addAll(list);
                    }

                    callback.onBadgesLoaded(unlockedBadges);
                })
                .addOnFailureListener(e -> {
                    Log.e("UserManager", "Failed to load unlocked badges", e);
                    callback.onBadgesLoaded(new ArrayList<>());
                });
    }

    public static List<String> getCachedUnlockedBadges() {
        return unlockedBadges;
    }
}

