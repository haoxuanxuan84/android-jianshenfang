package com.example.jianshenfang_client.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.example.jianshenfang_client.R;
import com.example.jianshenfang_client.api.RetrofitClient;
import com.example.jianshenfang_client.model.ApiResult;
import com.example.jianshenfang_client.model.LoginResponse;
import com.example.jianshenfang_client.utils.GalleryPicker;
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

public class RegisterActivity extends AppCompatActivity {

    private CircleImageView ivAvatar;
    private TextView tvAvatarHint;
    private EditText etUsername, etPassword, etConfirmPassword, etPhone, etEmail;
    private RadioGroup rgGender;
    private TextView btnRegister, tvGoLogin;
    private Uri avatarUri;

    private final ActivityResultLauncher<Intent> pickImage = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        avatarUri = uri;
                        Glide.with(this).load(uri).into(ivAvatar);
                        tvAvatarHint.setText("已选择头像");
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        ivAvatar = findViewById(R.id.iv_avatar);
        tvAvatarHint = findViewById(R.id.tv_avatar_hint);
        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        etPhone = findViewById(R.id.et_phone);
        etEmail = findViewById(R.id.et_email);
        rgGender = findViewById(R.id.rg_gender);
        btnRegister = findViewById(R.id.btn_register);
        tvGoLogin = findViewById(R.id.tv_go_login);

        View.OnClickListener openGallery = v -> pickImage.launch(GalleryPicker.createIntent());
        ivAvatar.setOnClickListener(openGallery);
        tvAvatarHint.setOnClickListener(openGallery);
        btnRegister.setOnClickListener(v -> register());
        tvGoLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void register() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "用户名和密码不能为空", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "两次密码不一致", Toast.LENGTH_SHORT).show();
            return;
        }

        int gender = rgGender.getCheckedRadioButtonId() == R.id.rb_male ? 1 : 2;

        MultipartBody.Part avatarPart = null;
        if (avatarUri != null) {
            try {
                File file = uriToFile(avatarUri);
                RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);
                avatarPart = MultipartBody.Part.createFormData("avatar", file.getName(), requestFile);
            } catch (Exception e) {
                Toast.makeText(this, "头像处理失败", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        RequestBody usernameBody = RequestBody.create(MediaType.parse("text/plain"), username);
        RequestBody passwordBody = RequestBody.create(MediaType.parse("text/plain"), password);
        RequestBody phoneBody = RequestBody.create(MediaType.parse("text/plain"), phone);
        RequestBody emailBody = RequestBody.create(MediaType.parse("text/plain"), email);
        RequestBody genderBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(gender));

        RetrofitClient.getApiService().register(usernameBody, passwordBody, phoneBody, emailBody, genderBody, avatarPart)
                .enqueue(new Callback<ApiResult<LoginResponse>>() {
            @Override
            public void onResponse(Call<ApiResult<LoginResponse>> call, Response<ApiResult<LoginResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getCode() == 200) {
                    Toast.makeText(RegisterActivity.this, "注册成功，请登录", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                    finish();
                } else {
                    String msg = response.body() != null ? response.body().getMessage() : "注册失败";
                    Toast.makeText(RegisterActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResult<LoginResponse>> call, Throwable t) {
                Toast.makeText(RegisterActivity.this, "网络错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private File uriToFile(Uri uri) throws Exception {
        InputStream inputStream = getContentResolver().openInputStream(uri);
        if (inputStream == null) {
            throw new IllegalStateException("无法读取图片");
        }
        File file = new File(getCacheDir(), "avatar_temp.jpg");
        FileOutputStream outputStream = new FileOutputStream(file);
        byte[] buffer = new byte[4096];
        int len;
        while ((len = inputStream.read(buffer)) > 0) {
            outputStream.write(buffer, 0, len);
        }
        outputStream.close();
        inputStream.close();
        if (file.length() == 0) {
            throw new IllegalStateException("图片内容为空");
        }
        return file;
    }
}
