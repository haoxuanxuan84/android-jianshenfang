package com.example.jianshenfang_server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.jianshenfang_server.entity.Course;
import com.example.jianshenfang_server.mapper.CourseMapper;
import com.example.jianshenfang_server.service.CourseService;
import org.springframework.stereotype.Service;

@Service
public class CourseServiceImpl extends ServiceImpl<CourseMapper, Course> implements CourseService {
}
