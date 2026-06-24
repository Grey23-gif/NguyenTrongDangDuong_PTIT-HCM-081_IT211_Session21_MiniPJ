package com.rikkei.minipj.repository;

import com.rikkei.minipj.entity.*;

import com.rikkei.minipj.entity.UserAccount;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TokenRepository extends JpaRepository<TokenRecord, Long> {
    Optional<TokenRecord> findByTokenIdAndTokenType(String tokenId, TokenType tokenType);

    List<TokenRecord> findByUserAndRevokedAtIsNull(UserAccount user);
}
