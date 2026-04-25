package org.example.api;

import jakarta.validation.Valid;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.servlet.http.HttpServletRequest;
import org.example.persistence.UrlMappingDocument;
import org.example.service.TinyUrlService;
import org.example.service.UrlNotFoundException;
import org.springframework.lang.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TinyUrlController {
    private final TinyUrlService tinyUrlService;
    private final String baseUrl;
    private final MeterRegistry meterRegistry;

    public TinyUrlController(
            TinyUrlService tinyUrlService,
            @Value("${tinyurl.base-url:http://localhost:8080}") String baseUrl,
            @Nullable MeterRegistry meterRegistry
    ) {
        this.tinyUrlService = tinyUrlService;
        this.baseUrl = baseUrl;
        this.meterRegistry = meterRegistry;
    }

    @PostMapping(path = "/api/tiny-url", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public CreateTinyUrlResponse create(@Valid @RequestBody CreateTinyUrlRequest request) {
        Timer.Sample sample = Timer.start();
        try {
            UrlMappingDocument saved = tinyUrlService.createMapping(request.getUrl());
            String shortUrl = normalizeBaseUrl(baseUrl) + "/" + saved.getShortCode();
            incrementCounter("tinyurl_create_requests_total", "outcome", "success");
            return new CreateTinyUrlResponse(
                    saved.getShortCode(),
                    shortUrl,
                    saved.getOriginalUrl(),
                    saved.getCreatedAtMillis()
            );
        } catch (RuntimeException ex) {
            incrementCounter("tinyurl_create_requests_total", "outcome", "error");
            throw ex;
        } finally {
            recordTimer(sample, "tinyurl_create_latency", "endpoint", "create");
        }
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirectToOriginal(@PathVariable String shortCode, HttpServletRequest request) {
        String country = resolveCountry(request);
        Timer.Sample sample = Timer.start();
        try {
            UrlMappingDocument mapping = tinyUrlService.findByCode(shortCode);
            incrementCounter(
                    "tinyurl_redirect_requests_total",
                    "shortCode", shortCode,
                    "country", country,
                    "outcome", "found"
            );
            return ResponseEntity.status(HttpStatus.FOUND)
                    .header(HttpHeaders.LOCATION, mapping.getOriginalUrl())
                    .build();
        } catch (UrlNotFoundException ex) {
            incrementCounter(
                    "tinyurl_redirect_requests_total",
                    "shortCode", shortCode,
                    "country", country,
                    "outcome", "not_found"
            );
            incrementCounter("tinyurl_not_found_total", "endpoint", "redirect", "country", country);
            throw ex;
        } finally {
            recordTimer(
                    sample,
                    "tinyurl_redirect_latency",
                    "shortCode", shortCode,
                    "country", country
            );
        }
    }

    @ExceptionHandler(UrlNotFoundException.class)
    public ResponseEntity<String> handleNotFound(UrlNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    private String normalizeBaseUrl(String value) {
        if (value.endsWith("/")) {
            return value.substring(0, value.length() - 1);
        }
        return value;
    }

    private void incrementCounter(String metricName, String... tags) {
        if (meterRegistry == null) {
            return;
        }
        Counter.builder(metricName).tags(tags).register(meterRegistry).increment();
    }

    private void recordTimer(Timer.Sample sample, String metricName, String... tags) {
        if (meterRegistry == null) {
            return;
        }
        sample.stop(Timer.builder(metricName).tags(tags).register(meterRegistry));
    }

    private String resolveCountry(HttpServletRequest request) {
        String country = firstNonBlank(
                request.getHeader("CF-IPCountry"),
                request.getHeader("X-Country-Code"),
                request.getHeader("X-AppEngine-Country")
        );
        if (country == null) {
            return "UNKNOWN";
        }
        return country.toUpperCase();
    }

    @Nullable
    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}
