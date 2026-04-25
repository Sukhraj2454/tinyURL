package org.example.encoding;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class EncodingConfiguration {
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public ShortCodeCodec shortCodeCodec() {
        return new Base62Codec();
    }

    @Bean
    public SourceIdGenerator sourceIdGenerator(
            Clock clock,
            @Value("${tinyurl.worker-id:1}") int workerId,
            @Value("${tinyurl.custom-epoch-millis:1704067200000}") long customEpochMillis
    ) {
        return new SourceIdGenerator(clock, customEpochMillis, workerId, 10, 12);
    }

    @Bean
    public IdMixer idMixer() {
        return new IdMixer();
    }

    @Bean
    public ShortCodeGeneratorService shortCodeGeneratorService(
            SourceIdGenerator sourceIdGenerator,
            ShortCodeCodec codec,
            IdMixer idMixer,
            Clock clock
    ) {
        return new ShortCodeGeneratorService(
                sourceIdGenerator,
                codec,
                idMixer,
                true,
                7,
                11,
                clock
        );
    }
}
