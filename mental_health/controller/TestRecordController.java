package com.example.mental_health.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.mental_health.common.Result;
import com.example.mental_health.entity.*;
import com.example.mental_health.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/record")
@CrossOrigin
public class TestRecordController {

    @Autowired private ITestRecordService testRecordService;
    @Autowired private ISysScaleService sysScaleService;
    @Autowired private ISysFactorService sysFactorService;
    @Autowired private ISysUserService sysUserService;
    @Autowired private JdbcTemplate jdbcTemplate;

    @Value("${ai.deepseek.api-key}") private String apiKey;
    @Value("${ai.deepseek.url}") private String apiUrl;
    private final RestTemplate restTemplate = new RestTemplate();

    @PostMapping("/submit")
    public Result submitRecord(@RequestBody Map<String, Object> payload) {
        Long userId = Long.valueOf(payload.get("userId").toString());
        Long scaleId = Long.valueOf(payload.get("scaleId").toString());
        List<Integer> answers = (List<Integer>) payload.get("answers");

        double mean = answers.stream().mapToInt(Integer::intValue).average().orElse(0.0);
        double variance = answers.stream().mapToDouble(a -> Math.pow(a - mean, 2)).average().orElse(0.0);
        if (answers.size() >= 5 && variance < 0.15) {
            return Result.error("检测到作答异常：请勿全选同一选项，请认真作答！");
        }

        int sumValue = answers.stream().mapToInt(Integer::intValue).sum();
        double avg = (double) sumValue / answers.size();

        TestRecord record = new TestRecord();
        record.setUserId(userId);
        record.setScaleId(scaleId);
        record.setTotalScore(Double.valueOf(sumValue));
        record.setCreateTime(LocalDateTime.now());

        SysScale scale = sysScaleService.getById(scaleId);
        record.setIsWarning(scale != null && scale.getScaleCategory() == 0 && avg >= 2.0);

        try {
            String scaleName = scale != null ? scale.getScaleName() : "心理测试";
            List<SysFactor> factors = sysFactorService.list(new LambdaQueryWrapper<SysFactor>().eq(SysFactor::getScaleId, scaleId));
            List<String> factorNames = factors.stream().map(SysFactor::getFactorName).collect(Collectors.toList());
            if (factorNames.isEmpty()) factorNames = Arrays.asList("整体状态", "情绪稳定性", "抗压能力");

            // 🔥 核心重构指令：要求大模型将报告严格控制在 300 字左右
            String prompt = String.format(
                    "你是一个专业的心理咨询专家。用户刚完成了一份名为《%s》的测评，满分为4.0，该用户的平均分为%.2f。该量表包含以下维度：%s。\n" +
                            "请你为该用户生成一份专业、温暖的心理分析报告，【字数必须严格控制在300字左右，适当分段落排版】。并为上述每个维度给出一个合理的百分制分数（0-100，分数需符合其均分表现，负面量表得分越高代表问题越严重，积极量表反之）。\n" +
                            "必须严格返回JSON格式，严禁包含任何Markdown标记或额外文字，格式严格如下：\n" +
                            "{\"assessment\": \"你的精简分析建议...\", \"radar\": [{\"name\":\"维度A\",\"score\":85}, {\"name\":\"维度B\",\"score\":60}]}",
                    scaleName, avg, String.join("、", factorNames)
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);

            Map<String, Object> body = new HashMap<>();
            body.put("model", "deepseek-chat");
            body.put("messages", Collections.singletonList(Map.of("role", "user", "content", prompt)));

            ResponseEntity<Map> response = restTemplate.postForEntity(apiUrl, new HttpEntity<>(body, headers), Map.class);
            String raw = (String) ((Map) ((List<Map>) response.getBody().get("choices")).get(0).get("message")).get("content");

            String cleanJson = raw.replaceAll("(?s)```.*?```", "").replaceAll("`", "").trim();
            if (cleanJson.contains("{")) {
                cleanJson = cleanJson.substring(cleanJson.indexOf("{"), cleanJson.lastIndexOf("}") + 1);
            }
            record.setFactorResult(cleanJson);
        } catch (Exception e) {
            e.printStackTrace();
            record.setFactorResult(String.format("{\"assessment\": \"您的均分为%.2f。由于网络拥堵，AI分析报告生成超时，请稍后在历史记录中重新评估。\", \"radar\": []}", avg));
        }

        testRecordService.save(record);
        SysUser user = sysUserService.getById(userId);
        jdbcTemplate.update("INSERT INTO sys_log (username, operation, ip) VALUES (?, ?, ?)",
                user != null ? user.getUsername() : "未知", "完成测评:" + (scale != null ? scale.getScaleName() : "未知"), "127.0.0.1");

        return Result.success(record, "200");
    }

