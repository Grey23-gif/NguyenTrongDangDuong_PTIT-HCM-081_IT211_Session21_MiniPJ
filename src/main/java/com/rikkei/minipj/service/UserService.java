package com.rikkei.minipj.service;

import com.rikkei.minipj.entity.*;
import com.rikkei.minipj.repository.*;

import com.rikkei.minipj.service.TokenService;
import com.rikkei.minipj.exception.BadRequestException;
import com.rikkei.minipj.exception.ResourceNotFoundException;
import com.rikkei.minipj.dto.request.UserCreateRequest;
import com.rikkei.minipj.dto.response.UserResponse;
import com.rikkei.minipj.dto.request.UserUpdateRequest;
import com.rikkei.minipj.mapper.UserMapper;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepository.findAll().stream()
                .map(UserMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        return UserMapper.toResponse(getAccount(id));
    }

    public UserResponse create(UserCreateRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new BadRequestException("Tên đăng nhập đã tồn tại");
        }
        UserAccount user = new UserAccount(
                request.username().trim(),
                passwordEncoder.encode(request.password()),
                request.fullName().trim(),
                request.role()
        );
        if (request.enabled() != null) {
            user.setEnabled(request.enabled());
        }
        UserAccount saved = userRepository.save(user);
        log.info("ADMIN đã tạo tài khoản {} với vai trò {}", saved.getUsername(), saved.getRole());
        return UserMapper.toResponse(saved);
    }

    public UserResponse update(Long id, UserUpdateRequest request) {
        UserAccount user = getAccount(id);
        if (StringUtils.hasText(request.fullName())) {
            user.setFullName(request.fullName().trim());
        }
        if (StringUtils.hasText(request.password())) {
            user.setPassword(passwordEncoder.encode(request.password()));
            tokenService.revokeAllByUser(user, "Đổi mật khẩu nên thu hồi toàn bộ token cũ");
        }
        if (request.role() != null) {
            user.setRole(request.role());
            tokenService.revokeAllByUser(user, "Đổi vai trò nên thu hồi toàn bộ token cũ");
        }
        if (request.enabled() != null) {
            user.setEnabled(request.enabled());
            if (!request.enabled()) {
                tokenService.revokeAllByUser(user, "ADMIN vô hiệu hóa tài khoản");
            }
        }
        log.info("ADMIN đã cập nhật tài khoản {}", user.getUsername());
        return UserMapper.toResponse(user);
    }

    public void disable(Long id) {
        UserAccount user = getAccount(id);
        user.setEnabled(false);
        tokenService.revokeAllByUser(user, "ADMIN xóa/vô hiệu hóa tài khoản");
        log.info("ADMIN đã vô hiệu hóa tài khoản {} và thu hồi toàn bộ token", user.getUsername());
    }

    public void revokeTokens(Long id) {
        UserAccount user = getAccount(id);
        tokenService.revokeAllByUser(user, "ADMIN thu hồi quyền truy cập");
        log.info("ADMIN đã thu hồi toàn bộ token của tài khoản {}", user.getUsername());
    }

    public UserAccount getAccount(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản"));
    }

}
