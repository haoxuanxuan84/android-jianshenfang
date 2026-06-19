package com.example.jianshenfang_server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.jianshenfang_server.entity.Coach;
import com.example.jianshenfang_server.mapper.CoachMapper;
import com.example.jianshenfang_server.service.CoachService;
import org.springframework.stereotype.Service;

@Service
public class CoachServiceImpl extends ServiceImpl<CoachMapper, Coach> implements CoachService {
}
