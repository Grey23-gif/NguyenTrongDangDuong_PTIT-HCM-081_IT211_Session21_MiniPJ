package com.rikkei.minipj.security;

import com.rikkei.minipj.entity.*;
import com.rikkei.minipj.repository.*;
import com.rikkei.minipj.service.*;

import com.rikkei.minipj.service.TokenService;
import com.rikkei.minipj.entity.TokenType;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtService jwtService;
    private final TokenService tokenService;
    private final CustomUserDetailsService userDetailsService;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            TokenService tokenService,
            CustomUserDetailsService userDetailsService
    ) {
        this.jwtService = jwtService;
        this.tokenService = tokenService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String token = resolveBearerToken(request);
        if (token == null) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            Claims claims = jwtService.parseClaims(token);
            String tokenId = claims.getId();
            String tokenType = claims.get("type", String.class);

            if (!TokenType.ACCESS.name().equals(tokenType)) {
                SecurityErrorWriter.write(response, HttpStatus.UNAUTHORIZED, "Token gửi lên không phải access token", request.getRequestURI());
                return;
            }
            if (!tokenService.isActive(tokenId, TokenType.ACCESS)) {
                log.info("Access token {} đã bị thu hồi hoặc không còn hiệu lực", tokenId);
                SecurityErrorWriter.write(response, HttpStatus.UNAUTHORIZED, "Access token đã bị thu hồi hoặc không còn hiệu lực", request.getRequestURI());
                return;
            }

            UserDetails userDetails = userDetailsService.loadUserByUsername(claims.getSubject());
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    userDetails,
                    null,
                    userDetails.getAuthorities()
            );
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
            filterChain.doFilter(request, response);
        } catch (ExpiredJwtException ex) {
            log.info("Access token đã hết hạn khi gọi {}", request.getRequestURI());
            SecurityErrorWriter.write(response, HttpStatus.UNAUTHORIZED, "Access token đã hết hạn, vui lòng dùng refresh token để cấp token mới", request.getRequestURI());
        } catch (JwtException | IllegalArgumentException ex) {
            log.info("Access token không hợp lệ khi gọi {}: {}", request.getRequestURI(), ex.getMessage());
            SecurityErrorWriter.write(response, HttpStatus.UNAUTHORIZED, "Access token không hợp lệ", request.getRequestURI());
        }
    }

    private String resolveBearerToken(HttpServletRequest request) {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return null;
        }
        return authorization.substring(7);
    }
}
