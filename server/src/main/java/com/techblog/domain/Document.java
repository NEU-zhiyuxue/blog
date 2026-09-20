package com.techblog.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Table("document")
public class Document {
    @Id
    private Long id;
    @Column("kb_id")
    private Long kbId;
    @Column("doc_slug")
    private String docSlug;
    private String title;
    @Column("content_html")
    private String contentHtml;
    @Column("content_text")
    private String contentText;
    private String status;
    @Column("parent_id")
    private Long parentId;
    @Column("sort_order")
    private Integer sortOrder;
    @Column("published_at")
    private Instant publishedAt;
    @Column("updated_at")
    private Instant updatedAt;
    @Column("created_at")
    private Instant createdAt;
    @Column("deleted_at")
    private Instant deletedAt;
    private String kind;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getKbId() { return kbId; }
    public void setKbId(Long kbId) { this.kbId = kbId; }
    public String getDocSlug() { return docSlug; }
    public void setDocSlug(String docSlug) { this.docSlug = docSlug; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContentHtml() { return contentHtml; }
    public void setContentHtml(String contentHtml) { this.contentHtml = contentHtml; }
    public String getContentText() { return contentText; }
    public void setContentText(String contentText) { this.contentText = contentText; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public Instant getPublishedAt() { return publishedAt; }
    public void setPublishedAt(Instant publishedAt) { this.publishedAt = publishedAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getDeletedAt() { return deletedAt; }
    public void setDeletedAt(Instant deletedAt) { this.deletedAt = deletedAt; }
    public String getKind() { return kind; }
    public void setKind(String kind) { this.kind = kind; }
}
