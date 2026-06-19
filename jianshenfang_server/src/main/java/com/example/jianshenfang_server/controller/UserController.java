package com.example.jianshenfang_server.controller;

import com.example.jianshenfang_server.common.Result;
import com.example.jianshenfang_server.entity.User;
import com.example.jianshenfang_server.service.FileUploadService;
import com.example.jianshenfang_server.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;
    private final FileUploadService fileUploadService;

    public UserController(UserService userService, FileUploadService fileUploadService) {
        this.userService = userService;
        this.fileUploadService = fileUploadService;
    }

    @GetMapping("/info")
    public Result<User> info(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        User user = userService.getById(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }

    @PutMapping("/update")
    public Result<?> update(HttpServletRequest request, @RequestBody User updateUser) {
        Long userId = (Long) request.getAttribute("userId");
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (updateUser.getPhone() != null) user.setPhone(updateUser.getPhone());
        if (updateUser.getEmail() != null) user.setEmail(updateUser.getEmail());
        if (updateUser.getGender() != null) user.setGender(updateUser.getGender());
        user.setUpdateTime(LocalDateTime.now());
        userService.updateById(user);
        user.setPassword(null);
        return Result.success(user);
    }

    @PutMapping("/avatar")
    public Result<String> updateAvatar(HttpServletRequest request,
                                       @RequestParam("avatar") MultipartFile file) {
        Long userId = (Long) request.getAttribute("userId");
        if (file.isEmpty()) {
            return Result.error("文件为空");
        }
        try {
            String avatarPath = fileUploadService.saveAvatar(file);
            User user = userService.getById(userId);
            user.setAvatar(avatarPath);
            user.setUpdateTime(LocalDateTime.now());
            userService.updateById(user);
            return Result.success(avatarPath);
        } catch (IOException e) {
            return Result.error("头像上传失败");
        }
    }
}
