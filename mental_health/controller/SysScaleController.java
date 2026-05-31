package com.example.mental_health.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.mental_health.common.Result;
import com.example.mental_health.entity.SysScale;
import com.example.mental_health.entity.SysQuestion;
import com.example.mental_health.service.ISysScaleService;
import com.example.mental_health.service.ISysQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/scale")
@CrossOrigin
public class SysScaleController {

    @Autowired
    private ISysScaleService scaleService;

    // 🔥 引入题目服务，用于动态数题
    @Autowired
    private ISysQuestionService questionService;

    // 1. 【学生专属】只查询已发布的量表
    @GetMapping("/list/published")
    public Result getPublishedScales() {
        LambdaQueryWrapper<SysScale> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysScale::getStatus, 1);
        List<SysScale> list = scaleService.list(wrapper);

        // 🔥 核心修复：现场统计每套卷子的真实题目数量！
        for (SysScale scale : list) {
            long count = questionService.count(new LambdaQueryWrapper<SysQuestion>().eq(SysQuestion::getScaleId, scale.getId()));
            scale.setQuestionCount((int) count);
        }

        return Result.success(list, "200");
    }

    // 2. 【教师专属】查询所有量表，支持根据名称模糊搜索
    @GetMapping("/list")
    public Result getAllScales(@RequestParam(required = false) String name) {
        LambdaQueryWrapper<SysScale> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.trim().isEmpty()) {
            wrapper.like(SysScale::getScaleName, name);
        }
        wrapper.orderByDesc(SysScale::getCreateTime);
        List<SysScale> list = scaleService.list(wrapper);

        // 🔥 核心修复：教师端同样动态统计真实题目数量
        for (SysScale scale : list) {
            long count = questionService.count(new LambdaQueryWrapper<SysQuestion>().eq(SysQuestion::getScaleId, scale.getId()));
            scale.setQuestionCount((int) count);
        }

        return Result.success(list, "200");
    }

    // 3. 【教师专属】修改量表发布状态
    @PostMapping("/changeStatus")
    public Result changeStatus(@RequestParam Long id, @RequestParam Integer status) {
        SysScale scale = new SysScale();
        scale.setId(id);
        scale.setStatus(status);
        boolean updated = scaleService.updateById(scale);
        return updated ? Result.success("状态更新成功", "200") : Result.error("状态更新失败");
    }

    // 录入新量表
    @PostMapping("/save")
    public Result saveScale(@RequestBody SysScale scale) {
        scale.setCreateTime(LocalDateTime.now());
        scale.setQuestionCount(0);
        scaleService.save(scale);
        return Result.success("录入成功", "200");
    }

    // 删除量表
    @PostMapping("/delete")
    public Result deleteScale(@RequestParam Long id) {
        scaleService.removeById(id);
        return Result.success("删除成功", "200");
    }
}