package com.example.mindspark.Fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mindspark.Adapters.RiddleItemAdapter;
import com.example.mindspark.Classes.Riddle;
import com.example.mindspark.R;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    List<Riddle> riddles;
    RiddleItemAdapter adapter;
    RecyclerView videoRecyclerView;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        riddles = new ArrayList<>();
        videoRecyclerView = view.findViewById(R.id.videoRecyclerView);
        videoRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        fetchRiddles();

        return view;
    }

    private void fetchRiddles() {
        FirebaseFirestore.getInstance().collection("videos")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Riddle riddle = doc.toObject(Riddle.class);
                        riddles.add(riddle);
                    }
                    adapter = new RiddleItemAdapter(getContext(), riddles);
                    videoRecyclerView.setAdapter(adapter);
                })
                .addOnFailureListener(e -> Log.e("Firestore", "Failed to fetch riddles", e));
    }

    @Override
    public void onPause() {
        super.onPause();
        if (adapter != null) {
            adapter.releaseAllPlayers();
        }
    }
}
