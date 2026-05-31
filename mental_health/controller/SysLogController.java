package com.example.mental_health.controller;

import com.example.mental_health.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/log")
@CrossOrigin
public class SysLogController {

    // 使用原生的 JdbcTemplate 实现极速开发，免去繁琐的框架模板文件
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/list")
    public Result getList() {
        // 直接执行 SQL 查出 List<Map>，别名转为驼峰以完美匹配前端字段
        String sql = "SELECT id, username, operation, ip, create_time AS createTime FROM sys_log ORDER BY create_time DESC";
        List<Map<String, Object>> logs = jdbcTemplate.queryForList(sql);

        return Result.success(logs, "200");
    }
}