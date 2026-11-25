package online_shop.service;

import online_shop.Entity.UserEntity;
import online_shop.reposiroty.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.ResourceBundle;

@Service
public class CurrentUserService {

    private static final ResourceBundle bundle =
            ResourceBundle.getBundle(
                    "messages",
                    Locale.forLanguageTag("fa")
            );

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserEntity getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getPrincipal() == null
                || !(authentication.getPrincipal() instanceof String)) {

            throw new IllegalStateException(
                    bundle.getString("auth.user.not.authenticated")
            );
        }

        String username = (String) authentication.getPrincipal();

        return userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalStateException(
                                bundle.getString("auth.user.not.found"))
                );
    }
}

