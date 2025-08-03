package com.example.mindspark;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.airbnb.lottie.LottieAnimationView;
import com.bumptech.glide.Glide;
import com.example.mindspark.Classes.BadgeSeeder;
import com.example.mindspark.Classes.RiddleSeeder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.messaging.FirebaseMessaging;

public class SplashScreen extends AppCompatActivity {

    Handler handler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash_screen);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        RiddleSeeder seeder = new RiddleSeeder(this);
        seeder.seedRiddles();

        BadgeSeeder seeder2 = new BadgeSeeder(this);
        seeder2.seedBadges();

        VideoView videoView = findViewById(R.id.logo_gif);
        Uri uri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.mindsparklogo);
        videoView.setVideoURI(uri);
        videoView.setOnPreparedListener(mp -> {
            mp.setLooping(false);
            videoView.start();
        });

        handler = new Handler();
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser != null) {
            currentUser.reload().addOnCompleteListener(task -> {
                if (task.isSuccessful() && FirebaseAuth.getInstance().getCurrentUser() != null) {
                    handler.postDelayed(() -> {
                        startActivity(new Intent(SplashScreen.this, MainActivity.class));
                        finish();
                    }, 3000);
                } else {
                    FirebaseAuth.getInstance().signOut();
                    handler.postDelayed(() -> {
                        startActivity(new Intent(SplashScreen.this, LoginActivity.class));
                        finish();
                    }, 3000);
                }
            });
        } else {
            handler.postDelayed(() -> {
                startActivity(new Intent(SplashScreen.this, LoginActivity.class));
                finish();
            }, 8000);
        }
    }



}