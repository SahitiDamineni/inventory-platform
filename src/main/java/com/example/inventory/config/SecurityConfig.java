package com.example.inventory.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;

// PAIN POINT (Library rewrite: Spring Security 5 -> 6). WebSecurityConfigurerAdapter
// is REMOVED in Spring Security 6. Rewrite as a SecurityFilterChain @Bean with
// the lambda DSL, e.g.:
//   - extends WebSecurityConfigurerAdapter        -> no superclass; a @Bean method
//   - protected void configure(HttpSecurity http) -> SecurityFilterChain filterChain(HttpSecurity http)
//   - http.authorizeRequests().antMatchers(...)   -> http.authorizeHttpRequests().requestMatchers(...)
//   - end with: return http.build();
// Note: /services/** (SOAP) and /soap-services/** must remain permitted -- the
// SOAP endpoint has no auth of its own in this demo.
@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .authorizeRequests()
                .antMatchers("/api/**", "/h2-console/**", "/services/**",
                             "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                .anyRequest().authenticated()
            .and()
            .httpBasic();

        // Allow the H2 console to render in a frame.
        http.headers().frameOptions().disable();
    }
}
