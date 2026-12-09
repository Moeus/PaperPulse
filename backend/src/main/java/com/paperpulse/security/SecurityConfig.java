package com.paperpulse.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.paperpulse.common.response.ApiResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {
  @Bean
  PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwt, ObjectMapper json)
      throws Exception {
    return http.csrf(csrf -> csrf.disable())
        .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(
            a ->
                a.requestMatchers(
                        "/actuator/health",
                        "/v3/api-docs/**",
                        "/swagger-ui/**",
                        "/api/v1/auth/**",
                        "/api/v1/push-subscriptions/public-key")
                    .permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/papers/**")
                    .permitAll()
                    .anyRequest()
                    .authenticated())
        .exceptionHandling(
            errors ->
                errors
                    .authenticationEntryPoint(
                        (request, response, ex) -> {
                          response.setStatus(401);
                          response.setContentType("application/json;charset=UTF-8");
                          json.writeValue(
                              response.getWriter(), ApiResponse.error(401, "Unauthorized"));
                        })
                    .accessDeniedHandler(
                        (request, response, ex) -> {
                          response.setStatus(403);
                          response.setContentType("application/json;charset=UTF-8");
                          json.writeValue(
                              response.getWriter(), ApiResponse.error(403, "Forbidden"));
                        }))
        .addFilterBefore(new JwtFilter(jwt), UsernamePasswordAuthenticationFilter.class)
        .build();
  }
}
