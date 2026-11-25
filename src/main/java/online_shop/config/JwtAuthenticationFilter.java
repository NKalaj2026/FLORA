package online_shop.config;

import online_shop.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;
import online_shop.Entity.UserEntity;
import online_shop.Entity.RoleEntity;
import online_shop.reposiroty.UserRepository;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import java.io.IOException;

import org.springframework.stereotype.Component;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {


    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserRepository userRepository) {

        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        // 1. بررسی وجود توکن در درخواست
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. استخراج توکن
        String token = authHeader.substring(7);

        // 3. بررسی اعتبار توکن
        if (jwtService.isTokenValid(token)
                && SecurityContextHolder.getContext()
                .getAuthentication() == null) {

            // 4. استخراج نام کاربری از توکن
            String username = jwtService.extractUsername(token);

            // 5. دریافت کاربر و نقش‌های او از دیتابیس
            UserEntity user = userRepository
                    .findByUsername(username)
                    .orElse(null);

            if (user != null) {

                // 6. تبدیل نقش‌ها به مجوزهای Spring Security
                List<SimpleGrantedAuthority> authorities =
                        user.getRoles().stream()
                                .map(RoleEntity::getRoleName)
                                .map(roleName ->
                                        roleName.startsWith("ROLE_")
                                                ? roleName
                                                : "ROLE_" + roleName)
                                .map(SimpleGrantedAuthority::new)
                                .toList();

                // 7. ساخت اطلاعات احراز هویت
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                username,
                                null,
                                authorities
                        );

                // 8. ثبت جزئیات درخواست
                authentication.setDetails(
                        new WebAuthenticationDetailsSource()
                                .buildDetails(request)
                );

                // 9. ثبت کاربر احراز هویت‌شده
                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);
            }
        }

        // 10. ادامه زنجیره فیلترها
        filterChain.doFilter(request, response);
    }
}





