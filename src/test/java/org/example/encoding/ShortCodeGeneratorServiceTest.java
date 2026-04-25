package org.example.encoding;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShortCodeGeneratorServiceTest {
    @Test
    void shouldGenerateValidCodes() {
        ShortCodeGeneratorService service = createService();
        for (int i = 0; i < 10_000; i++) {
            ShortCodeGeneratorService.GenerationResult result = service.generate();
            assertTrue(result.getCode().matches("[a-zA-Z0-9]+"));
            assertTrue(result.getCode().length() >= 7);
            assertTrue(result.getCode().length() <= 11);
            assertTrue(result.getSourceId() >= 0);
        }
    }

    @Test
    void shouldGenerateUniqueCodesInSingleThreadStressRun() {
        ShortCodeGeneratorService service = createService();
        Set<String> codes = ConcurrentHashMap.newKeySet();
        int total = 200_000;
        for (int i = 0; i < total; i++) {
            codes.add(service.generate().getCode());
        }
        assertEquals(total, codes.size());
    }

    @Test
    void shouldGenerateUniqueCodesConcurrently() throws InterruptedException {
        ShortCodeGeneratorService service = createService();
        Set<String> codes = ConcurrentHashMap.newKeySet();
        int threadCount = 8;
        int eachThread = 25_000;
        int total = threadCount * eachThread;

        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        CountDownLatch done = new CountDownLatch(threadCount);

        for (int t = 0; t < threadCount; t++) {
            pool.submit(() -> {
                try {
                    for (int i = 0; i < eachThread; i++) {
                        codes.add(service.generate().getCode());
                    }
                } finally {
                    done.countDown();
                }
            });
        }

        assertTrue(done.await(60, TimeUnit.SECONDS));
        pool.shutdownNow();
        assertEquals(total, codes.size());
    }

    @Test
    void benchmarkGenerationThroughput() {
        ShortCodeGeneratorService service = createService();
        int total = 1_000_000;
        long start = System.nanoTime();
        for (int i = 0; i < total; i++) {
            service.generate();
        }
        long elapsedNanos = System.nanoTime() - start;
        double perSecond = total / (elapsedNanos / 1_000_000_000.0);
        assertTrue(perSecond > 200_000, "Throughput too low: " + perSecond + " IDs/sec");
    }

    private static ShortCodeGeneratorService createService() {
        Clock clock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
        SourceIdGenerator sourceIdGenerator = new SourceIdGenerator(
                Clock.systemUTC(),
                1_704_067_200_000L,
                1,
                10,
                12
        );
        return new ShortCodeGeneratorService(
                sourceIdGenerator,
                new Base62Codec(),
                new IdMixer(),
                true,
                7,
                11,
                clock
        );
    }
}
