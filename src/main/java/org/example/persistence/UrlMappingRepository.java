package org.example.persistence;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface UrlMappingRepository extends MongoRepository<UrlMappingDocument, String> {
    Optional<UrlMappingDocument> findByShortCode(String shortCode);
}
