package com.example.mental_health.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.mental_health.common.Result;
import com.example.mental_health.entity.*;
import com.example.mental_health.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@RestController
@RequestMapping("/ai")
@CrossOrigin
public class SysAiController {

    @Autowired private ISysQuestionService questionService;
    @Autowired private ISysFactorService factorService;
    @Autowired private ISysFactorQuestionService relService;

    @Value("${ai.deepseek.api-key}") private String apiKey;
    @Value("${ai.deepseek.url}") private String apiUrl;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // 💡 配置专用 RestTemplate，给 AI 预留 60 秒“思考”时间，防止连接中断
    private RestTemplate getAiRestTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(60000);
        factory.setReadTimeout(60000);
        return new RestTemplate(factory);
    }

    @PostMapping("/generateFullScale")
    @Transactional(rollbackFor = Exception.class)
    public Result generateFullScale(@RequestBody Map<String, Object> params) {
        String topic = params.get("topic").toString();
        Long scaleId = Long.valueOf(params.get("scaleId").toString());
        Integer count = (Integer) params.get("count");

        // 强力 Prompt 约束
        String prompt = "你是一位资深心理测量专家。请针对'"+topic+"'生成"+count+"道测评题。要求：\n" +
                "1. 分配3-4个科学的因子维度（factors）。\n" +
                "2. 每道题必须明确归属于其中一个维度（fName）。\n" +
                "必须严格返回JSON格式，严禁Markdown标记和解释：\n" +
                "{\n" +
                "  \"factors\": [\"维度A\", \"维度B\"],\n" +
                "  \"questions\": [ {\"content\": \"题目...\", \"fName\": \"维度A\"} ]\n" +
                "}";

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);

            Map<String, Object> body = new HashMap<>();
            body.put("model", "deepseek-chat");
            body.put("messages", Collections.singletonList(new HashMap<String, String>() {{
                put("role", "user"); put("content", prompt);
            }}));

            ResponseEntity<Map> response = getAiRestTemplate().postForEntity(apiUrl, new HttpEntity<>(body, headers), Map.class);
            String raw = (String) ((Map) ((List<Map>) response.getBody().get("choices")).get(0).get("message")).get("content");

            // 💡 深度清洗：移除 ```json 等所有非 JSON 干扰字符
            String cleanJson = raw.replaceAll("(?s)```.*?```", "").replaceAll("`", "").trim();
            if (cleanJson.contains("{")) {
                cleanJson = cleanJson.substring(cleanJson.indexOf("{"), cleanJson.lastIndexOf("}") + 1);
            }

            JsonNode root = objectMapper.readTree(cleanJson);
            JsonNode fNodes = root.get("factors");
            JsonNode qNodes = root.get("questions");

            // 1. 处理因子：🔥 核心修复点 - 采用 list() 过滤并取首位，彻底解决 found: 3 报错
            Map<String, Long> factorMap = new HashMap<>();
            for (JsonNode fNode : fNodes) {
                String fName = fNode.asText();
                List<SysFactor> existList = factorService.list(new LambdaQueryWrapper<SysFactor>()
                        .eq(SysFactor::getScaleId, scaleId).eq(SysFactor::getFactorName, fName));

                SysFactor factor;
                if (!existList.isEmpty()) {
                    factor = existList.get(0); // 有重复就拿第一个，绝不报错
                } else {
                    factor = new SysFactor();
                    factor.setScaleId(scaleId);
                    factor.setFactorName(fName);
                    factorService.save(factor);
                }
                factorMap.put(fName, factor.getId());
            }

            // 2. 批量入库题目并建立绑定
            for (int i = 0; i < qNodes.size(); i++) {
                JsonNode qNode = qNodes.get(i);
                SysQuestion q = new SysQuestion();
                q.setScaleId(scaleId);
                q.setContent(qNode.get("content").asText());
                q.setQuestionNum(i + 1);
                questionService.save(q);

                String targetFName = qNode.get("fName").asText();
                if (factorMap.containsKey(targetFName)) {
                    SysFactorQuestion rel = new SysFactorQuestion();
                    rel.setFactorId(factorMap.get(targetFName));
                    rel.setQuestionId(q.getId());
                    relService.save(rel);
                }
            }
            return Result.success(null, "AI 成功生成并自动分类了 " + qNodes.size() + " 道题目！");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("生成失败：" + e.getMessage());
        }
    }
}