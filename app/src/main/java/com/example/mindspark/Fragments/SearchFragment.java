package com.example.mindspark.Fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mindspark.Adapters.RiddleItemAdapter;
import com.example.mindspark.Classes.Riddle;
import com.example.mindspark.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class SearchFragment extends Fragment {

    private SearchView searchView;
    private RecyclerView searchRecyclerView;
    private RiddleItemAdapter adapter;
    private List<Riddle> searchResults = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_search, container, false);

        // Setup views
        searchView = view.findViewById(R.id.searchView1);
        searchRecyclerView = view.findViewById(R.id.searchRecyclerView);
        searchRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new RiddleItemAdapter(getContext(), searchResults);
        searchRecyclerView.setAdapter(adapter);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                performSearch(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                performSearch(newText);
                return true;
            }
        });

        return view;
    }

    private void performSearch(String query) {
        if (!isAdded() || TextUtils.isEmpty(query)) return;

        FirebaseFirestore.getInstance().collection("videos")
                .get()
                .addOnSuccessListener(snapshot -> {
                    searchResults.clear();
                    for (var doc : snapshot) {
                        Riddle riddle = doc.toObject(Riddle.class);
                        if (riddle.getTitle() != null &&
                                riddle.getTitle().toLowerCase().contains(query.toLowerCase())) {
                            searchResults.add(riddle);
                        }
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    if (isAdded()) {
                        Toast.makeText(getContext(), "Search failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

}
