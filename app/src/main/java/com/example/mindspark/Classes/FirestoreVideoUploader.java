package com.example.mindspark.Classes;

import android.content.Context;
import android.util.Log;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirestoreVideoUploader {

    private FirebaseStorage storage;
    private FirebaseFirestore firestore;
    private Context context;

    public FirestoreVideoUploader(Context context) {
        this.context = context;
        storage = FirebaseStorage.getInstance();
        firestore = FirebaseFirestore.getInstance();
    }

    public void uploadVideo(final String riddleId,final String assetFileName, final String title, final String question,
                            final List<String> options, final String answer,
                            final String difficulty, final String badge,
                            final String explanation) {
        try {
            InputStream stream = context.getAssets().open(assetFileName);
            StorageReference storageRef = storage.getReference().child("videos/" + assetFileName);

            UploadTask uploadTask = storageRef.putStream(stream);
            uploadTask.addOnSuccessListener(taskSnapshot ->
                    storageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                        String videoUrl = uri.toString();
                        Map<String, Object> videoData = new HashMap<>();
                        videoData.put("title", title);
                        videoData.put("description", "A brain teaser challenge.");
                        videoData.put("question", question);
                        videoData.put("options", options);
                        videoData.put("answer", answer);
                        videoData.put("videoUrl", videoUrl);
                        videoData.put("difficulty", difficulty);
                        videoData.put("badge", badge);
                        videoData.put("explanation", explanation);
                        videoData.put("timestamp", System.currentTimeMillis());

                        firestore.collection("videos")
                                .document(riddleId)
                                .set(videoData)
                                .addOnSuccessListener(aVoid -> Log.d("Uploader", "Uploaded riddle: " + riddleId))
                                .addOnFailureListener(e -> Log.e("Uploader", "Failed to upload riddle: " + riddleId, e));


                    }).addOnFailureListener(e -> Log.e("Uploader", "Failed to get URL", e))
            ).addOnFailureListener(e -> Log.e("Uploader", "Upload failed", e));

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}

