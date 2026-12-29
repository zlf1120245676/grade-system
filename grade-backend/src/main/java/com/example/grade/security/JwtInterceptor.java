package com.example.grade.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

/**
 * 登录与角色鉴权拦截器：按 URL 前缀校验角色。
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    public JwtInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        // 放行预检请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            return deny(response, 401, "未登录或登录已过期");
        }
        String token = auth.substring(7);
        LoginUser user;
        try {
            user = jwtUtil.parse(token);
        } catch (JwtException | IllegalArgumentException e) {
            return deny(response, 401, "登录令牌无效，请重新登录");
        }
        UserContext.set(user);

        String uri = request.getRequestURI();
        String role = user.getRole();
        if (uri.startsWith("/api/admin/") && !"ADMIN".equals(role)) {
            return deny(response, 403, "无管理员权限");
        }
        if (uri.startsWith("/api/teacher/") && !"TEACHER".equals(role)) {
            return deny(response, 403, "无教师权限");
        }
        if (uri.startsWith("/api/student/") && !"STUDENT".equals(role)) {
            return deny(response, 403, "无学生权限");
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }

    private boolean deny(HttpServletResponse response, int code, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String json = "{\"code\":" + code + ",\"message\":\"" + message + "\",\"data\":null}";
        response.getWriter().write(json);
        return false;
    }
}
