package com.techblog.domain;

import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("document_tag")
public class DocumentTag {
    @Column("document_id")
    private Long documentId;
    @Column("tag_id")
    private Long tagId;

    public DocumentTag() {}

    public DocumentTag(Long documentId, Long tagId) {
        this.documentId = documentId;
        this.tagId = tagId;
    }

    public Long getDocumentId() { return documentId; }
    public void setDocumentId(Long documentId) { this.documentId = documentId; }
    public Long getTagId() { return tagId; }
    public void setTagId(Long tagId) { this.tagId = tagId; }
}
