package com.techblog.service;

import com.techblog.config.BlogProperties;
import com.techblog.domain.Attachment;
import com.techblog.repo.AttachmentRepository;
import com.techblog.util.SlugUtil;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Service
public class UploadService {
    private final BlogProperties props;
    private final AttachmentRepository attachmentRepo;

    public UploadService(BlogProperties props, AttachmentRepository attachmentRepo) {
        this.props = props;
        this.attachmentRepo = attachmentRepo;
    }

    public Mono<Map<String, Object>> upload(FilePart file) {
        String contentType = file.headers().getContentType() == null
                ? "application/octet-stream"
                : file.headers().getContentType().toString();
        String ext = extension(file.filename());
        String stored = SoftSlug.file() + ext;
        Path dir = Path.of(props.uploadDir()).toAbsolutePath().normalize();
        Path target = dir.resolve(stored);

        return Mono.fromCallable(() -> {
                    Files.createDirectories(dir);
                    return target;
                })
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(path -> DataBufferUtils.write(file.content(), path)
                        .then(Mono.fromCallable(() -> Files.size(path)).subscribeOn(Schedulers.boundedElastic()))
                        .flatMap(size -> {
                            Attachment a = new Attachment();
                            a.setFilename(file.filename() == null ? stored : file.filename());
                            a.setStoredName(stored);
                            a.setContentType(contentType);
                            a.setSizeBytes(size);
                            a.setCreatedAt(Instant.now());
                            return attachmentRepo.save(a).map(saved -> {
                                Map<String, Object> m = new HashMap<>();
                                m.put("id", saved.getId());
                                m.put("url", "/uploads/" + saved.getStoredName());
                                m.put("filename", saved.getFilename());
                                m.put("sizeBytes", saved.getSizeBytes());
                                m.put("contentType", saved.getContentType());
                                return m;
                            });
                        }));
    }

    private static String extension(String filename) {
        if (filename == null) {
            return "";
        }
        int i = filename.lastIndexOf('.');
        if (i < 0 || i == filename.length() - 1) {
            return "";
        }
        String ext = filename.substring(i + 1).toLowerCase();
        if (!ext.matches("[a-z0-9]{1,16}")) {
            return "";
        }
        return "." + ext;
    }

    private static final class SoftSlug {
        static String file() { return SoftSlugUtil.id(); }
    }

    private static final class SoftSlugUtil {
        static String id() { return SlugUtil.random(16); }
    }
}
