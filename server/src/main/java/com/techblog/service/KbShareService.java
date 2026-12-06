package com.techblog.service;

import com.techblog.domain.KbShareLink;
import com.techblog.domain.KnowledgeBase;
import com.techblog.repo.DocumentRepository;
import com.techblog.repo.KbShareLinkRepository;
import com.techblog.repo.KnowledgeBaseRepository;
import com.techblog.repo.SiteUserRepository;
import com.techblog.util.SlugUtil;
import com.techblog.web.ApiException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class KbShareService {
    private final KbShareLinkRepository shareRepo;
    private final KnowledgeBaseRepository kbRepo;
    private final DocumentRepository docRepo;
    private final SiteUserRepository userRepo;
    private final DocumentService documentService;
    private final KnowledgeBaseService kbService;

    public KbShareService(
            KbShareLinkRepository shareRepo,
            KnowledgeBaseRepository kbRepo,
            DocumentRepository docRepo,
            SiteUserRepository userRepo,
            DocumentService documentService,
            KnowledgeBaseService kbService
    ) {
        this.shareRepo = shareRepo;
        this.kbRepo = kbRepo;
        this.docRepo = docRepo;
        this.userRepo = userRepo;
        this.documentService = documentService;
        this.kbService = kbService;
    }

    public Mono<List<Map<String, Object>>> list(Long kbId) {
        return kbRepo.findById(kbId)
                .switchIfEmpty(Mono.error(ApiException.notFound("知识库不存在")))
                .flatMapMany(kb -> shareRepo.findByKbIdOrderByCreatedAtDesc(kbId))
                .map(this::toMap)
                .collectList();
    }

    public Mono<Map<String, Object>> create(Long kbId, String duration) {
        final Instant expiresAt;
        try {
            expiresAt = parseExpires(duration);
        } catch (ApiException e) {
            return Mono.error(e);
        }
        return kbRepo.findById(kbId)
                .switchIfEmpty(Mono.error(ApiException.notFound("知识库不存在")))
                .flatMap(kb -> nextToken().flatMap(token -> {
                    KbShareLink link = new KbShareLink();
                    link.setKbId(kbId);
                    link.setToken(token);
                    link.setExpiresAt(expiresAt);
                    link.setCreatedAt(Instant.now());
                    return shareRepo.save(link);
                }))
                .map(this::toMap);
    }

    public Mono<Void> delete(Long kbId, Long shareId) {
        return shareRepo.findById(shareId)
                .switchIfEmpty(Mono.error(ApiException.notFound("分享链接不存在")))
                .flatMap(link -> {
                    if (!kbId.equals(link.getKbId())) {
                        return Mono.error(ApiException.notFound("分享链接不存在"));
                    }
                    return shareRepo.delete(link);
                });
    }

    public Mono<Map<String, Object>> sharedKbPage(String token) {
        return requireValidShare(token).flatMap(pair -> {
            KnowledgeBase kb = pair.getT2();
            return docRepo.findPublishedByKbId(kb.getId())
                    .map(d -> {
                        Map<String, Object> m = new HashMap<>();
                        m.put("id", d.getId());
                        m.put("docSlug", d.getDocSlug());
                        m.put("title", d.getTitle());
                        m.put("parentId", d.getParentId());
                        m.put("sortOrder", d.getSortOrder());
                        m.put("kind", d.getKind() == null ? "doc" : d.getKind());
                        m.put("updatedAt", d.getUpdatedAt());
                        m.put("publishedAt", d.getPublishedAt());
                        return m;
                    })
                    .collectList()
                    .map(docs -> {
                        Map<String, Object> result = new HashMap<>();
                        result.put("knowledgeBase", kbService.toKbMap(kb));
                        result.put("documents", docs);
                        result.put("tree", docs);
                        result.put("shareToken", pair.getT1().getToken());
                        return result;
                    });
        });
    }

    public Mono<Map<String, Object>> sharedDoc(String token, String docSlug) {
        return requireValidShare(token).flatMap(pair -> {
            KnowledgeBase kb = pair.getT2();
            return userRepo.findById(kb.getOwnerId())
                    .switchIfEmpty(Mono.error(ApiException.notFound("账号不存在")))
                    .flatMap(user -> documentService.loadSharedDoc(user, kb, docSlug));
        });
    }

    private Mono<reactor.util.function.Tuple2<KbShareLink, KnowledgeBase>> requireValidShare(String token) {
        if (token == null || token.isBlank()) {
            return Mono.error(ApiException.notFound("分享链接无效"));
        }
        return shareRepo.findByToken(token.trim())
                .switchIfEmpty(Mono.error(ApiException.notFound("分享链接无效或已删除")))
                .flatMap(link -> {
                    if (link.isExpired()) {
                        return Mono.error(ApiException.notFound("分享链接已过期"));
                    }
                    return kbRepo.findById(link.getKbId())
                            .switchIfEmpty(Mono.error(ApiException.notFound("知识库不存在")))
                            .map(kb -> reactor.util.function.Tuples.of(link, kb));
                });
    }

    private Instant parseExpires(String duration) {
        if (duration == null || duration.isBlank()) {
            throw ApiException.badRequest("请选择有效时长");
        }
        return switch (duration.trim()) {
            case "1d" -> Instant.now().plus(1, ChronoUnit.DAYS);
            case "7d" -> Instant.now().plus(7, ChronoUnit.DAYS);
            case "30d" -> Instant.now().plus(30, ChronoUnit.DAYS);
            case "forever" -> null;
            default -> throw ApiException.badRequest("无效的有效时长");
        };
    }

    private Mono<String> nextToken() {
        return Mono.defer(() -> {
            String token = SlugUtil.random(24);
            return shareRepo.findByToken(token)
                    .flatMap(existing -> nextToken())
                    .switchIfEmpty(Mono.just(token));
        });
    }

    private Map<String, Object> toMap(KbShareLink link) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", link.getId());
        m.put("kbId", link.getKbId());
        m.put("token", link.getToken());
        m.put("path", "/s/" + link.getToken());
        m.put("expiresAt", link.getExpiresAt());
        m.put("createdAt", link.getCreatedAt());
        m.put("expired", link.isExpired());
        m.put("permanent", link.getExpiresAt() == null);
        return m;
    }
}
