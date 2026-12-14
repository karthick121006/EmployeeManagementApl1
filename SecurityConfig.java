package com.example.employeemanagementapi.config;
import com.example.employeemanagementapi.exception.RestAuthenticationEntryPoint;
import com.example.employeemanagementapi.exception.RestAccessDeniedHandler;
import com.example.employeemanagementapi.security.JwtAuthenticationFilter;
import com.example.employeemanagementapi.security.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration @EnableWebSecurity
public class SecurityConfig {
 private final JwtAuthenticationFilter jwtFilter; private final CustomUserDetailsService userDetailsService; private final RestAuthenticationEntryPoint entryPoint; private final RestAccessDeniedHandler deniedHandler;
 public SecurityConfig(JwtAuthenticationFilter jwtFilter,CustomUserDetailsService userDetailsService,RestAuthenticationEntryPoint entryPoint,RestAccessDeniedHandler deniedHandler){this.jwtFilter=jwtFilter;this.userDetailsService=userDetailsService;this.entryPoint=entryPoint;this.deniedHandler=deniedHandler;}
 @Bean public SecurityFilterChain securityFilterChain(HttpSecurity http)throws Exception{
  return http.csrf(csrf->csrf.disable()).formLogin(form->form.disable()).httpBasic(basic->basic.disable())
   .sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   .exceptionHandling(ex->ex.authenticationEntryPoint(entryPoint).accessDeniedHandler(deniedHandler))
   .authorizeHttpRequests(auth->auth.requestMatchers("/api/auth/**", "/", "/index.html", "/favicon.ico", "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll().requestMatchers("/error").permitAll()
    .requestMatchers("/api/admin/**").hasRole("ADMIN").requestMatchers(HttpMethod.GET,"/api/employees/**","/api/departments/**").hasAnyRole("USER","ADMIN")
    .requestMatchers("/api/employees/**","/api/departments/**").hasRole("ADMIN").anyRequest().authenticated())
   .authenticationProvider(authenticationProvider()).addFilterBefore(jwtFilter,UsernamePasswordAuthenticationFilter.class).build();
 }
 @Bean public AuthenticationProvider authenticationProvider(){DaoAuthenticationProvider provider=new DaoAuthenticationProvider();provider.setUserDetailsService(userDetailsService);provider.setPasswordEncoder(passwordEncoder());return provider;}
 @Bean public PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
 @Bean public AuthenticationManager authenticationManager(AuthenticationConfiguration config)throws Exception{return config.getAuthenticationManager();}
}
