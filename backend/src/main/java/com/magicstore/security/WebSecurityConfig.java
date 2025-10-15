package com.magicstore.security;

import java.util.Arrays;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    @Autowired
    private AuthTokenFilter authTokenFilter;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList(
                "http://localhost:8080",
                "http://127.0.0.1:8080",
                "http://localhost:5173",    // 添加 Vite 默认端口
                "http://127.0.0.1:5173"     // 添加 Vite 默认端口
        ));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList(
                "Authorization",
                "Content-Type",
                "Accept",
                "X-Requested-With",
                "Origin",
                "Access-Control-Request-Method",
                "Access-Control-Request-Headers"
        ));
        configuration.setExposedHeaders(Arrays.asList("Authorization"));
        configuration.setAllowCredentials(true);  // 改为 true，允许携带凭证
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> {
                    auth
                            .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.OPTIONS, "/**")).permitAll()
                            // 公开接口
                            .requestMatchers(AntPathRequestMatcher.antMatcher("/products/**")).permitAll()
                            .requestMatchers(
                                    AntPathRequestMatcher.antMatcher(HttpMethod.GET, "/second-hand-products/**"))
                            .permitAll()
                            .requestMatchers(AntPathRequestMatcher.antMatcher("/avatars/**")).permitAll()
                            .requestMatchers(AntPathRequestMatcher.antMatcher("/img/**")).permitAll()
                            .requestMatchers(AntPathRequestMatcher.antMatcher("/auth/**")).permitAll()
                            .requestMatchers(AntPathRequestMatcher.antMatcher("/address/region/**")).permitAll()
                            .requestMatchers(AntPathRequestMatcher.antMatcher("/pay/notify")).permitAll()
                            .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, "/missions")).permitAll()
                            .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, "/missions/search")).permitAll()
                            .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, "/missions")).authenticated()
                            .requestMatchers(AntPathRequestMatcher.antMatcher("/missions/**")).authenticated()
                            // 需要认证的接口
                            .requestMatchers(AntPathRequestMatcher.antMatcher("/cart/**")).authenticated()
                            .requestMatchers(AntPathRequestMatcher.antMatcher("/pay/create")).authenticated()
                            .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, "/user/profile"))
                            .authenticated()
                            .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, "/user/upload-avatar"))
                            .authenticated()
                            .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, "/auth/upload-img"))
                            .authenticated()
                            .requestMatchers(AntPathRequestMatcher.antMatcher("/pay/orders/**")).authenticated()
                            .requestMatchers(AntPathRequestMatcher.antMatcher("/pay/orders")).authenticated()
                            .requestMatchers(AntPathRequestMatcher.antMatcher("/orders/**")).authenticated()
                            .anyRequest().authenticated();
                })
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(authTokenFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

}
