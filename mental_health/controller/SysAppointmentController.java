package com.example.mental_health.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.mental_health.common.Result;
import com.example.mental_health.entity.SysAppointment;
import com.example.mental_health.entity.SysUser;
import com.example.mental_health.service.ISysAppointmentService;
import com.example.mental_health.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/appointment")
@CrossOrigin
public class SysAppointmentController {

    @Autowired
    private ISysAppointmentService appointmentService;

    @Autowired
    private ISysUserService userService;

    // 辅助方法：把学生和老师的姓名拼装进记录里
    private void fillNames(List<SysAppointment> list) {
        for (SysAppointment app : list) {
            SysUser student = userService.getById(app.getStudentId());
            SysUser teacher = userService.getById(app.getTeacherId());
            if (student != null) app.setStudentName(student.getRealName());
            if (teacher != null) app.setTeacherName(teacher.getRealName());
        }
    }

    // 1. 学生发起预约申请
    @PostMapping("/apply")
    public Result apply(@RequestBody SysAppointment appointment) {
        appointment.setCreateTime(LocalDateTime.now());
        appointment.setStatus(0); // 默认为待处理
        return appointmentService.save(appointment) ? Result.success("预约申请已提交", "200") : Result.error("申请失败");
    }

    // 2. 学生查看自己的预约记录
    @GetMapping("/student-list")
    public Result getStudentList(@RequestParam Long studentId) {
        LambdaQueryWrapper<SysAppointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysAppointment::getStudentId, studentId).orderByDesc(SysAppointment::getCreateTime);
        List<SysAppointment> list = appointmentService.list(wrapper);
        fillNames(list);
        return Result.success(list, "200");
    }

    // 3. 教师查看发给自己的预约申请
    @GetMapping("/teacher-list")
    public Result getTeacherList(@RequestParam Long teacherId) {
        LambdaQueryWrapper<SysAppointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysAppointment::getTeacherId, teacherId).orderByDesc(SysAppointment::getCreateTime);
        List<SysAppointment> list = appointmentService.list(wrapper);
        fillNames(list);
        return Result.success(list, "200");
    }

    // 4. 教师处理预约 (接受=1 / 驳回=2 / 结束=3)
    @PostMapping("/handle")
    public Result handle(@RequestBody SysAppointment param) {
        SysAppointment appointment = appointmentService.getById(param.getId());
        if (appointment == null) return Result.error("记录不存在");

        appointment.setStatus(param.getStatus());
        appointment.setTeacherRemark(param.getTeacherRemark());
        // 如果是结束，且上传了报告，就保存报告路径
        if (param.getReportFileUrl() != null) {
            appointment.setReportFileUrl(param.getReportFileUrl());
        }

        appointmentService.updateById(appointment);
        return Result.success("处理成功", "200");
    }
}