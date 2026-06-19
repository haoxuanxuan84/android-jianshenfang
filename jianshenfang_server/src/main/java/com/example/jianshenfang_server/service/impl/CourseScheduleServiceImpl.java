package com.example.jianshenfang_server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.jianshenfang_server.entity.CourseSchedule;
import com.example.jianshenfang_server.mapper.CourseScheduleMapper;
import com.example.jianshenfang_server.service.CourseScheduleService;
import org.springframework.stereotype.Service;

@Service
public class CourseScheduleServiceImpl extends ServiceImpl<CourseScheduleMapper, CourseSchedule> implements CourseScheduleService {
}
