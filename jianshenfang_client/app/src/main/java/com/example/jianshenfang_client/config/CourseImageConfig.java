package com.example.jianshenfang_client.config;

import java.util.HashMap;
import java.util.Map;


public final class CourseImageConfig {

    private CourseImageConfig() {
    }

    public static final Map<Long, String> IMAGE_URLS = new HashMap<>();

    static {

    }

    public static String resolveCoverImage(long courseId, String coverImageFromApi) {
        if (coverImageFromApi != null && !coverImageFromApi.isEmpty()) {
            return coverImageFromApi;
        }
        return IMAGE_URLS.get(courseId);
    }
}
