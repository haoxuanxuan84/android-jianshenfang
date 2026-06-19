package com.example.jianshenfang_client.utils;

import android.content.Context;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.example.jianshenfang_client.R;
import com.example.jianshenfang_client.api.RetrofitClient;

public final class ImageLoader {

    private ImageLoader() {
    }

    public static void load(Context context, String imageUrl, ImageView imageView) {
        if (imageUrl == null || imageUrl.isEmpty()) {
            imageView.setImageResource(R.drawable.card_bg);
            return;
        }
        String url = isAbsoluteUrl(imageUrl) ? imageUrl : RetrofitClient.getBaseUrl() + imageUrl;
        Glide.with(context)
                .load(url)
                .placeholder(R.drawable.card_bg)
                .centerCrop()
                .into(imageView);
    }

    private static boolean isAbsoluteUrl(String url) {
        return url.startsWith("http://") || url.startsWith("https://");
    }
}
