package com.example.jianshenfang_client.activity;

import android.net.Uri;
import android.os.Bundle;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.example.jianshenfang_client.R;
import com.example.jianshenfang_client.api.RetrofitClient;
import com.example.jianshenfang_client.model.ApiResult;
import com.example.jianshenfang_client.model.User;
import com.example.jianshenfang_client.utils.TokenManager;
import de.hdodenhof.circleimageview.CircleImageView;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class ProfileActivity extends AppCompatActivity {

    private CircleImageView ivAvatar;
    private android.widget.EditText etPhone, etEmail;
    private RadioGroup rgGender;

    private Uri avatarUri;

    private final ActivityResultLauncher<String> pickImage = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    avatarUri = uri;
                    Glide.with(this).load(uri).into(ivAvatar);
                    uploadAvatar(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        findViewById(R.id.tv_back).setOnClickListener(v -> finish());

        ivAvatar = findViewById(R.id.iv_avatar);
        etPhone = findViewById(R.id.et_phone);
        etEmail = findViewById(R.id.et_email);
        rgGender = findViewById(R.id.rg_gender);

        ivAvatar.setOnClickListener(v -> pickImage.launch("image/*"));
        findViewById(R.id.btn_save).setOnClickListener(v -> saveProfile());

        loadUserInfo();
    }

    private void loadUserInfo() {
        RetrofitClient.getApiService().getUserInfo().enqueue(new Callback<ApiResult<User>>() {
            @Override
            public void onResponse(Call<ApiResult<User>> call, Response<ApiResult<User>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getCode() == 200) {
                    User u = response.body().getData();
                    etPhone.setText(u.getPhone() != null ? u.getPhone() : "");
                    etEmail.setText(u.getEmail() != null ? u.getEmail() : "");
                    if (u.getGender() != null && u.getGender() == 2) {
                        rgGender.check(R.id.rb_female);
                    } else {
                        rgGender.check(R.id.rb_male);
                    }
                    String avatar = u.getAvatar();
                    if (avatar != null && !avatar.isEmpty()) {
                        Glide.with(ProfileActivity.this)
                                .load(RetrofitClient.getBaseUrl() + avatar)
                                .placeholder(R.drawable.button_white)
                                .into(ivAvatar);
                    }
                }
            }
            @Override
            public void onFailure(Call<ApiResult<User>> call, Throwable t) {}
        });
    }

    private void saveProfile() {
        User user = new User();
        user.setPhone(etPhone.getText().toString().trim());
        user.setEmail(etEmail.getText().toString().trim());
        user.setGender(rgGender.getCheckedRadioButtonId() == R.id.rb_male ? 1 : 2);

        RetrofitClient.getApiService().updateUser(user).enqueue(new Callback<ApiResult<User>>() {
            @Override
            public void onResponse(Call<ApiResult<User>> call, Response<ApiResult<User>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getCode() == 200) {
                    Toast.makeText(ProfileActivity.this, "保存成功", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<ApiResult<User>> call, Throwable t) {
                Toast.makeText(ProfileActivity.this, "保存失败", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void uploadAvatar(Uri uri) {
        try {
            File file = uriToFile(uri);
            RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);
            MultipartBody.Part part = MultipartBody.Part.createFormData("avatar", file.getName(), requestFile);
            RetrofitClient.getApiService().updateAvatar(part).enqueue(new Callback<ApiResult<String>>() {
                @Override
                public void onResponse(Call<ApiResult<String>> call, Response<ApiResult<String>> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().getCode() == 200) {
                        TokenManager.getInstance(ProfileActivity.this).saveLoginInfo(
                                TokenManager.getInstance(ProfileActivity.this).getToken(),
                                TokenManager.getInstance(ProfileActivity.this).getUserId(),
                                TokenManager.getInstance(ProfileActivity.this).getUsername(),
                                response.body().getData()
                        );
                        Toast.makeText(ProfileActivity.this, "头像已更新", Toast.LENGTH_SHORT).show();
                    }
                }
                @Override
                public void onFailure(Call<ApiResult<String>> call, Throwable t) {}
            });
        } catch (Exception e) {
            Toast.makeText(this, "上传失败", Toast.LENGTH_SHORT).show();
        }
    }

    private File uriToFile(Uri uri) throws Exception {
        InputStream is = getContentResolver().openInputStream(uri);
        File file = new File(getCacheDir(), "avatar_upload.jpg");
        FileOutputStream os = new FileOutputStream(file);
        byte[] buf = new byte[4096];
        int len;
        while ((len = is.read(buf)) > 0) os.write(buf, 0, len);
        os.close();
        is.close();
        return file;
    }
}
