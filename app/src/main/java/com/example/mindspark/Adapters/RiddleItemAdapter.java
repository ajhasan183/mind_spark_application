package com.example.mindspark.Adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mindspark.Classes.Riddle;

import com.example.mindspark.R;
import com.example.mindspark.RiddleActivity;

import java.util.List;

public class RiddleItemAdapter extends RecyclerView.Adapter<RiddleItemAdapter.RiddleViewHolder> {
    private Context context;
    private List<Riddle> riddles;
    private final List<ExoPlayer> playerList = new java.util.ArrayList<>();

    public RiddleItemAdapter(Context context, List<Riddle> riddles) {
        this.context = context;
        this.riddles = riddles;
    }

    @NonNull
    @Override
    public RiddleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.riddle_item, parent, false);
        return new RiddleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RiddleViewHolder holder, int position) {
        Riddle riddle = riddles.get(position);
        holder.title.setText(riddle.getTitle());
        holder.difficulty.setText(riddle.getDifficulty());

        ExoPlayer player = new ExoPlayer.Builder(context).build();
        playerList.add(player);
        holder.player = player;
        holder.playerView.setPlayer(player);

        String videoUrl = riddle.getVideoUrl();
        if (videoUrl != null && !videoUrl.isEmpty()) {
            Uri uri = Uri.parse(videoUrl);
            player.setMediaItem(MediaItem.fromUri(uri));
            player.prepare();
            player.setPlayWhenReady(false);
        } else {
            Log.w("RiddleAdapter", "videoUrl is null or empty for riddle: " + riddle.getTitle());
            holder.playerView.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, RiddleActivity.class);
            intent.putExtra("riddle", riddle);
            context.startActivity(intent);
        });
    }

    @Override
    public void onViewRecycled(@NonNull RiddleViewHolder holder) {
        super.onViewRecycled(holder);
        holder.releasePlayer();
    }


    @Override
    public int getItemCount() {
        return riddles.size();
    }

    public void releaseAllPlayers() {
        for (ExoPlayer player : playerList) {
            if (player != null) {
                player.release();
            }
        }
        playerList.clear();
    }

    public static class RiddleViewHolder extends RecyclerView.ViewHolder {
        TextView title, difficulty;
        PlayerView playerView;
        ExoPlayer player;

        public RiddleViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.titleText);
            difficulty = itemView.findViewById(R.id.difficultyText);
            playerView = itemView.findViewById(R.id.playerView);
        }

        public void releasePlayer() {
            if (player != null) {
                player.release();
                player = null;
            }
        }
    }
}
