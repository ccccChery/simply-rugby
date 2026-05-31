package com.sqa.simplyrugby.config;

import com.sqa.simplyrugby.common.BaseContext;
import com.sqa.simplyrugby.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.List;

@Component
public class JwtInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        if ("/error".equals(request.getRequestURI())) {
            return true;
        }

        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            response.setStatus(401);
            return false;
        }

        String token = authorization.substring(7);
        try {
            Jws<Claims> claims = JwtUtil.parseJWT(token);
            Long userId = Long.valueOf(claims.getPayload().get("userId").toString());
            String email = claims.getPayload().get("email", String.class);
            String nickname = claims.getPayload().get("nickName", String.class);
            List<String> permissions = claims.getPayload().get("permissions", List.class);

            BaseContext.setUserIdThreadLocal(userId);
            BaseContext.setEmailThreadLocal(email);
            BaseContext.setNickNameThreadLocal(nickname);
            BaseContext.setPermissions(permissions);
            return true;
        } catch (Exception e) {
            response.setStatus(401);
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        BaseContext.clear();
    }
}
