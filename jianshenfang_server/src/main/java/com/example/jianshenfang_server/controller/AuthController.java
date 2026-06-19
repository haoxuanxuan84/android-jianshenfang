package com.example.jianshenfang_server.controller;

import cn.hutool.core.util.StrUtil;
import com.example.jianshenfang_server.common.JwtUtils;
import com.example.jianshenfang_server.common.Result;
import com.example.jianshenfang_server.dto.LoginRequest;
import com.example.jianshenfang_server.dto.LoginResponse;
import com.example.jianshenfang_server.entity.User;
import com.example.jianshenfang_server.service.FileUploadService;
import com.example.jianshenfang_server.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtUtils jwtUtils;
    private final FileUploadService fileUploadService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthController(UserService userService, JwtUtils jwtUtils, FileUploadService fileUploadService) {
        this.userService = userService;
        this.jwtUtils = jwtUtils;
        this.fileUploadService = fileUploadService;
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        User user = userService.getByUsername(request.getUsername());
        if (user == null) {
            return Result.error(400, "用户名或密码错误");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return Result.error(400, "用户名或密码错误");
        }
        String token = jwtUtils.generateToken(user.getId(), user.getUsername());
        return Result.success(new LoginResponse(token, user.getId(), user.getUsername(), user.getAvatar()));
    }

    @PostMapping("/register")
    public Result<?> register(@RequestParam("username") String username,
                              @RequestParam("password") String password,
                              @RequestParam(value = "phone", required = false) String phone,
                              @RequestParam(value = "email", required = false) String email,
                              @RequestParam(value = "gender", required = false, defaultValue = "0") Integer gender,
                              @RequestParam(value = "avatar", required = false) MultipartFile avatarFile) {
        if (userService.existsByUsername(username)) {
            return Result.error(400, "用户名已存在");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setPhone(phone);
        user.setEmail(email);
        user.setGender(gender);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        if (avatarFile != null && !avatarFile.isEmpty()) {
            try {
                user.setAvatar(fileUploadService.saveAvatar(avatarFile));
            } catch (IOException e) {
                return Result.error("头像上传失败");
            }
        }

        userService.save(user);
        String token = jwtUtils.generateToken(user.getId(), user.getUsername());
        return Result.success(new LoginResponse(token, user.getId(), user.getUsername(), user.getAvatar()));
    }
}
