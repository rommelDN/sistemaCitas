package com.healthylife.config;

import com.healthylife.service.UserDetailServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.*;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collection;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .httpBasic(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(login -> login
                        .loginPage("/healthylife/login")
                        .defaultSuccessUrl("/healthylife")
                        .failureUrl("/healthylife/login?authentication_failed")
                        .permitAll()
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .successHandler(loginSuccessHandler())
                        .failureHandler(loginFailureHandler())
                )
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/css/**", "/img/**", "/svg/**", "/js/**","/healthylife").permitAll()
                        .requestMatchers("/healthylife/doctor/**").hasRole("DOCTOR")
                        .requestMatchers("/healthylife/asistente/**").hasRole("ASISTENTE")
                        .requestMatchers("/healthylife/paciente/**").hasRole("PACIENTE")
                        .requestMatchers("/healthylife/administrador/**").hasRole("ADMINISTRADOR")
                        .requestMatchers("/healthylife/login", "/healthylife/registro").anonymous()

                        // MUY IMPORTANTE
                        .anyRequest().permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/healthylife/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                )
                .addFilterBefore(new RedirectFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }


    @Bean
    UserDetailServiceImpl userDetailsService() {
        return new UserDetailServiceImpl();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    AuthenticationManager authenticationManager(
            AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public AuthenticationSuccessHandler loginSuccessHandler() {
        return new CustomAuthenticationSuccessHandler();
    }

    @Bean
    public AuthenticationFailureHandler loginFailureHandler() {
        return new SimpleUrlAuthenticationFailureHandler("/healthylife/login?error") {
            @Override
            public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException, ServletException {
                super.onAuthenticationFailure(request, response, exception);

                // Obtener el mensaje de error
                String errorMessage = exception.getMessage();

                // Imprimir el mensaje de error en System.out.println
                System.out.println("Authentication Failure: " + errorMessage);
            }
        };
    }

    public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

        @Override
        public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
            // Obtener el rol del usuario autenticado
            String role = obtainUserRole(authentication);

            // Realizar acciones según el rol
            if (role.equals("ROLE_DOCTOR")) {
                response.sendRedirect("/healthylife/doctor");
            } else if (role.equals("ROLE_ASISTENTE")) {
                response.sendRedirect("/healthylife/asistente");
            } else if (role.equals("ROLE_PACIENTE")) {
                response.sendRedirect("/healthylife/paciente");
            } else if(role.equals("ROLE_ADMINISTRADOR")) {
            	response.sendRedirect("/healthylife/administrador");
            }else {
                response.sendRedirect("/healthylife/login?rol_unknown");
            }
        }

        private String obtainUserRole(Authentication authentication) {
            // Obtener los roles del usuario autenticado
            Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
            String role;

            // Iterar por los roles y obtener el nombre del rol
            for (GrantedAuthority authority : authorities) {
                role = authority.getAuthority();
                return role;
            }

            return null;
        }
    }

    public class RedirectFilter extends OncePerRequestFilter {

        @Override
        protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication != null && authentication.isAuthenticated()
                    && (request.getRequestURI().equals("/healthylife/login") || request.getRequestURI().equals("/healthylife/registro"))) {
                // Usuario autenticado, redirigir a la página principal según el rol
                String role = obtainUserRole(authentication);

                if (role.equals("ROLE_DOCTOR")) {
                    response.sendRedirect("/healthylife/doctor");
                } else if (role.equals("ROLE_ASISTENTE")) {
                    response.sendRedirect("/healthylife/asistente");
                } else if (role.equals("ROLE_PACIENTE")) {
                    response.sendRedirect("/healthylife/paciente");
                }  else if(role.equals("ROLE_ADMINISTRADOR")) {
                	response.sendRedirect("/healthylife/administrador");
                }else {
                    response.sendRedirect("/healthylife"); // Redirigir a la página principal por defecto
                }

            } else {
                filterChain.doFilter(request, response);
            }
        }

        private String obtainUserRole(Authentication authentication) {
            Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
            String role;

            for (GrantedAuthority authority : authorities) {
                role = authority.getAuthority();
                return role;
            }

            return null;
        }
    }



}

