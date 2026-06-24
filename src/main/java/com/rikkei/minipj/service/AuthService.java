package com.rikkei.minipj.service;

import com.rikkei.minipj.entity.*;
import com.rikkei.minipj.repository.*;

import com.rikkei.minipj.dto.response.AuthResponse;
import com.rikkei.minipj.dto.request.LoginRequest;
import com.rikkei.minipj.dto.request.RefreshTokenRequest;
import com.rikkei.minipj.exception.AppException;
import com.rikkei.minipj.security.JwtService;
import com.rikkei.minipj.security.JwtService.GeneratedToken;
import com.rikkei.minipj.entity.UserAccount;
import com.rikkei.minipj.repository.UserRepository;
import com.rikkei.minipj.dto.response.UserResponse;
import com.rikkei.minipj.mapper.UserMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final TokenService tokenService;

    public AuthService(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            JwtService jwtService,
            TokenService tokenService
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.tokenService = tokenService;
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );
        UserAccount user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new AppException(HttpStatus.UNAUTHORIZED, "Thông tin đăng nhập không hợp lệ"));
        if (!user.isEnabled()) {
            throw new AppException(HttpStatus.UNAUTHORIZED, "Tài khoản đã bị vô hiệu hóa");
        }
        GeneratedToken accessToken = jwtService.generateAccessToken(user);
        GeneratedToken refreshToken = jwtService.generateRefreshToken(user);
        tokenService.saveToken(user, accessToken.tokenId(), TokenType.ACCESS, accessToken.expiresAt());
        tokenService.saveToken(user, refreshToken.tokenId(), TokenType.REFRESH, refreshToken.expiresAt());
        log.info("Đăng nhập thành công cho tài khoản {} với vai trò {}", user.getUsername(), user.getRole());
        return toAuthResponse(user, accessToken, refreshToken.value(), refreshToken.expiresAt());
    }

    public AuthResponse refresh(RefreshTokenRequest request) {
        Claims claims = parseOrUnauthorized(request.refreshToken(), "Refresh token không hợp lệ hoặc đã hết hạn");
        if (!TokenType.REFRESH.name().equals(claims.get("type", String.class))) {
            throw new AppException(HttpStatus.UNAUTHORIZED, "Token gửi lên không phải refresh token");
        }
        if (!tokenService.isActive(claims.getId(), TokenType.REFRESH)) {
            throw new AppException(HttpStatus.UNAUTHORIZED, "Refresh token đã bị thu hồi hoặc không còn hiệu lực");
        }
        UserAccount user = userRepository.findByUsername(claims.getSubject())
                .orElseThrow(() -> new AppException(HttpStatus.UNAUTHORIZED, "Tài khoản không còn tồn tại"));
        if (!user.isEnabled()) {
            throw new AppException(HttpStatus.UNAUTHORIZED, "Tài khoản đã bị vô hiệu hóa");
        }
        GeneratedToken newAccessToken = jwtService.generateAccessToken(user);
        tokenService.saveToken(user, newAccessToken.tokenId(), TokenType.ACCESS, newAccessToken.expiresAt());
        log.info("Cấp access token mới thành công cho tài khoản {}", user.getUsername());
        return toAuthResponse(user, newAccessToken, request.refreshToken(), claims.getExpiration().toInstant());
    }

    public void logout(String accessToken, String refreshToken) {
        if (accessToken != null) {
            Claims accessClaims = jwtService.parseClaimsAllowExpired(accessToken);
            tokenService.revoke(accessClaims.getId(), TokenType.ACCESS, "Người dùng đăng xuất");
            log.info("Người dùng {} đã thu hồi access token khi đăng xuất", accessClaims.getSubject());
        }
        if (refreshToken != null && !refreshToken.isBlank()) {
            Claims refreshClaims = jwtService.parseClaimsAllowExpired(refreshToken);
            tokenService.revoke(refreshClaims.getId(), TokenType.REFRESH, "Người dùng đăng xuất");
            log.info("Người dùng {} đã thu hồi refresh token khi đăng xuất", refreshClaims.getSubject());
        }
    }

    private Claims parseOrUnauthorized(String token, String message) {
        try {
            return jwtService.parseClaims(token);
        } catch (ExpiredJwtException ex) {
            throw new AppException(HttpStatus.UNAUTHORIZED, "Refresh token đã hết hạn");
        } catch (JwtException | IllegalArgumentException ex) {
            throw new AppException(HttpStatus.UNAUTHORIZED, message);
        }
    }

    private AuthResponse toAuthResponse(UserAccount user, GeneratedToken accessToken, String refreshToken, java.time.Instant refreshExpiresAt) {
        UserResponse userResponse = UserMapper.toResponse(user);
        return new AuthResponse(
                "Bearer",
                accessToken.value(),
                accessToken.expiresAt(),
                refreshToken,
                refreshExpiresAt,
                userResponse
        );
    }
}
