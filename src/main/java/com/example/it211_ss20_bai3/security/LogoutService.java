package com.example.it211_ss20_bai3.security;

import com.example.it211_ss20_bai3.repository.UserTokenRepository;
import com.example.it211_ss20_bai3.repository.AppUserRepository;
import com.example.it211_ss20_bai3.entity.UserToken;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LogoutService implements LogoutHandler {

    private final UserTokenRepository tokenRepository;
    private final AppUserRepository userRepository;

    @Override
    public void logout(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) {
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return;
        }
        jwt = authHeader.substring(7);
        
        if (authentication != null) {
            String username = authentication.getName();
            userRepository.findByUsername(username).ifPresent(user -> {
                List<UserToken> validUserTokens = tokenRepository.findAllValidTokensByUser(user.getId());
                if (!validUserTokens.isEmpty()) {
                    validUserTokens.forEach(token -> {
                        token.setExpired(true);
                        token.setRevoked(true);
                    });
                    tokenRepository.saveAll(validUserTokens);
                }
            });
        }
    }
}
