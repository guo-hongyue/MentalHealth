package com.example.mental_health.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.mental_health.common.Result;
import com.example.mental_health.entity.SysUser;
import com.example.mental_health.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/user")
@CrossOrigin // 允许跨域
public class SysUserController {

    @Autowired
    private ISysUserService userService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 1. 真实登录接口
    @PostMapping("/login")
    public Result login(@RequestBody SysUser user) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, user.getUsername());
        SysUser one = userService.getOne(wrapper);

        if (one == null) return Result.error("账号不存在");
        if (!one.getPassword().equals(user.getPassword())) return Result.error("密码错误");

        try {
            String roleName = one.getRole() == 0 ? "学生" : (one.getRole() == 1 ? "教师" : "管理员");
            jdbcTemplate.update("INSERT INTO sys_log (username, operation, ip) VALUES (?, ?, ?)",
                    one.getUsername(), "登入系统 (身份: " + roleName + ")", "127.0.0.1");
        } catch (Exception e) { }

        return Result.success(one, "200");
    }

    // 2. 获取所有用户列表
    @GetMapping("/list")
    public Result getUserList() {
        return Result.success(userService.list(), "200");
    }

    // 3. 修改用户角色权限
    @PostMapping("/changeRole")
    public Result changeRole(@RequestParam Long id, @RequestParam Byte role) {
        SysUser sysUser = new SysUser();
        sysUser.setId(id);
        sysUser.setRole(role);

        if (userService.updateById(sysUser)) {
            try {
                SysUser targetUser = userService.getById(id);
                String targetName = (targetUser != null) ? targetUser.getUsername() : "未知账号";
                String newRoleName = role == 0 ? "学生" : (role == 1 ? "心理教师" : "管理员");
                jdbcTemplate.update("INSERT INTO sys_log (username, operation, ip) VALUES (?, ?, ?)",
                        "admin", "修改了账号 [" + targetName + "] 的权限为: " + newRoleName, "127.0.0.1");
            } catch (Exception e) { }
            return Result.success("权限修改成功", "200");
        }
        return Result.error("权限修改失败");
    }

    // 🔥 4. 新增：修改密码接口
    @PostMapping("/changePassword")
    public Result changePassword(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        String oldPwd = params.get("oldPassword").toString();
        String newPwd = params.get("newPassword").toString();

        SysUser user = userService.getById(userId);
        if (user == null) return Result.error("用户不存在");
        if (!user.getPassword().equals(oldPwd)) return Result.error("原密码错误");

        user.setPassword(newPwd);
        if (userService.updateById(user)) {
            try {
                jdbcTemplate.update("INSERT INTO sys_log (username, operation, ip) VALUES (?, ?, ?)",
                        user.getUsername(), "修改了登录密码", "127.0.0.1");
            } catch (Exception e) { }
            return Result.success("密码修改成功", "200");
        }
        return Result.error("密码修改失败");
    }
}