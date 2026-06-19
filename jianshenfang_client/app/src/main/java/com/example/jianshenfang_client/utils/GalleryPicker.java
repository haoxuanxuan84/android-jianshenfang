package com.example.jianshenfang_client.utils;

import android.content.Intent;
import android.provider.MediaStore;

public final class GalleryPicker {

    private GalleryPicker() {
    }

    public static Intent createIntent() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        return intent;
    }
}
