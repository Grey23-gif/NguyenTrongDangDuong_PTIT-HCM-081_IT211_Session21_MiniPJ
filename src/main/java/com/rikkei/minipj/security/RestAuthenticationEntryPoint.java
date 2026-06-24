package com.rikkei.minipj.security;

import com.rikkei.minipj.entity.*;
import com.rikkei.minipj.repository.*;
import com.rikkei.minipj.service.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {
    private static final Logger log = LoggerFactory.getLogger(RestAuthenticationEntryPoint.class);

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException)
            throws IOException {
        log.info("TÃ¡Â»Â« chÃ¡Â»â€˜i truy cÃ¡ÂºÂ­p chÃ†Â°a xÃƒÂ¡c thÃ¡Â»Â±c vÃƒÂ o {}: {}", request.getRequestURI(), authException.getMessage());
        SecurityErrorWriter.write(
                response,
                HttpStatus.UNAUTHORIZED,
                "BÃ¡ÂºÂ¡n cÃ¡ÂºÂ§n Ã„â€˜Ã„Æ’ng nhÃ¡ÂºÂ­p hoÃ¡ÂºÂ·c cung cÃ¡ÂºÂ¥p access token hÃ¡Â»Â£p lÃ¡Â»â€¡",
                request.getRequestURI()
        );
    }
}
