package com.example.jianshenfang_server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.jianshenfang_server.entity.User;

public interface UserService extends IService<User> {
    User getByUsername(String username);
    boolean existsByUsername(String username);
}
