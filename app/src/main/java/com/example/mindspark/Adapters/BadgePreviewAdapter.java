package com.example.mindspark.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mindspark.Classes.Badge;
import com.example.mindspark.R;

import java.util.List;

public class BadgePreviewAdapter extends RecyclerView.Adapter<BadgePreviewAdapter.BadgeViewHolder> {

    private Context context;
    private List<Badge> unlockedBadges;

    public BadgePreviewAdapter(Context context, List<Badge> unlockedBadges) {
        this.context = context;
        this.unlockedBadges = unlockedBadges;
    }

    @NonNull
    @Override
    public BadgeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_badge_preview, parent, false);
        return new BadgeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BadgeViewHolder holder, int position) {
        Badge badge = unlockedBadges.get(position);
        int resId = context.getResources().getIdentifier(
                badge.getUnlockedImageName(), "drawable", context.getPackageName());
        holder.imageView.setImageResource(resId);
    }

    @Override
    public int getItemCount() {
        return unlockedBadges.size();
    }

    static class BadgeViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        public BadgeViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.badgeImageView);
        }
    }
}

