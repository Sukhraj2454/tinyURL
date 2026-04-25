package org.example.service;

import org.example.encoding.ShortCodeGeneratorService;
import org.example.persistence.UrlMappingDocument;
import org.example.persistence.UrlMappingRepository;
import org.springframework.stereotype.Service;

@Service
public class TinyUrlService {
    private final ShortCodeGeneratorService shortCodeGeneratorService;
    private final UrlMappingRepository urlMappingRepository;

    public TinyUrlService(
            ShortCodeGeneratorService shortCodeGeneratorService,
            UrlMappingRepository urlMappingRepository
    ) {
        this.shortCodeGeneratorService = shortCodeGeneratorService;
        this.urlMappingRepository = urlMappingRepository;
    }

    public UrlMappingDocument createMapping(String originalUrl) {
        ShortCodeGeneratorService.GenerationResult result = shortCodeGeneratorService.generate();
        UrlMappingDocument mapping = new UrlMappingDocument(
                result.getCode(),
                originalUrl,
                result.getSourceId(),
                result.getCreatedAtMillis()
        );
        return urlMappingRepository.save(mapping);
    }

    public UrlMappingDocument findByCode(String shortCode) {
        return urlMappingRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException(shortCode));
    }
}
