package com.khalidlatif.banking.config;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;import java.nio.charset.StandardCharsets;import java.security.MessageDigest;import java.util.List;
/** Demo API-key security. Production banking would use OAuth2/JWT, mTLS and per-customer authorisation. */
@Configuration public class SecurityConfig {
 @Value("${banking.api-key}") String apiKey;
 @Bean SecurityFilterChain chain(HttpSecurity http) throws Exception {
  return http.csrf(c->c.disable()).exceptionHandling(e->e.authenticationEntryPoint((r,s2,x)->s2.sendError(401))).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   .authorizeHttpRequests(a->a.requestMatchers("/swagger-ui/**","/swagger-ui.html","/v3/api-docs/**","/actuator/health","/actuator/info").permitAll().anyRequest().authenticated())
   .addFilterBefore(new ApiKeyFilter(apiKey),UsernamePasswordAuthenticationFilter.class).build();
 }
 static class ApiKeyFilter extends OncePerRequestFilter {
  final String key; ApiKeyFilter(String k){key=k;}
  protected void doFilterInternal(HttpServletRequest r,HttpServletResponse s,FilterChain c) throws ServletException,IOException {
   String p=r.getHeader("X-API-Key");
   if(p!=null&&MessageDigest.isEqual(p.getBytes(StandardCharsets.UTF_8),key.getBytes(StandardCharsets.UTF_8)))
    SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("api-client",null,List.of(new SimpleGrantedAuthority("ROLE_API"))));
   c.doFilter(r,s);
  }
 }
}
