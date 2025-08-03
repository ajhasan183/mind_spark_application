package com.example.mindspark.Adapters;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;

import com.example.mindspark.R;

public class AvatarGridAdapter extends BaseAdapter {
    private Context context;
    private String[] avatarNames;

    public AvatarGridAdapter(Context context, String[] avatarNames) {
        this.context = context;
        this.avatarNames = avatarNames;
    }

    @Override
    public int getCount() {
            return avatarNames.length;
    }

    @Override
    public Object getItem(int position) {
        return avatarNames[position];
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ImageView imageView;
        if (convertView == null) {
            imageView = new ImageView(context);
            int size = (int) context.getResources().getDimension(R.dimen.avatar_grid_size);
            imageView.setLayoutParams(new GridView.LayoutParams(size, size));
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        } else {
            imageView = (ImageView) convertView;
        }

        int resId = context.getResources().getIdentifier(avatarNames[position], "drawable", context.getPackageName());
        imageView.setImageResource(resId);
        return imageView;
    }
}
