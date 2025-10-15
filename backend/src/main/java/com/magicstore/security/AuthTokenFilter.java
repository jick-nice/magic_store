package com.magicstore.security;

import java.io.IOException;
import java.util.Collections;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import com.magicstore.service.impl.UserDetailsServiceImpl;

import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class AuthTokenFilter extends OncePerRequestFilter {
    @Autowired
    private JwtTokenProvider jwtUtils;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    private static final Logger logger = LoggerFactory.getLogger(AuthTokenFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String requestPath = request.getRequestURI();
            String method = request.getMethod();
            
            // 打印请求信息
            logger.info("=== Request Details ===");
            logger.info("Method: {}", method);
            logger.info("URI: {}", requestPath);
            logger.info("Query String: {}", request.getQueryString());
            
            // 打印所有请求头
            Collections.list(request.getHeaderNames()).forEach(headerName -> 
                logger.info("Header - {}: {}", headerName, request.getHeader(headerName))
            );

            boolean isPublicPath = requestPath.contains("/auth/") ||
                    requestPath.contains("/products/") ||
                    (requestPath.contains("/second-hand-products/") && method.equals("GET")) ||
                    requestPath.contains("/avatars/") ||
                    requestPath.contains("/img/") ||
                    requestPath.contains("/address/region/") ||
                    requestPath.contains("/pay/notify") ||
                    (requestPath.contains("/missions") && method.equals("GET") && 
                     !requestPath.contains("/accept") &&  
                     !requestPath.contains("/my-published") && 
                     !requestPath.contains("/my-accepted"));
            logger.info("Is Public Path: {}", isPublicPath);
            if (isPublicPath) {
                logger.info("Allowing public path access");
                filterChain.doFilter(request, response);
                return;
            }
            String jwt = parseJwt(request);
            logger.info("JWT present: {}", jwt != null);
            if (jwt != null) {
                try {
                    if (jwtUtils.validateJwtToken(jwt)) {
                        String email = jwtUtils.getEmailFromToken(jwt);
                        logger.info("Valid token for user: {}", email);

                        UserDetails userDetails = userDetailsService.loadUserByUsername(email);
                        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities());
                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                } catch (ExpiredJwtException e) {
                    logger.error("Token已过期: {}", e.getMessage());
                    handleAuthError(response, HttpServletResponse.SC_UNAUTHORIZED, "Token已过期");
                    return;
                } catch (Exception e) {
                    logger.error("Token验证失败: {}", e.getMessage());
                    handleAuthError(response, HttpServletResponse.SC_UNAUTHORIZED, "无效的Token");
                    return;
                }
            }

            // 如果是需要认证的路径但没有有效token
            if (!isPublicPath && (jwt == null || !jwtUtils.validateJwtToken(jwt))) {
                handleAuthError(response, HttpServletResponse.SC_UNAUTHORIZED, "请先登录");
                return;
            }

            // 继续处理请求
            filterChain.doFilter(request, response);

        } catch (Exception e) {
            logger.error("认证过程发生错误: {}", e.getMessage());
            handleAuthError(response, HttpServletResponse.SC_UNAUTHORIZED, "认证失败");
        }
    }

    private String parseJwt(HttpServletRequest request) {
        String headerAuth = request.getHeader("Authorization");

        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
            return headerAuth.substring(7);
        }

        return null;
    }

    private void handleAuthError(HttpServletResponse response, int status, String message) throws IOException {
        if (!response.isCommitted()) {
            response.setStatus(status);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"message\":\"" + message + "\"}");
        }
    }
}