    @GetMapping("/dashboard/stat")
    public Result getDashboardStat() {
        Map<String, Object> stat = new HashMap<>();
        stat.put("totalCount", testRecordService.count());

        List<SysUser> students = sysUserService.list(new LambdaQueryWrapper<SysUser>().eq(SysUser::getRole, 0));
        List<TestRecord> allRecords = testRecordService.list(new LambdaQueryWrapper<TestRecord>().orderByDesc(TestRecord::getCreateTime));

        long warningCount = 0; long normalCount = 0;
        for (SysUser s : students) {
            Optional<TestRecord> lastOp = allRecords.stream().filter(r -> r.getUserId().equals(s.getId())).findFirst();
            if (lastOp.isPresent()) {
                if (lastOp.get().getIsWarning() != null && lastOp.get().getIsWarning()) warningCount++;
                else normalCount++;
            }
        }
        stat.put("warningCount", warningCount);
        stat.put("normalCount", normalCount);

        try {
            String sql = "SELECT DATE_FORMAT(test_time, '%m-%d') as day, COUNT(*) as count FROM sys_test_record " +
                    "WHERE test_time > DATE_SUB(NOW(), INTERVAL 7 DAY) GROUP BY day ORDER BY day ASC";
            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql);
            List<Map<String, Object>> trendData = new ArrayList<>();
            for (Map<String, Object> map : list) {
                Map<String, Object> item = new HashMap<>();
                item.put("day", map.get("day") != null ? map.get("day") : map.get("DAY"));
                item.put("count", map.get("count") != null ? map.get("count") : map.get("COUNT"));
                trendData.add(item);
            }
            stat.put("trendData", trendData);
        } catch (Exception e) { stat.put("trendData", new ArrayList<>()); }
        return Result.success(stat, "200");
    }

    @GetMapping("/userHistory")
    public Result getUserHistory(@RequestParam Long userId) {
        LambdaQueryWrapper<TestRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TestRecord::getUserId, userId).orderByDesc(TestRecord::getCreateTime);
        List<TestRecord> records = testRecordService.list(wrapper);

        List<Map<String, Object>> result = new ArrayList<>();
        for (TestRecord r : records) {
            Map<String, Object> map = new HashMap<>();
            map.put("totalScore", r.getTotalScore());
            map.put("createTime", r.getCreateTime());
            map.put("factorResult", r.getFactorResult());
            map.put("isWarning", r.getIsWarning());
            SysScale s = sysScaleService.getById(r.getScaleId());
            map.put("scaleName", s != null ? s.getScaleName() : "已删量表");
            map.put("category", s != null ? s.getScaleCategory() : 0);
            result.add(map);
        }
        return Result.success(result, "200");
    }

    @GetMapping("/all")
    public Result getAll() { return Result.success(testRecordService.list(), "200"); }

    @GetMapping("/listByStatus")
    public Result getStudentsByStatus(@RequestParam Boolean isWarning) {
        List<SysUser> students = sysUserService.list(new LambdaQueryWrapper<SysUser>().eq(SysUser::getRole, 0));
        List<TestRecord> allRecords = testRecordService.list(new LambdaQueryWrapper<TestRecord>().orderByDesc(TestRecord::getCreateTime));

        List<Map<String, Object>> result = new ArrayList<>();
        for (SysUser s : students) {
            Optional<TestRecord> lastOp = allRecords.stream().filter(r -> r.getUserId().equals(s.getId())).findFirst();
            if (lastOp.isPresent()) {
                TestRecord last = lastOp.get();
                if (last.getIsWarning() != null && last.getIsWarning().equals(isWarning)) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("realName", s.getRealName());
                    item.put("username", s.getUsername());
                    item.put("totalScore", last.getTotalScore());
                    item.put("createTime", last.getCreateTime());
                    SysScale scale = sysScaleService.getById(last.getScaleId());
                    item.put("scaleName", scale != null ? scale.getScaleName() : "未知量表");
                    result.add(item);
                }
            }
        }
        return Result.success(result, "200");
    }
}