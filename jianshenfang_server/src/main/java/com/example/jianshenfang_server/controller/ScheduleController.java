package com.example.jianshenfang_server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.jianshenfang_server.common.Result;
import com.example.jianshenfang_server.dto.ScheduleVO;
import com.example.jianshenfang_server.entity.Coach;
import com.example.jianshenfang_server.entity.Course;
import com.example.jianshenfang_server.entity.CourseSchedule;
import com.example.jianshenfang_server.service.CoachService;
import com.example.jianshenfang_server.service.CourseScheduleService;
import com.example.jianshenfang_server.service.CourseService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/schedule")
public class ScheduleController {

    private final CourseScheduleService scheduleService;
    private final CourseService courseService;
    private final CoachService coachService;

    public ScheduleController(CourseScheduleService scheduleService, CourseService courseService, CoachService coachService) {
        this.scheduleService = scheduleService;
        this.courseService = courseService;
        this.coachService = coachService;
    }

    @GetMapping("/list")
    public Result<List<ScheduleVO>> list(@RequestParam(required = false) String date) {
        LambdaQueryWrapper<CourseSchedule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CourseSchedule::getStatus, 1);
        if (date != null && !date.isEmpty()) {
            LocalDate localDate = LocalDate.parse(date);
            wrapper.between(CourseSchedule::getStartTime,
                    localDate.atStartOfDay(),
                    localDate.plusDays(1).atStartOfDay());
        } else {
            wrapper.ge(CourseSchedule::getStartTime, LocalDateTime.now());
        }
        wrapper.orderByAsc(CourseSchedule::getStartTime);

        List<CourseSchedule> schedules = scheduleService.list(wrapper);
        List<Long> courseIds = schedules.stream().map(CourseSchedule::getCourseId).distinct().toList();
        List<Long> coachIds = schedules.stream().map(CourseSchedule::getCoachId).distinct().toList();
        Map<Long, Course> courseMap = courseService.listByIds(courseIds).stream()
                .collect(Collectors.toMap(Course::getId, c -> c));
        Map<Long, Coach> coachMap = coachService.listByIds(coachIds).stream()
                .collect(Collectors.toMap(Coach::getId, c -> c));

        List<ScheduleVO> voList = new ArrayList<>();
        for (CourseSchedule s : schedules) {
            ScheduleVO vo = new ScheduleVO();
            vo.setId(s.getId());
            vo.setCourseId(s.getCourseId());
            vo.setCoachId(s.getCoachId());
            vo.setLocation(s.getLocation());
            vo.setStartTime(s.getStartTime());
            vo.setEndTime(s.getEndTime());
            vo.setMaxCapacity(s.getMaxCapacity());
            vo.setCurrentCount(s.getCurrentCount());
            vo.setStatus(s.getStatus());

            Course course = courseMap.get(s.getCourseId());
            if (course != null) {
                vo.setCourseName(course.getName());
                vo.setCoverImage(course.getCoverImage());
            }
            Coach coach = coachMap.get(s.getCoachId());
            if (coach != null) {
                vo.setCoachName(coach.getName());
            }
            voList.add(vo);
        }
        return Result.success(voList);
    }

    @GetMapping("/{id}")
    public Result<ScheduleVO> detail(@PathVariable Long id) {
        CourseSchedule s = scheduleService.getById(id);
        if (s == null) return Result.error("排课不存在");
        ScheduleVO vo = new ScheduleVO();
        vo.setId(s.getId());
        vo.setCourseId(s.getCourseId());
        vo.setCoachId(s.getCoachId());
        vo.setLocation(s.getLocation());
        vo.setStartTime(s.getStartTime());
        vo.setEndTime(s.getEndTime());
        vo.setMaxCapacity(s.getMaxCapacity());
        vo.setCurrentCount(s.getCurrentCount());
        vo.setStatus(s.getStatus());

        Course course = courseService.getById(s.getCourseId());
        if (course != null) {
            vo.setCourseName(course.getName());
            vo.setCoverImage(course.getCoverImage());
        }
        Coach coach = coachService.getById(s.getCoachId());
        if (coach != null) {
            vo.setCoachName(coach.getName());
        }
        return Result.success(vo);
    }
}
