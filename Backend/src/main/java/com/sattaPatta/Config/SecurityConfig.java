package com.sattaPatta.Config;

import com.sattaPatta.FIlters.JwtAuthenticationFilter;
import com.sattaPatta.Services.Security.CustomUserDetailsService;
import com.sattaPatta.Services.Security.OAuth2LoginSuccessHandler;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpMethod;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;


@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CustomUserDetailsService userDetailsService;
    private final OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler;

    @Value("${oauth.google.enabled:false}")
    private boolean googleOAuthEnabled;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/api/**")
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .logout(logout -> logout.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType("application/json");
                            response.getWriter().write("{\"message\":\"Unauthorized\"}");
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setContentType("application/json");
                            response.getWriter().write("{\"message\":\"Forbidden\"}");
                        })
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/public/mail/otp").permitAll()
                        /*
                         * PWA STATIC ROUTES DISABLED
                         * Uncomment this matcher later if manifest/service worker are
                         * re-enabled in layout.html.
                         *
                         * .requestMatchers("/manifest.json", "/sw.js", "/icons/**").permitAll()
                         */
                        .requestMatchers( "/css/**",
                                "/js/**").permitAll()
                        .requestMatchers("/api/products", "/api/items/*/quick-view").permitAll()
                        .requestMatchers("/api/admin/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                        .anyRequest().authenticated()
                );

        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain formSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/**")
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .authenticationProvider(authenticationProvider())
                        .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/account", "/account/**", "/shoping-cart", "/shoping-cart/**", "/donate", "/donations").authenticated()
                        .requestMatchers(
                                "/", "/login", "/register", "/verify-email", "/verify-phone",
                                "/forgot-password", "/verify-reset-otp", "/reset-password",
                                "/oauth/**", "/oauth2/**", "/login/oauth2/**",
                                "/css/**", "/js/**", "/images/**", "/fonts/**", "/vendor/**", "/fragments/**",
                                "/manifest.json", "/sw.js", "/icons/**",
                                "/product", "/product/**", "/product-detail", "/product-detail/**",
                                "/blog", "/blog.html", "/blog/**", "/blog-detail", "/blog-detail.html",
                                "/about", "/about/**",
                                "/contact", "/contact/**",
                                "/chatbot/message",
                                "/wallet/tokens/esewa/success", "/wallet/tokens/esewa/failure",
                                "/wallet/tokens/khalti/callback",
                                "/checkout/esewa/success", "/checkout/esewa/failure",
                                "/checkout/khalti/callback"
                        ).permitAll()
                        /*
                         * PWA STATIC ROUTES DISABLED
                         * Uncomment this matcher later when PWA is restored.
                         *
                         * .requestMatchers("/manifest.json", "/sw.js", "/icons/**").permitAll()
                         */
                        .requestMatchers(HttpMethod.GET, "/promocodes/**").permitAll()
                        .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) ->
                                response.sendRedirect("/login"))
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("phone")
                        .passwordParameter("password")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/", true)
                        .failureHandler((request, response, exception) -> {
                            String reason = exception instanceof DisabledException ? "unverified" : "invalid";
                            response.sendRedirect("/login?error=" + URLEncoder.encode(reason, StandardCharsets.UTF_8));
                        })
                        .permitAll()
                );

        if (googleOAuthEnabled) {
            http.oauth2Login(oauth -> oauth
                    .loginPage("/login")
                    .successHandler(oAuth2LoginSuccessHandler)
                    .failureUrl("/login?oauthError=true")
            );
        }

        http
                .rememberMe(remember -> remember
                        .rememberMeParameter("remember")
                        .key("sattaPattaRememberMeKey")
                        .tokenValiditySeconds(14 * 24 * 60 * 60)
                        .userDetailsService(userDetailsService)
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .deleteCookies("JSESSIONID", "remember-me")
                        .permitAll()
                );

        return http.build();
    }
}
