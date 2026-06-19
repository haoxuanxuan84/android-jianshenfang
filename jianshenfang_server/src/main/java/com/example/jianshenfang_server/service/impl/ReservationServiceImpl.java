package com.example.jianshenfang_server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.jianshenfang_server.entity.Reservation;
import com.example.jianshenfang_server.mapper.ReservationMapper;
import com.example.jianshenfang_server.service.ReservationService;
import org.springframework.stereotype.Service;

@Service
public class ReservationServiceImpl extends ServiceImpl<ReservationMapper, Reservation> implements ReservationService {
}
