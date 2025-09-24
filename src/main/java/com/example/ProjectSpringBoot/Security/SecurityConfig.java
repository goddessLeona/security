package com.example.ProjectSpringBoot.Security;

import com.example.ProjectSpringBoot.CustomErrorController;
import jakarta.servlet.DispatcherType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;

import java.nio.file.AccessDeniedException;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private static final Logger logger = LoggerFactory.getLogger(SecurityConfig.class);

    private final CustomerUserDetailsService userDetailsService;
    private final CustomAuthenticationSuccessHandler successHandler;
    private final CustomAuthenticationFailureHandler failureHandler;
    private final LoginAttemptFilter loginAttemptFilter;
    private final LogoutSuccessHandler logoutSuccessHandler;

    public SecurityConfig(CustomerUserDetailsService userDetailsService, CustomAuthenticationSuccessHandler successHandler, CustomAuthenticationFailureHandler failureHandler, LoginAttemptFilter loginAttemptFilter, LogoutSuccessHandler logoutSuccessHandler) {
        this.userDetailsService = userDetailsService;
        this.successHandler = successHandler;
        this.failureHandler = failureHandler;
        this.loginAttemptFilter = loginAttemptFilter;
        this.logoutSuccessHandler = logoutSuccessHandler;
    }


    @Bean
    public SecurityFilterChain filterChain (HttpSecurity http) throws Exception {

        http
                .headers(headers -> headers
                        // hindrar att sidan bäddas in i <iframe> på ett annat domän (skydar mot cklickjacking)
                        .frameOptions(frameOptions -> frameOptions.sameOrigin()))
                

                .exceptionHandling(exception -> exception
                        .accessDeniedHandler(accessDeniedHandler())) //403

                .cors(Customizer.withDefaults())

                .authorizeHttpRequests(authz -> authz
                        .requestMatchers(  "/users/addNewUser","/","/search/city/{city}", "index.html",
                                "/csrf-token", "/css/**","/js/**","/images/**","/error","/error/**").permitAll()

                        .requestMatchers("/adminDash.html","/users/all").hasRole("ADMIN")

                        .requestMatchers("/dash.html","/users/me", "/users/my-plants","/users/me-upload-plant",
                                "/search/byplantname2/{plantName}","/exchange/offer", "/exchange/reply", "/exchange/userOffers/{userName}",
                                "/users/all2", "/search/username/{username}").hasRole("USER")

                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        //.anyRequest().denyAll()
                        .anyRequest().permitAll()
                )


                .securityMatcher("/**")

                .formLogin(form->form
                        .loginPage("/index.html")
                        .loginProcessingUrl("/login")
                        .successHandler(successHandler)
                        .failureHandler(failureHandler)
                        //.failureUrl("/index.html?error=true")
                        .permitAll()
                )
                .addFilterBefore(loginAttemptFilter, UsernamePasswordAuthenticationFilter.class)

                .logout(logout->logout
                        .logoutUrl("/logout")
                        .logoutSuccessHandler(logoutSuccessHandler)
                        .logoutSuccessUrl("/index.html?logout=true")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                        .maximumSessions(1)
                        .maxSessionsPreventsLogin(false)
                        .sessionRegistry(sessionRegistry())
                );

        return http
                .userDetailsService(userDetailsService)
                .build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception{
        return configuration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    @Bean
    public AccessDeniedHandler accessDeniedHandler(){
        return((request, response, accessDeniedException) -> {
            logger.warn("event=access_denied status 403 ip={} uri={}",
                    request.getRemoteAddr(),
                    request.getRequestURI());
            response.sendRedirect("/error/403.html");
        });
    }

}
