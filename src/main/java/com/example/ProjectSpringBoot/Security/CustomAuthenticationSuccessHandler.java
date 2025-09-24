package com.example.ProjectSpringBoot.Security;

import com.example.ProjectSpringBoot.Controller.UsersController;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.DeferredImportSelector;
import org.springframework.security.config.core.GrantedAuthorityDefaults;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Collection;
import java.util.List;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private static final Logger logger = LoggerFactory.getLogger(CustomAuthenticationSuccessHandler.class);
    private final LoginAttemptService loginAttemptService;

    public CustomAuthenticationSuccessHandler(LoginAttemptService loginAttemptService) {
        this.loginAttemptService = loginAttemptService;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication)
            throws IOException, ServletException {

        String ip = request.getRemoteAddr();
        loginAttemptService.loginSucceeded(ip);
        String username = authentication.getName();

        //get all roles
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

        List<String> roles = authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        for (GrantedAuthority authority : authorities) {
            if (authority.getAuthority().equals("ROLE_ADMIN")) {

                //logger.info("User {} logged in successfuly with role: {}",username,roles);
                logger.info("event=login_success user={} role={} ip={}",
                        username,
                        roles,
                        request.getRemoteAddr());

                response.sendRedirect("/adminDash.html");
                return;
            } else if (authority.getAuthority().equals("ROLE_USER")) {

                logger.info("event=login_success user={} role={} ip={}",
                        username,
                        roles,
                        request.getRemoteAddr());

                response.sendRedirect("/dash.html");
                return;
            }
        }

        response.sendRedirect("/index.html?error=true");
    }
}
