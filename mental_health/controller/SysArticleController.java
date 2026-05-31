package com.example.mental_health.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.mental_health.common.Result;
import com.example.mental_health.entity.SysArticle;
import com.example.mental_health.entity.UserArticleRel;
import com.example.mental_health.service.ISysArticleService;
import com.example.mental_health.service.IUserArticleRelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/article")
@CrossOrigin
public class SysArticleController {

    @Autowired
    private ISysArticleService articleService;

    @Autowired
    private IUserArticleRelService relService;

    @PostMapping("/save")
    public Result saveArticle(@RequestBody SysArticle article) {
        article.setCreateTime(LocalDateTime.now());
        article.setViewCount(0); article.setLikeCount(0); article.setFavoriteCount(0);
        return articleService.save(article) ? Result.success("发布成功", "200") : Result.error("发布失败");
    }

    // 🔥 新增删除接口，修复教师端无法删除推文的问题
    @PostMapping("/delete")
    public Result delete(@RequestParam Long id) {
        // 1. 删除文章关联的点赞和收藏记录（防止数据库垃圾数据）
        relService.remove(new LambdaQueryWrapper<UserArticleRel>().eq(UserArticleRel::getArticleId, id));
        // 2. 删除文章本体
        boolean removed = articleService.removeById(id);
        return removed ? Result.success(null, "文章已删除") : Result.error("删除失败");
    }

    @GetMapping("/list")
    public Result getList() {
        LambdaQueryWrapper<SysArticle> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SysArticle::getCreateTime);
        return Result.success(articleService.list(wrapper), "200");
    }

    @GetMapping("/detail")
    public Result getDetail(@RequestParam Long id) {
        SysArticle article = articleService.getById(id);
        if (article != null) {
            article.setViewCount((article.getViewCount() == null ? 0 : article.getViewCount()) + 1);
            articleService.updateById(article);
        }
        return Result.success(article, "200");
    }

    @PostMapping("/interact")
    public Result interact(@RequestParam Long userId, @RequestParam Long articleId, @RequestParam Integer type) {
        LambdaQueryWrapper<UserArticleRel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserArticleRel::getUserId, userId)
                .eq(UserArticleRel::getArticleId, articleId)
                .eq(UserArticleRel::getRelType, type);
        UserArticleRel exist = relService.getOne(wrapper);

        SysArticle article = articleService.getById(articleId);
        int currentCount = type == 0 ? (article.getLikeCount() == null ? 0 : article.getLikeCount())
                : (article.getFavoriteCount() == null ? 0 : article.getFavoriteCount());

        if (exist != null) {
            relService.removeById(exist.getId());
            currentCount = Math.max(0, currentCount - 1);
        } else {
            UserArticleRel rel = new UserArticleRel();
            rel.setUserId(userId);
            rel.setArticleId(articleId);
            rel.setRelType(type);
            rel.setCreateTime(LocalDateTime.now());
            relService.save(rel);
            currentCount++;
        }

        if (type == 0) article.setLikeCount(currentCount);
        else article.setFavoriteCount(currentCount);
        articleService.updateById(article);

        return Result.success(currentCount, "200");
    }

    @GetMapping("/check-interact")
    public Result checkInteract(@RequestParam Long userId, @RequestParam Long articleId) {
        LambdaQueryWrapper<UserArticleRel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserArticleRel::getUserId, userId).eq(UserArticleRel::getArticleId, articleId);
        List<UserArticleRel> list = relService.list(wrapper);

        Map<String, Boolean> res = new HashMap<>();
        res.put("hasLiked", list.stream().anyMatch(r -> r.getRelType() == 0));
        res.put("hasFavorited", list.stream().anyMatch(r -> r.getRelType() == 1));

        return Result.success(res, "200");
    }

    @GetMapping("/my-interact")
    public Result getMyInteract(@RequestParam Long userId, @RequestParam Integer type) {
        LambdaQueryWrapper<UserArticleRel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserArticleRel::getUserId, userId).eq(UserArticleRel::getRelType, type);
        List<Long> ids = relService.list(wrapper).stream()
                .map(UserArticleRel::getArticleId).collect(Collectors.toList());

        if (ids.isEmpty()) return Result.success(List.of(), "200");
        return Result.success(articleService.listByIds(ids), "200");
    }
}