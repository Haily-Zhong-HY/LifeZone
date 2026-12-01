/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.lifezone.config;

import com.mycompany.lifezone.util.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpMethod;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration      // marks this as a config class
@EnableWebSecurity  // turns on Spring Security
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;   // custom filter that checks JWT
    private final UserDetailsService userDetailsService;    // loads user from DB

    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter, UserDetailsService userDetailsService) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())   // no CSRF, use JWT (stateless)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/post").permitAll() // anyone can list posts
                        .requestMatchers("/api/user/login", "/api/user/register").permitAll() // login/register open
                        .requestMatchers(HttpMethod.GET, "/api/post/{id}").permitAll()  // anyone can view one post
                        .requestMatchers("/uploads/**").permitAll()   // static uploads are public
                        .requestMatchers("/api/upload").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/user/getQuestion").permitAll()
                        .anyRequest().authenticated()   // everything else needs login
                )
                
                // Distinguish between 401 (not logged in) and 403 (no permission)
                .exceptionHandling(exception -> exception
                       // no/invalid token -> 401, tell user to log in
                       .authenticationEntryPoint((request, response, authException) -> {
                           response.setContentType("application/json;charset=UTF-8");
                           response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                           response.getWriter().write("{\"msg\":\"Please login first\"}");
                         })
                       // logged in but not allowed -> 403
                       .accessDeniedHandler((request, response, accessDeniedException) -> {
                           response.setContentType("application/json;charset=UTF-8");
                           response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                           response.getWriter().write("{\"msg\":\"No permission\"}");
                         })
                )
                
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)  // no session, each request carries token
                )
                .authenticationProvider(daoAuthenticationProvider())  // use our user/password check
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class); // run JWT filter early

        return http.build();
    }

    // skip security for static html, css, js
    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return web -> web.ignoring()
                .requestMatchers(
                        "/auth/**",   // auth pages
                        "/post/**",   // post pages
                        "/*.css",
                        "/*.js"
                );
    }

    // checks username + encrypted password against DB
    @Bean
    public DaoAuthenticationProvider daoAuthenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();  // BCrypt for password hashing
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();  // used at login time
    }
}