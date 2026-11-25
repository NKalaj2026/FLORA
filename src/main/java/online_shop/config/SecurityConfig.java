package online_shop.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;


@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CustomAccessDeniedHandler customAccessDeniedHandler;
    private final CustomAuthenticationEntryPoint customAuthenticationEntryPoint;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            CustomAccessDeniedHandler customAccessDeniedHandler,
            CustomAuthenticationEntryPoint customAuthenticationEntryPoint) {

        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.customAccessDeniedHandler = customAccessDeniedHandler;
        this.customAuthenticationEntryPoint = customAuthenticationEntryPoint;
    }


    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(
            JwtAuthenticationFilter filter) {

        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);

        return registration;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(customAuthenticationEntryPoint)
                        .accessDeniedHandler(customAccessDeniedHandler)
                )

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth

                        // ثبت‌نام و ورود برای همه آزاد است
                        .requestMatchers(
                                "/users/register",
                                "/users/login"
                        ).permitAll()

                        .requestMatchers(HttpMethod.GET, "/images/**").permitAll()

                        // مشاهده محصولات برای هر سه نقش
                        .requestMatchers(HttpMethod.GET, "/products/**")
                        .hasAnyRole("CUSTOMER", "STAFF", "ADMIN")

                        // افزودن محصول
                        .requestMatchers(HttpMethod.POST, "/products/**")
                        .hasAnyRole("STAFF", "ADMIN")

                        // ویرایش محصول
                        .requestMatchers(HttpMethod.PUT, "/products/**")
                        .hasAnyRole("STAFF", "ADMIN")

                        // حذف محصول
                        .requestMatchers(HttpMethod.DELETE, "/products/**")
                        .hasAnyRole("STAFF", "ADMIN")

                        .requestMatchers("/users/*/addresses", "/users/*/addresses/**")
                        .hasAnyRole("CUSTOMER", "ADMIN")

                        // مدیریت کاربران فقط برای مدیر
                        .requestMatchers("/users/**")
                        .hasRole("ADMIN")

                        // ZarinPal callback is publicly accessible
                        .requestMatchers(HttpMethod.GET, "/payments/zarinpal/callback")
                        .permitAll()

                        // سبد خرید فقط برای کاربران دارای نقش معتبر
                        .requestMatchers("/payments/**")
                        .hasAnyRole("CUSTOMER", "ADMIN")

                        // سبد خرید فقط برای کاربران دارای نقش معتبر
                        .requestMatchers("/carts/**")
                        .hasAnyRole("CUSTOMER", "STAFF", "ADMIN")

                        .requestMatchers(HttpMethod.POST, "/orders/users/**")
                        .hasAnyRole("CUSTOMER", "ADMIN")

                        // تغییر وضعیت سفارش فقط برای کارکنان و مدیر
                        // تغییر وضعیت سفارش برای مشتری، کارکنان و مدیر
                        .requestMatchers(HttpMethod.PATCH, "/orders/*/status")
                        .hasAnyRole("CUSTOMER", "STAFF", "ADMIN")

                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // سایر مسیرها نیازمند احراز هویت هستند
                        .anyRequest().authenticated()

                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}






