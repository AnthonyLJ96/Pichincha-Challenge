package com.experience.demo.service;

import com.experience.demo.dto.LoginRequest;
import com.experience.demo.dto.LoginResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Map;

@Service
public class AuthService {

    public static final String GOREST_USER_ID_CLAIM = "gorestUserId";

    private final ReactiveUserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final Long gorestUserId;

    public AuthService(
            ReactiveUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            @Value("${app.session.gorest-user-id}") Long gorestUserId
    ) {
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.gorestUserId = gorestUserId;
    }

    public Mono<LoginResponse> login(LoginRequest request) {
        return userDetailsService.findByUsername(request.getUsername())
                .filter(user -> passwordEncoder.matches(request.getPassword(), user.getPassword()))
                .switchIfEmpty(Mono.error(new BadCredentialsException("Invalid username or password")))
                .map(user -> {
                    Map<String, Object> claims = Map.of(GOREST_USER_ID_CLAIM, gorestUserId);
                    String token = jwtService.issueToken(user.getUsername(), claims);
                    return new LoginResponse(token, jwtService.getExpirationSeconds());
                });
    }
}
