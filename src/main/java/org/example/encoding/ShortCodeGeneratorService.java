package org.example.encoding;

import java.time.Clock;
import java.util.Objects;

public final class ShortCodeGeneratorService {
    private final SourceIdGenerator sourceIdGenerator;
    private final ShortCodeCodec codec;
    private final IdMixer idMixer;
    private final boolean mixingEnabled;
    private final int minCodeLength;
    private final int maxCodeLength;
    private final Clock clock;

    public ShortCodeGeneratorService(
            SourceIdGenerator sourceIdGenerator,
            ShortCodeCodec codec,
            IdMixer idMixer,
            boolean mixingEnabled,
            int minCodeLength,
            int maxCodeLength,
            Clock clock
    ) {
        this.sourceIdGenerator = Objects.requireNonNull(sourceIdGenerator, "sourceIdGenerator cannot be null");
        this.codec = Objects.requireNonNull(codec, "codec cannot be null");
        this.idMixer = Objects.requireNonNull(idMixer, "idMixer cannot be null");
        this.clock = Objects.requireNonNull(clock, "clock cannot be null");
        this.mixingEnabled = mixingEnabled;
        this.minCodeLength = minCodeLength;
        this.maxCodeLength = maxCodeLength;

        if (minCodeLength <= 0 || maxCodeLength < minCodeLength) {
            throw new IllegalArgumentException("Invalid code length bounds.");
        }
    }

    public static ShortCodeGeneratorService defaultService(int workerId) {
        return new ShortCodeGeneratorService(
                SourceIdGenerator.withDefaults(workerId),
                new Base62Codec(),
                new IdMixer(),
                true,
                7,
                11,
                Clock.systemUTC()
        );
    }

    public GenerationResult generate() {
        long sourceId = sourceIdGenerator.nextId();
        long encodeInput = mixingEnabled ? idMixer.mix(sourceId) & Long.MAX_VALUE : sourceId;

        String encoded = codec.encode(encodeInput);
        String shortCode = ensureMinLength(encoded);
        if (shortCode.length() > maxCodeLength) {
            throw new IllegalStateException("Generated code length exceeded max length: " + shortCode.length());
        }
        codec.validate(shortCode);

        return new GenerationResult(shortCode, sourceId, clock.millis());
    }

    private String ensureMinLength(String code) {
        if (code.length() >= minCodeLength) {
            return code;
        }

        StringBuilder builder = new StringBuilder(minCodeLength);
        for (int i = code.length(); i < minCodeLength; i++) {
            builder.append('a');
        }
        builder.append(code);
        return builder.toString();
    }

    public static final class GenerationResult {
        private final String code;
        private final long sourceId;
        private final long createdAtMillis;

        public GenerationResult(String code, long sourceId, long createdAtMillis) {
            this.code = code;
            this.sourceId = sourceId;
            this.createdAtMillis = createdAtMillis;
        }

        public String getCode() {
            return code;
        }

        public long getSourceId() {
            return sourceId;
        }

        public long getCreatedAtMillis() {
            return createdAtMillis;
        }
    }
}
