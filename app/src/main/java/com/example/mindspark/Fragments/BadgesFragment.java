package com.example.mindspark.Fragments;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.mindspark.Adapters.BadgeAdapter;
import com.example.mindspark.Classes.Badge;
import com.example.mindspark.Classes.UserManager;
import com.example.mindspark.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BadgesFragment extends Fragment {

    private RecyclerView recyclerView;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private BadgeAdapter adapter;
    private List<Badge> badgeList = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_badges, container, false);
        recyclerView = view.findViewById(R.id.badgeRecyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        loadBadges();

        return view;
    }

    private void loadBadges() {
        String uid = auth.getCurrentUser().getUid();

        db.collection("Users").document(uid)
                .get()
                .addOnSuccessListener(userDoc -> {
                    List<String> unlocked = (List<String>) userDoc.get("unlockedBadges");
                    if (unlocked == null) unlocked = new ArrayList<>();

                    Set<String> unlockedSet = new HashSet<>(unlocked);

                    db.collection("Badges")
                            .get()
                            .addOnSuccessListener(badgeDocs -> {
                                badgeList.clear();
                                for (DocumentSnapshot doc : badgeDocs.getDocuments()) {
                                    Badge badge = new Badge();
                                    badge.setId(doc.getString("id"));
                                    badge.setName(doc.getString("name"));
                                    badge.setDescription(doc.getString("description"));
                                    badge.setLockedImageName(doc.getString("lockedImageName"));
                                    badge.setUnlockedImageName(doc.getString("unlockedImageName"));
                                    badge.setUnlocked(unlockedSet.contains(badge.getId()));
                                    badgeList.add(badge);
                                }

                                adapter = new BadgeAdapter(getContext(), badgeList);
                                recyclerView.setAdapter(adapter);
                            })
                            .addOnFailureListener(e -> Log.e("BadgesFragment", "Failed to load badges", e));
                })
                .addOnFailureListener(e -> Log.e("BadgesFragment", "Failed to load user", e));
    }
}
