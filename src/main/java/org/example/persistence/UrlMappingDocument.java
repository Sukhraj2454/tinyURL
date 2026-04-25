package org.example.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "url_mappings")
public class UrlMappingDocument {
    @Id
    private String id;
    private String shortCode;
    private String originalUrl;
    private long sourceId;
    private long createdAtMillis;

    public UrlMappingDocument() {
    }

    public UrlMappingDocument(String shortCode, String originalUrl, long sourceId, long createdAtMillis) {
        this.shortCode = shortCode;
        this.originalUrl = originalUrl;
        this.sourceId = sourceId;
        this.createdAtMillis = createdAtMillis;
    }

    public String getId() {
        return id;
    }

    public String getShortCode() {
        return shortCode;
    }

    public void setShortCode(String shortCode) {
        this.shortCode = shortCode;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public void setOriginalUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }

    public long getSourceId() {
        return sourceId;
    }

    public void setSourceId(long sourceId) {
        this.sourceId = sourceId;
    }

    public long getCreatedAtMillis() {
        return createdAtMillis;
    }

    public void setCreatedAtMillis(long createdAtMillis) {
        this.createdAtMillis = createdAtMillis;
    }
}
