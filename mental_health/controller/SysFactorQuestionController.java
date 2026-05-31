package com.example.mental_health.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.mental_health.common.Result;
import com.example.mental_health.entity.SysFactorQuestion;
import com.example.mental_health.service.ISysFactorQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/factorQuestion")
@CrossOrigin
public class SysFactorQuestionController {

    @Autowired private ISysFactorQuestionService relService;

    @PostMapping("/bind")
    public Result bind(@RequestBody SysFactorQuestion rel) {
        // 核心：先删除旧绑定，确保一对一关系干净
        relService.remove(new LambdaQueryWrapper<SysFactorQuestion>()
                .eq(SysFactorQuestion::getQuestionId, rel.getQuestionId()));

        return relService.save(rel) ? Result.success("维度关联成功", "200") : Result.error("关联失败");
    }

    @GetMapping("/listAll")
    public Result listAll() {
        return Result.success(relService.list(), "200");
    }
}