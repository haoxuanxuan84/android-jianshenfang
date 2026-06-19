package com.example.jianshenfang_server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.jianshenfang_server.entity.Announcement;
import com.example.jianshenfang_server.mapper.AnnouncementMapper;
import com.example.jianshenfang_server.service.AnnouncementService;
import org.springframework.stereotype.Service;

@Service
public class AnnouncementServiceImpl extends ServiceImpl<AnnouncementMapper, Announcement> implements AnnouncementService {
}
