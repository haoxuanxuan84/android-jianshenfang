package com.example.jianshenfang_server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.jianshenfang_server.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
