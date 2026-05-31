package com.example.mental_health.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.mental_health.common.Result;
import com.example.mental_health.entity.SysQuestion;
import com.example.mental_health.service.ISysQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/question")
@CrossOrigin
public class SysQuestionController {

    @Autowired
    private ISysQuestionService questionService;

    // 1. 【学生/教师通用】获取某个量表的所有题目
    @GetMapping("/list")
    public Result getListByScaleId(@RequestParam Long scaleId) {
        LambdaQueryWrapper<SysQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysQuestion::getScaleId, scaleId)
                .orderByAsc(SysQuestion::getQuestionNum); // 按题号升序排列

        List<SysQuestion> list = questionService.list(wrapper);
        return Result.success(list, "200");
    }

    // 2. 【教师专属】保存或修改题目
    @PostMapping("/saveOrUpdate")
    public Result saveOrUpdate(@RequestBody SysQuestion question) {
        boolean success = questionService.saveOrUpdate(question);
        return success ? Result.success("题目保存成功", "200") : Result.error("保存失败");
    }

    // 3. 【教师专属】删除单道题目
    @PostMapping("/delete")
    public Result delete(@RequestParam Long id) {
        boolean success = questionService.removeById(id);
        return success ? Result.success("题目删除成功", "200") : Result.error("删除失败");
    }
}