package com.example.mindspark.Fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.mindspark.Adapters.AvatarGridAdapter;
import com.example.mindspark.Adapters.BadgePreviewAdapter;
import com.example.mindspark.Classes.Badge;
import com.example.mindspark.Classes.BadgeManager;
import com.example.mindspark.Classes.UserManager;
import com.example.mindspark.LoginActivity;
import com.example.mindspark.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;

import java.util.ArrayList;
import java.util.List;

public class ProfileFragment extends Fragment {

    private ImageView avatarImageView;
    private TextView nameTextView, badgesCountTextView, riddlesSolvedTextView, changeAvatarButton;
    private Button signOutButton;
    private ImageButton editNameButton;
    private RecyclerView badgePreviewRecyclerView;
    private FirebaseUser currentUser;
    private FirebaseFirestore db;
    private ActivityResultLauncher<Intent> galleryLauncher;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        db = FirebaseFirestore.getInstance();

        avatarImageView = view.findViewById(R.id.avatarImageView);
        nameTextView = view.findViewById(R.id.profileName);
        badgesCountTextView = view.findViewById(R.id.badgeCountText);
        riddlesSolvedTextView = view.findViewById(R.id.riddleSolvedText);
        changeAvatarButton = view.findViewById(R.id.changeAvatarButton);
        signOutButton = view.findViewById(R.id.signOutButton);
        editNameButton = view.findViewById(R.id.editNameButton);
        badgePreviewRecyclerView = view.findViewById(R.id.badgePreviewRecyclerView);

        badgePreviewRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        changeAvatarButton.setPaintFlags(changeAvatarButton.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        UserManager.fetchUnlockedBadges(badgeIds -> loadAllBadges());

        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == getActivity().RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        uploadImageToFirebase(imageUri);
                    }
                });

        loadUserData();
        setupListeners();

        return view;
    }

    private void loadAllBadges() {
        db.collection("Badges")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Badge> allBadges = new ArrayList<>();

                    for (DocumentSnapshot doc : querySnapshot) {
                        String name = doc.getString("name");
                        String description = doc.getString("description");
                        String lockedImg = doc.getString("lockedImageName");
                        String unlockedImg = doc.getString("unlockedImageName");
                        String id = doc.getString("id");

                        boolean isUnlocked = UserManager.getCachedUnlockedBadges().contains(id);
                        if (isUnlocked) {
                            allBadges.add(new Badge(id,name, isUnlocked, description, lockedImg, unlockedImg));
                            continue;
                        }
                   }

                    BadgePreviewAdapter adapter = new BadgePreviewAdapter(getContext(), allBadges);
                    badgePreviewRecyclerView.setAdapter(adapter);
                });
    }

    private void setupListeners() {
        signOutButton.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(getContext(), LoginActivity.class));
            requireActivity().finish();
        });

        editNameButton.setOnClickListener(v -> showEditNameDialog());

        changeAvatarButton.setOnClickListener(v -> showAvatarPickerDialog());
    }

    private void showEditNameDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Edit Name");

        final EditText input = new EditText(requireContext());
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setText(nameTextView.getText().toString());

        builder.setView(input);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newName = input.getText().toString().trim();
            if (!newName.isEmpty()) {
                updateUserName(newName);
            } else {
                Toast.makeText(requireContext(), "Name cannot be empty", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void updateUserName(String newName) {
        if (currentUser == null) return;
        db.collection("Users").document(currentUser.getUid())
                .update("FullName", newName)
                .addOnSuccessListener(aVoid -> {
                    nameTextView.setText(newName);
                    BadgeManager.checkProfileCompletion(currentUser.getUid());
                    Toast.makeText(requireContext(), "Name updated successfully", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> Toast.makeText(requireContext(), "Failed to update name", Toast.LENGTH_SHORT).show());
    }

    private void loadUserData() {
        if (currentUser == null) return;

        db.collection("Users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        String name = document.getString("FullName");
                        String avatar = document.getString("avatar");
                        List<String> badges = (List<String>) document.get("unlockedBadges");
                        Long riddlesSolved = document.getLong("riddlesSolved");

                        nameTextView.setText(name != null ? name : "User");

                        int badgeCount = (badges != null) ? badges.size() : 0;
                        badgesCountTextView.setText("No. of Badges: " + badgeCount);

                        int riddleCount = (riddlesSolved != null) ? riddlesSolved.intValue() : 0;
                        riddlesSolvedTextView.setText("Riddles Solved: " + riddleCount);

                        if (avatar != null) {
                            loadAvatarIntoImageView(avatar);
                        }
                    }
                });
    }

    private void showAvatarPickerDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Choose Avatar")
                .setItems(new CharSequence[]{"Upload from Gallery", "Choose Predefined Avatar"}, (dialog, which) -> {
                    if (which == 0) {
                        openGalleryForImage();
                    } else if (which == 1) {
                        showPredefinedAvatarsDialog();
                    }
                })
                .show();
    }

    private void showPredefinedAvatarsDialog() {
        String[] avatars = {"avatar_1", "avatar_2", "avatar_3", "avatar_4", "avatar_5", "avatar6", "avatar7", "avatar_8", "avatar_9", "avatar10"};

        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_avatar_grid, null);
        GridView gridView = dialogView.findViewById(R.id.avatarGridView);
        AvatarGridAdapter adapter = new AvatarGridAdapter(getContext(), avatars);
        gridView.setAdapter(adapter);

        AlertDialog dialog = new AlertDialog.Builder(getContext())
                .setTitle("Choose Avatar")
                .setView(dialogView)
                .create();

        gridView.setOnItemClickListener((parent, view, position, id) -> {
            String selectedAvatar = avatars[position];
            savePredefinedAvatarToFirestore(selectedAvatar);
            dialog.dismiss();
        });

        dialog.show();
    }

    private void savePredefinedAvatarToFirestore(String avatarName) {
        if (currentUser == null) return;

        db.collection("Users")
                .document(currentUser.getUid())
                .update("avatar", avatarName)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Avatar updated!", Toast.LENGTH_SHORT).show();
                    loadAvatarIntoImageView(avatarName);
                    BadgeManager.checkProfileCompletion(currentUser.getUid());
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to update avatar.", Toast.LENGTH_SHORT).show());
    }

    private void loadAvatarIntoImageView(String avatarValue) {
        if (avatarValue.startsWith("http")) {
            Glide.with(this)
                    .load(avatarValue)
                    .circleCrop()
                    .into(avatarImageView);
        } else {
            int avatarResId = getResources().getIdentifier(avatarValue, "drawable", getContext().getPackageName());
            if (avatarResId != 0) {
                Glide.with(this)
                        .load(avatarResId)
                        .circleCrop()
                        .into(avatarImageView);
            }
        }
    }


    private void openGalleryForImage() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        galleryLauncher.launch(intent);
    }

    private void uploadImageToFirebase(Uri imageUri) {
        if (imageUri == null || currentUser == null) return;

        String userId = currentUser.getUid();
        String fileName = "avatars/" + userId + "_avatar.jpg";

        FirebaseStorage.getInstance().getReference(fileName)
                .putFile(imageUri)
                .addOnSuccessListener(taskSnapshot ->
                        taskSnapshot.getStorage().getDownloadUrl().addOnSuccessListener(uri -> {
                            String downloadUrl = uri.toString();

                            FirebaseFirestore.getInstance()
                                    .collection("Users")
                                    .document(userId)
                                    .update("avatar", downloadUrl)
                                    .addOnSuccessListener(aVoid -> {
                                        Toast.makeText(getContext(), "Avatar uploaded successfully", Toast.LENGTH_SHORT).show();
                                        loadAvatarIntoImageView(downloadUrl);
                                        BadgeManager.checkProfileCompletion(currentUser.getUid());
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(getContext(), "Failed to save avatar URL", Toast.LENGTH_SHORT).show();
                                        Log.e("AvatarUpload", "Firestore update failed", e);
                                    });
                        })
                )
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Failed to upload avatar", Toast.LENGTH_SHORT).show();
                    Log.e("AvatarUpload", "Storage upload failed", e);
                });
    }

}
