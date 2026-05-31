package com.example.mental_health.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.mental_health.common.Result;
import com.example.mental_health.entity.SysFactor;
import com.example.mental_health.service.ISysFactorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/factor") // 👈 关键点：路径必须是 /factor
@CrossOrigin
public class SysFactorController {

    @Autowired
    private ISysFactorService factorService;

    // 查量表下的所有维度
    @GetMapping("/list")
    public Result getList(@RequestParam Long scaleId) {
        LambdaQueryWrapper<SysFactor> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysFactor::getScaleId, scaleId);
        return Result.success(factorService.list(wrapper), "200");
    }

    // 增改维度
    @PostMapping("/saveOrUpdate")
    public Result saveOrUpdate(@RequestBody SysFactor factor) {
        return factorService.saveOrUpdate(factor) ? Result.success("维度保存成功", "200") : Result.error("保存失败");
    }

    // 删维度
    @PostMapping("/delete")
    public Result delete(@RequestParam Long id) {
        return factorService.removeById(id) ? Result.success("删除成功", "200") : Result.error("删除失败");
    }
}