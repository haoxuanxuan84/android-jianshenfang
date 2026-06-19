package com.example.jianshenfang_client.api;

import com.example.jianshenfang_client.model.*;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    // Auth
    @POST("api/auth/login")
    Call<ApiResult<LoginResponse>> login(@Body Map<String, String> body);

    @Multipart
    @POST("api/auth/register")
    Call<ApiResult<LoginResponse>> register(
            @Part("username") RequestBody username,
            @Part("password") RequestBody password,
            @Part("phone") RequestBody phone,
            @Part("email") RequestBody email,
            @Part("gender") RequestBody gender,
            @Part MultipartBody.Part avatar
    );

    // User
    @GET("api/user/info")
    Call<ApiResult<User>> getUserInfo();

    @PUT("api/user/update")
    Call<ApiResult<User>> updateUser(@Body User user);

    @Multipart
    @PUT("api/user/avatar")
    Call<ApiResult<String>> updateAvatar(@Part MultipartBody.Part avatar);

    // Course
    @GET("api/course/list")
    Call<ApiResult<List<Course>>> getCourseList(@Query("keyword") String keyword);

    @GET("api/course/{id}")
    Call<ApiResult<Course>> getCourseDetail(@Path("id") long id);

    // Schedule
    @GET("api/schedule/list")
    Call<ApiResult<List<ScheduleVO>>> getScheduleList(@Query("date") String date);

    @GET("api/schedule/{id}")
    Call<ApiResult<ScheduleVO>> getScheduleDetail(@Path("id") long id);

    // Reservation
    @POST("api/reservation/create")
    Call<ApiResult<ReservationVO>> createReservation(@Query("scheduleId") long scheduleId);

    @GET("api/reservation/my")
    Call<ApiResult<List<ReservationVO>>> getMyReservations(@Query("status") int status);

    @PUT("api/reservation/{id}/cancel")
    Call<ApiResult<String>> cancelReservation(@Path("id") long id);

    @PUT("api/reservation/{id}/checkin")
    Call<ApiResult<String>> checkinReservation(@Path("id") long id);

    // Announcement
    @GET("api/announcement/list")
    Call<ApiResult<List<Announcement>>> getAnnouncementList();

    @GET("api/announcement/{id}")
    Call<ApiResult<Announcement>> getAnnouncementDetail(@Path("id") long id);
}
