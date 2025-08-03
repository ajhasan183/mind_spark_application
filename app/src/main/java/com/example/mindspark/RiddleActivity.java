package com.example.mindspark;

import static androidx.core.content.ContextCompat.startActivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.OptIn;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.MediaItem;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.SimpleExoPlayer;
import androidx.media3.ui.PlayerView;

import com.example.mindspark.Classes.BadgeManager;
import com.example.mindspark.Classes.Riddle;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@OptIn(markerClass = UnstableApi.class)
public class RiddleActivity extends AppCompatActivity {

    private static final String USERS_COLLECTION = "Users";
    private static final String VIDEOS_COLLECTION = "videos";

    private FirebaseFirestore db;
    private SimpleExoPlayer player;
    private PlayerView playerView;
    private RadioGroup optionsGroup;
    private MaterialButton submitButton;
    private ImageButton backButton;
    private TextView riddleName;

    private Riddle riddle;
    private String riddleId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_riddle);

        initViews();
        setupBackNavigation();

        db = FirebaseFirestore.getInstance();
        riddle = getIntent().getParcelableExtra("riddle");

        if (riddle == null) {
            Toast.makeText(this, "No riddle provided", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        fetchRiddleIdAndInitialize(riddle.getTitle());
    }

    private void initViews() {
        playerView = findViewById(R.id.playerView_riddle);
        optionsGroup = findViewById(R.id.optionsRadioGroup);
        submitButton = findViewById(R.id.submit_button_riddle);
        riddleName = findViewById(R.id.riddle_name);
        backButton = findViewById(R.id.backButton);
    }

    private void setupBackNavigation() {
        backButton.setOnClickListener(v -> startActivity(new Intent(this, MainActivity.class)));
    }

    private void fetchRiddleIdAndInitialize(String title) {
        db.collection(VIDEOS_COLLECTION)
                .whereEqualTo("title", title)
                .get()
                .addOnSuccessListener(query -> {
                    for (QueryDocumentSnapshot doc : query) {
                        riddleId = doc.getId();
                        Log.d("RiddleActivity", "Fetched riddleId: " + riddleId);
                        initializeRiddleUI();
                        break;
                    }
                })
                .addOnFailureListener(e -> Log.e("Firestore", "Failed to fetch riddleId", e));
    }

    private void initializeRiddleUI() {
        setupPlayer();
        loadRiddleData();
        setupSubmitLogic();
    }

    private void setupPlayer() {
        player = new SimpleExoPlayer.Builder(this).build();
        playerView.setPlayer(player);

        String videoUrl = riddle.getVideoUrl();
        if (videoUrl == null || videoUrl.isEmpty()) {
            Toast.makeText(this, "No video URL provided", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        MediaItem mediaItem = MediaItem.fromUri(Uri.parse(videoUrl));
        player.setMediaItem(mediaItem);
        player.prepare();
        player.play();
    }

    private void loadRiddleData() {
        riddleName.setText(riddle.getTitle());
        List<String> options = riddle.getOptions();
        if (options.size() >= 4) {
            ((RadioButton) findViewById(R.id.optionA)).setText(options.get(0));
            ((RadioButton) findViewById(R.id.optionB)).setText(options.get(1));
            ((RadioButton) findViewById(R.id.optionC)).setText(options.get(2));
            ((RadioButton) findViewById(R.id.optionD)).setText(options.get(3));
        }
    }

    private void setupSubmitLogic() {
        submitButton.setOnClickListener(v -> {
            int selectedId = optionsGroup.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Toast.makeText(this, "Please choose an answer", Toast.LENGTH_SHORT).show();
                return;
            }

            String selectedAnswer = ((RadioButton) findViewById(selectedId)).getText().toString();
            lockRiddleForUser();

            boolean isCorrect = selectedAnswer.equals(riddle.getAnswer());
            if (isCorrect) {
                updateUserProgress();
                startActivity(new Intent(this, CorrectAnswerActivity.class));
            } else {
                Intent intent = new Intent(this, WrongAnswerActivity.class);
                intent.putExtra("riddleId", riddleId);
                startActivity(intent);
            }

            finish();
        });
    }

    private void lockRiddleForUser() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        db.collection(USERS_COLLECTION).document(userId)
                .update("answeredRiddles", FieldValue.arrayUnion(riddleId))
                .addOnSuccessListener(aVoid -> Log.d("RiddleActivity", "Riddle locked"))
                .addOnFailureListener(e -> Log.e("RiddleActivity", "Failed to lock riddle", e));
    }

    private void updateUserProgress() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        db.collection(USERS_COLLECTION).document(userId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        long badges = doc.contains("badgesEarned") ? doc.getLong("badgesEarned") : 0;
                        long solved = doc.contains("riddlesSolved") ? doc.getLong("riddlesSolved") : 0;
                        List<String> earned = (List<String>) doc.get("unlockedBadges");
                        if (earned == null) earned = new ArrayList<>();

                        String badgeId = riddle.getBadge();

                        if (!earned.contains(badgeId)) {
                            badges += 1;
                            earned.add(badgeId);

                            BadgeManager.unlockBadge(userId, badgeId);
                            BadgeManager.checkCollector(userId);
                            BadgeManager.checkFirstRiddle(userId);
                        }

                        Map<String, Object> updates = new HashMap<>();
                        updates.put("badgesEarned", badges);
                        updates.put("riddlesSolved", solved + 1);
                        updates.put("unlockedBadges", earned);

                        db.collection(USERS_COLLECTION).document(userId).update(updates)
                                .addOnSuccessListener(aVoid -> Log.d("RiddleActivity", "User progress updated"))
                                .addOnFailureListener(e -> Log.e("RiddleActivity", "Update failed", e));
                    }
                })
                .addOnFailureListener(e -> Log.e("RiddleActivity", "Failed to fetch user document", e));
    }


    @Override
    protected void onPause() {
        super.onPause();
        if (player != null) player.pause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (player != null) {
            player.release();
            player = null;
        }
    }
}
