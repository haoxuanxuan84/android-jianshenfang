package com.example.jianshenfang_server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.jianshenfang_server.common.Result;
import com.example.jianshenfang_server.dto.ReservationVO;
import com.example.jianshenfang_server.entity.*;
import com.example.jianshenfang_server.service.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reservation")
public class ReservationController {

    private final ReservationService reservationService;
    private final CourseScheduleService scheduleService;
    private final CourseService courseService;
    private final CoachService coachService;

    public ReservationController(ReservationService reservationService, CourseScheduleService scheduleService,
                                  CourseService courseService, CoachService coachService) {
        this.reservationService = reservationService;
        this.scheduleService = scheduleService;
        this.courseService = courseService;
        this.coachService = coachService;
    }

    @PostMapping("/create")
    @Transactional
    public Result<ReservationVO> create(HttpServletRequest request, @RequestParam Long scheduleId) {
        Long userId = (Long) request.getAttribute("userId");

        CourseSchedule schedule = scheduleService.getById(scheduleId);
        if (schedule == null || schedule.getStatus() != 1) {
            return Result.error("该课程当前不可预约");
        }
        if (schedule.getCurrentCount() >= schedule.getMaxCapacity()) {
            return Result.error("预约已满");
        }

        LambdaQueryWrapper<Reservation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Reservation::getUserId, userId)
                .eq(Reservation::getScheduleId, scheduleId)
                .eq(Reservation::getStatus, 1);
        if (reservationService.count(queryWrapper) > 0) {
            return Result.error("您已预约过该课程");
        }

        boolean updated = scheduleService.update(
                new LambdaUpdateWrapper<CourseSchedule>()
                        .eq(CourseSchedule::getId, scheduleId)
                        .eq(CourseSchedule::getStatus, 1)
                        .apply("current_count < max_capacity")
                        .setSql("current_count = current_count + 1")
        );
        if (!updated) {
            return Result.error("预约失败，名额可能已被抢完");
        }

        Reservation reservation = new Reservation();
        reservation.setUserId(userId);
        reservation.setScheduleId(scheduleId);
        reservation.setStatus(1);
        reservation.setCreateTime(LocalDateTime.now());
        reservationService.save(reservation);

        ReservationVO vo = buildReservationVO(reservation, schedule);
        return Result.success(vo);
    }

    private ReservationVO buildReservationVO(Reservation reservation, CourseSchedule schedule) {
        ReservationVO vo = new ReservationVO();
        vo.setId(reservation.getId());
        vo.setScheduleId(reservation.getScheduleId());
        vo.setStatus(reservation.getStatus());
        vo.setCreateTime(reservation.getCreateTime());
        vo.setCancelTime(reservation.getCancelTime());
        if (schedule != null) {
            vo.setLocation(schedule.getLocation());
            vo.setStartTime(schedule.getStartTime());
            vo.setEndTime(schedule.getEndTime());
            Course course = courseService.getById(schedule.getCourseId());
            if (course != null) {
                vo.setCourseName(course.getName());
            }
            Coach coach = coachService.getById(schedule.getCoachId());
            if (coach != null) {
                vo.setCoachName(coach.getName());
            }
        }
        return vo;
    }

    @GetMapping("/my")
    public Result<List<ReservationVO>> myReservations(HttpServletRequest request,
                                                       @RequestParam(defaultValue = "0") int status) {
        Long userId = (Long) request.getAttribute("userId");
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Reservation::getUserId, userId);
        if (status == 3) {
            wrapper.eq(Reservation::getStatus, 0);
        } else if (status > 0) {
            wrapper.eq(Reservation::getStatus, status);
        }
        wrapper.orderByDesc(Reservation::getCreateTime);
        List<Reservation> reservations = reservationService.list(wrapper);

        List<Long> scheduleIds = reservations.stream().map(Reservation::getScheduleId).distinct().toList();
        if (scheduleIds.isEmpty()) {
            return Result.success(new ArrayList<>());
        }
        List<CourseSchedule> schedules = scheduleService.listByIds(scheduleIds);
        Map<Long, CourseSchedule> scheduleMap = schedules.stream()
                .collect(Collectors.toMap(CourseSchedule::getId, s -> s));
        List<Long> courseIds = schedules.stream().map(CourseSchedule::getCourseId).distinct().toList();
        List<Long> coachIds = schedules.stream().map(CourseSchedule::getCoachId).distinct().toList();
        Map<Long, Course> courseMap = courseService.listByIds(courseIds).stream()
                .collect(Collectors.toMap(Course::getId, c -> c));
        Map<Long, Coach> coachMap = coachService.listByIds(coachIds).stream()
                .collect(Collectors.toMap(Coach::getId, c -> c));

        List<ReservationVO> voList = new ArrayList<>();
        for (Reservation r : reservations) {
            ReservationVO vo = new ReservationVO();
            vo.setId(r.getId());
            vo.setScheduleId(r.getScheduleId());
            vo.setStatus(r.getStatus());
            vo.setCreateTime(r.getCreateTime());
            vo.setCancelTime(r.getCancelTime());

            CourseSchedule s = scheduleMap.get(r.getScheduleId());
            if (s != null) {
                vo.setLocation(s.getLocation());
                vo.setStartTime(s.getStartTime());
                vo.setEndTime(s.getEndTime());
                Course course = courseMap.get(s.getCourseId());
                if (course != null) vo.setCourseName(course.getName());
                Coach coach = coachMap.get(s.getCoachId());
                if (coach != null) vo.setCoachName(coach.getName());
            }
            voList.add(vo);
        }
        return Result.success(voList);
    }

    @PutMapping("/{id}/cancel")
    @Transactional
    public Result<?> cancel(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        Reservation reservation = reservationService.getById(id);
        if (reservation == null || !reservation.getUserId().equals(userId)) {
            return Result.error("预约不存在");
        }
        if (reservation.getStatus() != 1) {
            return Result.error("当前状态不可取消");
        }

        reservation.setStatus(0);
        reservation.setCancelTime(LocalDateTime.now());
        reservationService.updateById(reservation);

        scheduleService.update(
                new LambdaUpdateWrapper<CourseSchedule>()
                        .eq(CourseSchedule::getId, reservation.getScheduleId())
                        .setSql("current_count = current_count - 1")
        );

        return Result.success("取消成功");
    }

    @PutMapping("/{id}/checkin")
    public Result<?> checkin(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        Reservation reservation = reservationService.getById(id);
        if (reservation == null || !reservation.getUserId().equals(userId)) {
            return Result.error("预约不存在");
        }
        if (reservation.getStatus() != 1) {
            return Result.error("当前状态不可签到");
        }

        reservation.setStatus(2);
        reservationService.updateById(reservation);
        return Result.success("签到成功");
    }
}
