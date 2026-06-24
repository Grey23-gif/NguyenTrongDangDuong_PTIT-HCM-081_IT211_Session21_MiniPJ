package com.rikkei.minipj.service;

import com.rikkei.minipj.entity.*;
import com.rikkei.minipj.repository.*;

import com.rikkei.minipj.entity.UserAccount;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TokenService {
    private static final Logger log = LoggerFactory.getLogger(TokenService.class);

    private final TokenRepository tokenRepository;

    public TokenService(TokenRepository tokenRepository) {
        this.tokenRepository = tokenRepository;
    }

    public void saveToken(UserAccount user, String tokenId, TokenType tokenType, Instant expiresAt) {
        tokenRepository.save(new TokenRecord(tokenId, tokenType, user, expiresAt));
        log.info("Đã lưu {} token cho tài khoản {} tới thời điểm {}", tokenType, user.getUsername(), expiresAt);
    }

    @Transactional(readOnly = true)
    public boolean isActive(String tokenId, TokenType tokenType) {
        return tokenRepository.findByTokenIdAndTokenType(tokenId, tokenType)
                .map(token -> token.isActive(Instant.now()))
                .orElse(false);
    }

    public void revoke(String tokenId, TokenType tokenType, String reason) {
        tokenRepository.findByTokenIdAndTokenType(tokenId, tokenType)
                .ifPresent(token -> {
                    token.revoke(reason);
                    log.info("Đã thu hồi {} token {}. Lý do: {}", tokenType, tokenId, reason);
                });
    }

    public void revokeAllByUser(UserAccount user, String reason) {
        tokenRepository.findByUserAndRevokedAtIsNull(user).stream()
                .filter(token -> token.getExpiresAt().isAfter(Instant.now()))
                .forEach(token -> token.revoke(reason));
        log.info("Đã thu hồi toàn bộ token còn hiệu lực của tài khoản {}. Lý do: {}", user.getUsername(), reason);
    }
}
