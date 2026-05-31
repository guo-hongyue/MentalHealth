package com.example.mental_health.service.impl;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mental_health.entity.UserArticleRel;
import com.example.mental_health.mapper.UserArticleRelMapper;
import com.example.mental_health.service.IUserArticleRelService;
import org.springframework.stereotype.Service;

@Service
public class UserArticleRelServiceImpl extends ServiceImpl<UserArticleRelMapper, UserArticleRel> implements IUserArticleRelService {}