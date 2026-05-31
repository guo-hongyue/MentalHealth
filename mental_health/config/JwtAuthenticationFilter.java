package com.example.mental_health.config; // 👈 关键修复1：包名改成了 config，和你的目录一致

import jakarta.servlet.FilterChain; // 👈 关键修复2：全部采用 jakarta
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 暂时直接放行，保证项目能跑起来
        filterChain.doFilter(request, response);
    }
}