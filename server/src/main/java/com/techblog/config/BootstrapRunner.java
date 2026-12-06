package com.techblog.config;

import com.techblog.domain.SiteUser;
import com.techblog.repo.SiteUserRepository;
import com.techblog.util.SlugUtil;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Set;

@Component
public class BootstrapRunner implements ApplicationRunner {
    private static final Set<String> RESERVED = Set.of("admin", "api", "assets", "uploads", "actuator", "search", "s");

    private final SiteUserRepository userRepo;
    private final BlogProperties props;
    private final PasswordEncoder passwordEncoder;

    public BootstrapRunner(SiteUserRepository userRepo, BlogProperties props, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.props = props;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        userRepo.findByUsername(props.adminUsername())
                .flatMap(u -> {
                    if (passwordEncoder.matches(props.adminPassword(), u.getPasswordHash())) {
                        return Mono.just(u);
                    }
                    u.setPasswordHash(passwordEncoder.encode(props.adminPassword()));
                    return userRepo.save(u);
                })
                .switchIfEmpty(Mono.defer(() -> {
                    SiteUser u = new SiteUser();
                    u.setUsername(props.adminUsername());
                    u.setPasswordHash(passwordEncoder.encode(props.adminPassword()));
                    String slug = SlugUtil.accountSlug(props.adminUsername());
                    while (RESERVED.contains(slug.split("-")[0])) {
                        slug = SlugUtil.accountSlug("author");
                    }
                    u.setAccountSlug(slug);
                    u.setDisplayName(props.adminUsername());
                    u.setCreatedAt(Instant.now());
                    return userRepo.save(u);
                }))
                .block();
    }
}
