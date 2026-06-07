package com.example.it211_ss20_bai3.service;

import com.example.it211_ss20_bai3.dto.AuthResponse;
import com.example.it211_ss20_bai3.dto.LoginRequest;
import com.example.it211_ss20_bai3.dto.RefreshTokenRequest;
import com.example.it211_ss20_bai3.entity.AppUser;
import com.example.it211_ss20_bai3.entity.UserToken;
import com.example.it211_ss20_bai3.repository.AppUserRepository;
import com.example.it211_ss20_bai3.repository.UserTokenRepository;
import com.example.it211_ss20_bai3.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepository userRepository;
    private final UserTokenRepository tokenRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );
        AppUser user = userRepository.findByUsername(request.getUsername())
                .orElseThrow();
        UserDetails userDetails = new User(user.getUsername(), user.getPassword(), new ArrayList<>());
        String jwtToken = jwtService.generateToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);
        revokeAllUserTokens(user);
        saveUserToken(user, refreshToken);
        return AuthResponse.builder()
                .access_token(jwtToken)
                .refresh_token(refreshToken)
                .build();
    }

    private void saveUserToken(AppUser user, String refreshToken) {
        UserToken token = UserToken.builder()
                .user(user)
                .refreshToken(refreshToken)
                .isExpired(false)
                .isRevoked(false)
                .build();
        tokenRepository.save(token);
    }

    private void revokeAllUserTokens(AppUser user) {
        List<UserToken> validUserTokens = tokenRepository.findAllValidTokensByUser(user.getId());
        if (validUserTokens.isEmpty())
            return;
        validUserTokens.forEach(token -> {
            token.setExpired(true);
            token.setRevoked(true);
        });
        tokenRepository.saveAll(validUserTokens);
    }

    public AuthResponse refreshToken(RefreshTokenRequest request) {
        final String refreshToken = request.getRefreshToken();
        final String username = jwtService.extractUsername(refreshToken);
        if (username != null) {
            AppUser user = this.userRepository.findByUsername(username)
                    .orElseThrow();
            UserDetails userDetails = new User(user.getUsername(), user.getPassword(), new ArrayList<>());
            
            // Requirement: Kiểm tra token trong DB: phải tồn tại, chưa hết hạn và is_revoked = false
            UserToken storedToken = tokenRepository.findByRefreshToken(refreshToken)
                    .orElseThrow(() -> new RuntimeException("Token not found"));
            
            if (jwtService.isTokenValid(refreshToken, userDetails) && !storedToken.isRevoked() && !storedToken.isExpired()) {
                String accessToken = jwtService.generateToken(userDetails);
                return AuthResponse.builder()
                        .access_token(accessToken)
                        .refresh_token(refreshToken)
                        .build();
            }
        }
        throw new RuntimeException("Invalid Refresh Token");
    }

    // Helper for seeding
    public void register(AppUser user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);
    }
}
