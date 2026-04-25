package org.example.api;

public class CreateTinyUrlResponse {
    private final String code;
    private final String shortUrl;
    private final String originalUrl;
    private final long createdAtMillis;

    public CreateTinyUrlResponse(String code, String shortUrl, String originalUrl, long createdAtMillis) {
        this.code = code;
        this.shortUrl = shortUrl;
        this.originalUrl = originalUrl;
        this.createdAtMillis = createdAtMillis;
    }

    public String getCode() {
        return code;
    }

    public String getShortUrl() {
        return shortUrl;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public long getCreatedAtMillis() {
        return createdAtMillis;
    }
}
