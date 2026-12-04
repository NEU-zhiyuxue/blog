package com.techblog.service;

import com.techblog.domain.SiteUser;
import com.techblog.repo.SiteUserRepository;
import com.techblog.web.ApiException;
import com.techblog.web.dto.LoginRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Map;

@Service
public class AuthService {
    private final SiteUserRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(SiteUserRepository userRepo, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public Mono<Map<String, Object>> login(LoginRequest req) {
        return userRepo.findByUsername(req.username())
                .filter(u -> passwordEncoder.matches(req.password(), u.getPasswordHash()))
                .switchIfEmpty(Mono.error(ApiException.unauthorized("用户名或密码错误")))
                .map(u -> Map.of(
                        "ok", true,
                        "token", jwtService.issue(u.getUsername()),
                        "user", Map.of(
                                "id", u.getId(),
                                "username", u.getUsername(),
                                "accountSlug", u.getAccountSlug(),
                                "displayName", u.getDisplayName()
                        )
                ));
    }

    public Mono<SiteUser> requireUser(String username) {
        return userRepo.findByUsername(username)
                .switchIfEmpty(Mono.error(ApiException.unauthorized("未登录")));
    }

    public Mono<SiteUser> currentOwner() {
        return userRepo.findAll().next()
                .switchIfEmpty(Mono.error(ApiException.notFound("站点用户不存在")));
    }
}
