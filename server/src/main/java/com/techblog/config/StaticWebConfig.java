package com.techblog.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.server.RequestPredicates;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.nio.file.Path;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class StaticWebConfig {

    private final BlogProperties props;

    public StaticWebConfig(BlogProperties props) {
        this.props = props;
    }

    private Mono<ServerResponse> index() {
        return ServerResponse.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(BodyInserters.fromResource(new ClassPathResource("static/index.html")));
    }

    private static boolean isSpaPath(String path) {
        if (path == null || path.isEmpty() || "/".equals(path)) {
            return true;
        }
        if (path.startsWith("/api") || path.startsWith("/actuator")
                || path.startsWith("/assets") || path.startsWith("/uploads")) {
            return false;
        }
        int slash = path.lastIndexOf('/');
        String last = slash >= 0 ? path.substring(slash + 1) : path;
        return !last.contains(".");
    }

    @Bean
    RouterFunction<ServerResponse> spaAndUploadRoutes() {
        Path uploadPath = Path.of(props.uploadDir()).toAbsolutePath().normalize();
        return RouterFunctions.resources("/assets/**", new ClassPathResource("static/assets/"))
                .and(RouterFunctions.resources("/uploads/**", new FileSystemResource(uploadPath + "/")))
                .and(route(
                        GET("/**").and(RequestPredicates.path("/api/**").negate())
                                .and(RequestPredicates.path("/actuator/**").negate())
                                .and(RequestPredicates.path("/assets/**").negate())
                                .and(RequestPredicates.path("/uploads/**").negate()),
                        req -> isSpaPath(req.path()) ? index() : ServerResponse.notFound().build()
                ));
    }
}
