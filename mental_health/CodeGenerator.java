package com.example.mental_health;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.engine.VelocityTemplateEngine;
import java.util.Collections;

/**
 * MyBatis-Plus 代码生成器
 * 针对新增的：科普文章、计分因子、题目映射表进行生成
 */
public class CodeGenerator {
    public static void main(String[] args) {
        // 获取当前项目的绝对路径
        String projectPath = System.getProperty("user.dir");

        // 1. 数据库连接配置 (沿用你的配置)
        FastAutoGenerator.create("jdbc:mysql://localhost:3306/mental_health_db?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai",
                        "root",
                        "743181257MYSQL")

                // 2. 全局配置
                .globalConfig(builder -> {
                    builder.author("GuoHongyue")
                            .outputDir(projectPath + "/src/main/java"); // 生成路径
                })

                // 3. 包配置
                .packageConfig(builder -> {
                    builder.parent("com.example.mental_health") // 父包名
                            // XML 映射文件生成到 resources/mapper 目录下
                            .pathInfo(Collections.singletonMap(OutputFile.xml, projectPath + "/src/main/resources/mapper"));
                })

                // 4. 策略配置
                .strategyConfig(builder -> {
                    // 🔥【核心修改】：这里只写新加的 3 张表名
                    // 这样就不会覆盖你已经写了业务逻辑的 SysUserController 了！
                    builder.addInclude("sys_article", "sys_factor", "sys_factor_question")
                            .controllerBuilder()
                            .enableRestStyle(); // 开启 REST 风格
                })

                // 5. 模板引擎配置
                .templateEngine(new VelocityTemplateEngine())
                .execute(); // 执行生成
    }
}