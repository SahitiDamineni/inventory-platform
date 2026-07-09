package com.example.inventory.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.method.configuration.GlobalMethodSecurityConfiguration;

// PAIN POINT (second, distinct Security 5 -> 6 removal, separate from
// WebSecurityConfigurerAdapter above): GlobalMethodSecurityConfiguration and
// @EnableGlobalMethodSecurity are both removed in Spring Security 6. The
// replacement is the single annotation @EnableMethodSecurity on a plain
// (no-superclass) @Configuration class -- there is no method to override,
// the annotation alone activates @PreAuthorize/@PostAuthorize support.
//   - @EnableGlobalMethodSecurity(prePostEnabled = true) -> @EnableMethodSecurity
//   - extends GlobalMethodSecurityConfiguration          -> remove the superclass entirely
@Configuration
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class MethodSecurityConfig extends GlobalMethodSecurityConfiguration {
}
